/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.results.counter.tools;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import ch.post.it.evoting.ech.results.counter.model.dto.CVote;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.StandardAnswerType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.StandardQuestionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.TieBreakQuestionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.TiebreakAnswerType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VariantBallotType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoteInformationType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.BallotVoteType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.VoteType;

public class VoteCounter {

	/**
	 * Constant EMPTY_ANSWER
	 */
	private static final String EMPTY_ANSWER = "EMPTY";

	private Utils utils = new Utils();

	/**
	 * Get the list of CVotes
	 *
	 * @param ccFromDecrypt
	 * @return
	 */
	public List<CVote> getCVotes(List<VoteType> voteFromDecryptList, Configuration eVotingConfig) {

		LogHelper.log(LogAction.RESULT_COUNTING, "Counting votes", LogSeverity.DEBUG);

		List<CVote> votes = new ArrayList<>();

		if (voteFromDecryptList != null && !voteFromDecryptList.isEmpty()) {

			// For each vote in the doi
			for (VoteType v : voteFromDecryptList) {
				votes.add(createVote(v, eVotingConfig));
			}
		}

		return votes;
	}

	/**
	 * Get the list of add each new vote to each existing vote.
	 *
	 * @param newVotes
	 * @param existingVotes
	 * @return
	 */
	public List<CVote> addVotes(List<CVote> newVotes, List<CVote> existingVotes) {

		LogHelper.log(LogAction.RESULT_COUNTING, "Add votes to existing votes", LogSeverity.DEBUG);

		Map<String, CVote> votesMap = new HashMap<>();

		// Initialize the map of Votes with the existing ones
		if (existingVotes != null && !existingVotes.isEmpty()) {
			votesMap = existingVotes.stream().collect(Collectors.toMap(CVote::getIdVote, v -> v));
		}

		// Add to map the new Votes
		if (newVotes != null && !newVotes.isEmpty()) {
			for (CVote newVote : newVotes) {
				// If there is an existing vote, add it to the new one
				if (votesMap.containsKey(newVote.getIdVote())) {
					CVote existingVote = votesMap.get(newVote.getIdVote());
					newVote.addVote(existingVote);
				}
				votesMap.put(newVote.getIdVote(), newVote);
			}
		}

		return votesMap.values().stream().collect(Collectors.toList());
	}

	/**
	 * Create a vote object
	 *
	 * @param voteFromDecrypt
	 * @return
	 */
	private CVote createVote(VoteType voteFromDecrypt, Configuration eVotingConfig) {

		LogHelper.log(LogAction.RESULT_COUNTING, "Creating a vote", LogSeverity.DEBUG);

		CVote voteResult = new CVote();
		// Set id of vote
		voteResult.setIdVote(voteFromDecrypt.getVoteIdentification());

		Map<String, BigInteger> votesToAnswersById = new HashMap<>();

		// Calculate votes
		if (voteFromDecrypt.getBallot() != null && !voteFromDecrypt.getBallot().isEmpty()) {
			// Get vote from config file
			VoteInformationType voteFromConfig = getVoteFromConfig(eVotingConfig, voteFromDecrypt.getVoteIdentification());

			if (voteFromConfig != null && voteFromConfig.getVote() != null) {
				// Initialize cBallot result list
				voteResult.generateBallotResultList(voteFromConfig.getVote().getBallot());

				for (BallotVoteType ballot : voteFromDecrypt.getBallot()) {
					// Get chosenAnswer without blank standard
					List<String> chosenAnsWithouStdBlanks = getChosenAnswersWithoutStandardBlanks(ballot.getChosenAnswerIdentification(),
							voteFromConfig, voteResult);

					// Get chosenAnswer without blank variants
					List<String> chosenAnsWithoutVar = getChosenAnswersWithoutVariantBlanks(chosenAnsWithouStdBlanks,
							voteFromConfig.getVote().getBallot(), voteResult);

					for (String chosenAns : chosenAnsWithoutVar) {
						if (votesToAnswersById.get(chosenAns) == null) {
							votesToAnswersById.put(chosenAns, BigInteger.ONE);
						} else {
							BigInteger accumulatedVotes = votesToAnswersById.get(chosenAns);
							votesToAnswersById.put(chosenAns, accumulatedVotes.add(BigInteger.ONE));
						}
					}
				}
				voteResult.setVotesToAnswersById(votesToAnswersById);
			}
		}

		return voteResult;
	}

	/**
	 * Get the vote from config file.
	 *
	 * @param eVotingConfig
	 * @param voteId
	 * @return
	 */
	private VoteInformationType getVoteFromConfig(Configuration eVotingConfig, String voteId) {

		VoteInformationType voteFromConfig = null;

		if (voteId != null && eVotingConfig != null && eVotingConfig.getContest() != null && eVotingConfig.getContest().getVoteInformation() != null
				&& !eVotingConfig.getContest().getVoteInformation().isEmpty()) {
			voteFromConfig = new VoteInformationType();
			for (VoteInformationType voteInformation : eVotingConfig.getContest().getVoteInformation()) {
				if (voteInformation.getVote() != null && voteInformation.getVote().getVoteIdentification() != null && voteInformation.getVote()
						.getVoteIdentification().equals(voteId)) {
					voteFromConfig = voteInformation;
					break;
				}
			}
		}

		return voteFromConfig;
	}

