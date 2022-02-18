/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.results.counter.tools;

import java.math.BigInteger;
import java.util.List;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoteInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoteType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.BallotVoteType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.CountingCircleType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.DomainOfInfluenceType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.ElectionType;

public class VotingCardsCounter {

	/**
	 * This method calculates the number of received voting cards for the counting circle.
	 *
	 * @param ccFromDecrypt
	 * @param eVotingConfig
	 * @return
	 */
	public BigInteger getNumberOfVotingCards(CountingCircleType ccFromDecrypt, Configuration eVotingConfig) {

		BigInteger numberOfVotingCards = BigInteger.ZERO;

		// Vote
		if (ccFromDecrypt != null && ccFromDecrypt.getDomainOfInfluence() != null && !ccFromDecrypt.getDomainOfInfluence().isEmpty()
				&& eVotingConfig != null && eVotingConfig.getContest() != null && eVotingConfig.getContest().getVoteInformation() != null
				&& !eVotingConfig.getContest().getVoteInformation().isEmpty()) {

			BigInteger numberOfQuestionsOfVotes = BigInteger.ZERO;
			BigInteger numberOfChosenAnsInDecrypt = BigInteger.ZERO;
			for (DomainOfInfluenceType doi : ccFromDecrypt.getDomainOfInfluence()) {
				if (doi.getVote() != null && !doi.getVote().isEmpty()) {
					// Get numberOfQuestionsOfVotes
					List<VoteType> voteList = getVotesForDoi(doi.getDomainOfInfluenceIdentification(),
							eVotingConfig.getContest().getVoteInformation());
					numberOfQuestionsOfVotes = numberOfQuestionsOfVotes.add(getNumberOfQuestionsOfVotes(voteList));
					// Get numberOfBallots in doi
					numberOfChosenAnsInDecrypt = numberOfChosenAnsInDecrypt.add(getNumberOfChosenAnswersForDoi(doi.getVote()));
				}
			}
			// number of Ballots / number of Questions
			if (!numberOfQuestionsOfVotes.equals(BigInteger.ZERO)) {
				numberOfVotingCards = numberOfChosenAnsInDecrypt.divide(numberOfQuestionsOfVotes);
			}
		}

		if (numberOfVotingCards.equals(BigInteger.ZERO) && ccFromDecrypt != null && ccFromDecrypt.getDomainOfInfluence() != null && !ccFromDecrypt
				.getDomainOfInfluence().isEmpty() && eVotingConfig != null && eVotingConfig.getContest() != null
				&& eVotingConfig.getContest().getElectionInformation() != null) {
			BigInteger numberOfElections = BigInteger.ZERO;

			// number of Ballots in dois
			BigInteger numberOfBallots = BigInteger.ZERO;
			for (DomainOfInfluenceType doi : ccFromDecrypt.getDomainOfInfluence()) {
				if (doi.getElection() != null && !doi.getElection().isEmpty()) {
					numberOfElections = numberOfElections.add(BigInteger.valueOf(doi.getElection().size()));
					for (ElectionType election : doi.getElection()) {
						numberOfBallots = numberOfBallots.add(BigInteger.valueOf(election.getBallot().size()));
					}
				}
			}
			if (!numberOfElections.equals(BigInteger.ZERO)) {
				numberOfVotingCards = numberOfBallots.divide(numberOfElections);
			}
		}

		return numberOfVotingCards;
	}

	/**
	 * This method get a List of votes from configuration file.
	 *
	 * @param doiId
	 * @param voteInformation
	 * @return
	 */
	private List<VoteType> getVotesForDoi(final String doiId, final List<VoteInformationType> voteInformation) {

		List<VoteType> votesForDoi = null;

		if (doiId != null && !doiId.isEmpty() && voteInformation != null && !voteInformation.isEmpty()) {
			List<VoteInformationType> filteredVotesForDoi = voteInformation.stream()
					.filter(v -> v.getVote().getDomainOfInfluence() != null && v.getVote().getDomainOfInfluence().equals(doiId))
					.collect(Collectors.toList());
			if (!filteredVotesForDoi.isEmpty()) {
				votesForDoi = filteredVotesForDoi.stream().map(v -> v.getVote()).collect(Collectors.toList());
			}
		}

		return votesForDoi;
	}

	/**
	 * This method calculates the number of questions in the received vote list.
	 *
	 * @param voteList
	 * @return
	 */
	private BigInteger getNumberOfQuestionsOfVotes(List<VoteType> voteList) {

		BigInteger numberOfQuestionsOfVotes = BigInteger.ZERO;

		if (voteList != null && !voteList.isEmpty()) {
			for (VoteType vote : voteList) {
				if (vote.getBallot() != null && !vote.getBallot().isEmpty()) {
					int numberOfQuestionsInVote = 0;
					for (BallotType ballot : vote.getBallot()) {
						if (ballot.getStandardBallot() != null) {
							numberOfQuestionsInVote++;
						}
						if (ballot.getVariantBallot() != null) {
							if (ballot.getVariantBallot().getStandardQuestion() != null && !ballot.getVariantBallot().getStandardQuestion()
									.isEmpty()) {
								numberOfQuestionsInVote += ballot.getVariantBallot().getStandardQuestion().size();
							}
							if (ballot.getVariantBallot().getTieBreakQuestion() != null && !ballot.getVariantBallot().getTieBreakQuestion()
									.isEmpty()) {
								numberOfQuestionsInVote += ballot.getVariantBallot().getTieBreakQuestion().size();
							}
						}
					}
					numberOfQuestionsOfVotes = numberOfQuestionsOfVotes.add(BigInteger.valueOf(numberOfQuestionsInVote));
				}
			}
		}

		return numberOfQuestionsOfVotes;
	}

	/**
	 * Get the number of chosen answers in a vote list for decrypt file.
	 *
	 * @param voteList
	 * @return
	 */
	private BigInteger getNumberOfChosenAnswersForDoi(List<ch.post.it.evoting.tools.commons.model.integration.sdf.VoteType> voteList) {

		BigInteger numberOfChosenAns = BigInteger.ZERO;

		if (voteList != null && !voteList.isEmpty()) {
			for (ch.post.it.evoting.tools.commons.model.integration.sdf.VoteType vote : voteList) {
				if (vote.getBallot() != null && !vote.getBallot().isEmpty()) {
					for (BallotVoteType ballot : vote.getBallot()) {
						if (ballot != null && ballot.getChosenAnswerIdentification() != null && !ballot.getChosenAnswerIdentification().isEmpty()) {
							numberOfChosenAns = numberOfChosenAns.add(BigInteger.valueOf(ballot.getChosenAnswerIdentification().size()));
						}
					}

				}
			}
		}

		return numberOfChosenAns;
	}
}