	/**
	 * It returns chosen answers without standard blanks
	 *
	 * @param chosenAnswers
	 * @param voteFromConfig
	 * @return
	 */
	private List<String> getChosenAnswersWithoutStandardBlanks(List<String> chosenAnswers, VoteInformationType voteFromConfig, CVote voteResult) {

		List<String> chosenAnswersWithoutStdBlanks = new ArrayList<>();

		if (chosenAnswers != null && !chosenAnswers.isEmpty()) {
			for (String chosenAnswer : chosenAnswers) {
				if (!isABlankStandardAnswer(chosenAnswer, voteFromConfig.getVote().getBallot(), voteResult)) {
					chosenAnswersWithoutStdBlanks.add(chosenAnswer);
				}
			}
		}

		return chosenAnswersWithoutStdBlanks;
	}

	/**
	 * It checks if the chosen answer is a blank answer for standard vote.
	 *
	 * @param chosenAnswer
	 * @param ballotList
	 * @return
	 */
	private boolean isABlankStandardAnswer(String chosenAnswer, List<BallotType> ballotList, CVote voteResult) {

		boolean isABlankAnswer = false;

		if (chosenAnswer != null && ballotList != null && !ballotList.isEmpty()) {
			// Search in ballots
			for (BallotType ballotFromConfig : ballotList) {
				if (ballotFromConfig.getStandardBallot() != null && ballotFromConfig.getStandardBallot().getAnswer() != null) {
					// Search in answers
					for (StandardAnswerType stdAnswer : ballotFromConfig.getStandardBallot().getAnswer()) {
						if (stdAnswer.getAnswerIdentification() != null && stdAnswer.getAnswerIdentification().equals(chosenAnswer)
								&& stdAnswer.getStandardAnswerType() != null && stdAnswer.getStandardAnswerType().equals(EMPTY_ANSWER)) {
							isABlankAnswer = true;

							// Add an invalid blank vote for the ballot id
							voteResult.addInvalidBlankVote(ballotFromConfig.getBallotIdentification());
							break;
						}
					}
				}
			}
		}

		return isABlankAnswer;
	}

	/**
	 * It returns chosen answers without variant blanks
	 *
	 * @param chosenAnswers
	 * @param ballotList
	 * @return
	 */
	private List<String> getChosenAnswersWithoutVariantBlanks(final List<String> chosenAnswers, List<BallotType> ballotList, CVote voteResult) {

		List<String> chosenAnswersWithoutVariantBlanks = new ArrayList<>();

		if (chosenAnswers != null && !chosenAnswers.isEmpty() && ballotList != null && !ballotList.isEmpty()) {
			// Initialize list with all elements from chosen list
			chosenAnswersWithoutVariantBlanks.addAll(chosenAnswers);

			// Search in ballots
			for (BallotType ballotFromConfig : ballotList) {

				// For each ballot get the list of blank answers in variant
				List<String> blankVariantAnswers = getBlankVariantAnswers(ballotFromConfig.getVariantBallot());

				if (!blankVariantAnswers.isEmpty() && blankVariantAnswers.size() == utils
						.getNumberOfQuestionsInVariant(ballotFromConfig.getVariantBallot())) {
					// If the ballot has all the blank options, delete them from
					// list
					if (chosenAnswers.containsAll(blankVariantAnswers)) {
						// Remove each answer form list
						for (String blankAnswer : blankVariantAnswers) {
							Iterator<String> it = chosenAnswersWithoutVariantBlanks.iterator();
							while (it.hasNext()) {
								String s = it.next();
								if (s.equals(blankAnswer)) {
									it.remove();
								}
							}
						}
						// Add invalid blank vote for variant ballot
						voteResult.addInvalidBlankVote(ballotFromConfig.getBallotIdentification());
					}
				}
			}
		}

		return chosenAnswersWithoutVariantBlanks;
	}

	/**
	 * Get blank variant answers for the given ballot.
	 *
	 * @param variant
	 * @return
	 */
	private List<String> getBlankVariantAnswers(VariantBallotType variant) {

		List<String> blankVariantAnswers = new ArrayList<>();

		if (variant != null) {

			// Get blank answers from standard questions
			if (variant.getStandardQuestion() != null && !variant.getStandardQuestion().isEmpty()) {
				// Search in standard questions
				for (StandardQuestionType stdQuestion : variant.getStandardQuestion()) {
					if (stdQuestion.getAnswer() != null && !stdQuestion.getAnswer().isEmpty()) {
						// Search in answers
						for (StandardAnswerType stdAnswer : stdQuestion.getAnswer()) {
							// When answer is empty then it is added to list
							if (stdAnswer.getStandardAnswerType() != null && stdAnswer.getStandardAnswerType().equals(EMPTY_ANSWER)) {
								blankVariantAnswers.add(stdAnswer.getAnswerIdentification());
							}
						}
					}
				}
			}
			// Get blank answers from tiebreak question
			if (variant.getTieBreakQuestion() != null && !variant.getTieBreakQuestion().isEmpty()) {
				// Search in tiebreak questions
				for (TieBreakQuestionType tbQuestion : variant.getTieBreakQuestion()) {
					if (tbQuestion.getAnswer() != null && !tbQuestion.getAnswer().isEmpty()) {
						// Search in answers
						for (TiebreakAnswerType tbAnswer : tbQuestion.getAnswer()) {
							// When answer is empty then it is added to list
							if (tbAnswer.getStandardQuestionReference() == null || tbAnswer.getStandardQuestionReference().isEmpty()) {
								blankVariantAnswers.add(tbAnswer.getAnswerIdentification());
							}
						}
					}
				}
			}
		}

		return blankVariantAnswers;
	}

}
