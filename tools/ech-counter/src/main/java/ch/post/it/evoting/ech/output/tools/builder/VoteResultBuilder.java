/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.output.tools.builder;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ch.post.it.evoting.ech.output.tools.Utils;
import ch.post.it.evoting.ech.output.tools.Validator;
import ch.post.it.evoting.ech.results.counter.model.dto.CBallot;
import ch.post.it.evoting.ech.results.counter.model.dto.CVote;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.StandardAnswerType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.TiebreakAnswerType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoteInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.BallotResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ResultDetailType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.StandardBallotResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.VariantBallotResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.VariantBallotResultType.TieBreak;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.VariantBallotResultType.TieBreak.CountInFavourOf;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.VoteResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.AnswerInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.BallotDescriptionInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.BallotDescriptionInformationType.BallotDescriptionInfo;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.BallotQuestionType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.BallotQuestionType.BallotQuestionInfo;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.LanguageType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.TieBreakQuestionType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.TieBreakQuestionType.TieBreakQuestionInfo;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.VoteDescriptionInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.VoteDescriptionInformationType.VoteDescriptionInfo;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.VoteType;

/**
 * The type Vote result builder.
 */
public class VoteResultBuilder {

	private static final String YES_ANSWER = "YES";

	private static final String NO_ANSWER = "NO";

	private static final String EMPTY_ANSWER = "EMPTY";

	private Validator validator = new Validator();

	private Utils utils = new Utils();

	/**
	 * Build vote result type.
	 *
	 * @param eVotingConfig the evoting congfig
	 * @param vote          the contest
	 * @return the vote result type
	 */
	public VoteResultType buildVote(final Configuration eVotingConfig, final CVote vote, final String ccId) throws ValidationException {

		VoteResultType voteResult = new VoteResultType();

		if (vote != null && eVotingConfig != null && eVotingConfig.getContest() != null && eVotingConfig.getContest().getVoteInformation() != null
				&& !eVotingConfig.getContest().getVoteInformation().isEmpty()) {
			LogHelper.log(LogAction.BUILD_ECH0110, "Building vote " + vote.getIdVote(), LogSeverity.INFO);

			// Find the vote in config object
			VoteInformationType voteFromConfig = eVotingConfig.getContest().getVoteInformation().stream()
					.filter(v -> v.getVote().getVoteIdentification().equals(vote.getIdVote())).findFirst().get();

			voteResult.setVote(getVoteType(voteFromConfig));
			voteResult.setCountOfVotersInformation(utils.getCountOfVotersInformation(eVotingConfig, ccId));

			voteResult.setBallotResult(getBallotResultList(voteFromConfig, vote));
		}

		return voteResult;
	}

	/**
	 * Get vote type
	 *
	 * @return the VoteType
	 */
	private VoteType getVoteType(final VoteInformationType voteFromConfig) {

		VoteType voteType = new VoteType();

		if (voteFromConfig != null && voteFromConfig.getVote() != null && voteFromConfig.getVote().getVoteIdentification() != null) {

			// Set vote identification
			voteType.setVoteIdentification(voteFromConfig.getVote().getVoteIdentification());
			// Set domain of influence
			voteType.setDomainOfInfluence(voteFromConfig.getVote().getDomainOfInfluence());

			// Set descriptions
			VoteDescriptionInformationType description = new VoteDescriptionInformationType();
			List<VoteDescriptionInfo> descList = new ArrayList<VoteDescriptionInfo>();
			// Transform from description in config to description in ech0110
			for (ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoteDescriptionInformationType.VoteDescriptionInfo descFromConfig : voteFromConfig
					.getVote().getVoteDescription().getVoteDescriptionInfo()) {

				VoteDescriptionInfo descriptionInfo = new VoteDescriptionInfo();
				// Description
				descriptionInfo.setVoteDescription(descFromConfig.getVoteDescription());
				// Language
				LanguageType language = LanguageType.fromValue(descFromConfig.getLanguage().value());
				descriptionInfo.setLanguage(language);
				// Add to list
				descList.add(descriptionInfo);
			}
			description.setVoteDescriptionInfo(descList);
			voteType.setVoteDescription(description);
		}

		return voteType;
	}

	/**
	 * Get list of ballots for ech0110
	 *
	 * @param voteFromConfig
	 * @param vote
	 * @return List<BallotResultType>
	 */
	private List<BallotResultType> getBallotResultList(final VoteInformationType voteFromConfig, final CVote vote) throws ValidationException {

		List<BallotResultType> ballotResults = new ArrayList<>();

		if (voteFromConfig != null && voteFromConfig.getVote() != null && voteFromConfig.getVote().getBallot() != null) {
			for (ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotType ballotFromConfig : voteFromConfig.getVote().getBallot()) {
				BallotResultType ballot = createBallotResult(ballotFromConfig, vote);
				validator.validateBallot(ballot);
				ballotResults.add(ballot);
			}
		}

		return ballotResults;
	}

	/**
	 * This method returns a ballot for ech0110 given the ballot from config file, the received ballots and the counting map.
	 *
	 * @param ballotFromConfig
	 * @param vote
	 * @return the BallotResultType
	 */
	private BallotResultType createBallotResult(ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotType ballotFromConfig,
			CVote vote) {

		LogHelper.log(LogAction.BUILD_ECH0110, "Building ballot " + ballotFromConfig.getBallotIdentification(), LogSeverity.INFO);

		BallotResultType ballotResult = new BallotResultType();

		// Ballot Identification
		ballotResult.setBallotIdentification(ballotFromConfig.getBallotIdentification());
		// Ballot position
		ballotResult.setBallotPosition(ballotFromConfig.getBallotPosition());

		// Ballot description
		BallotDescriptionInformationType ballotDescription = new BallotDescriptionInformationType();
		List<BallotDescriptionInfo> descInfoList = new ArrayList<BallotDescriptionInfo>();
		if (ballotFromConfig.getBallotDescription() != null && ballotFromConfig.getBallotDescription().getBallotDescriptionInfo() != null) {
			for (ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotDescriptionInformationType.BallotDescriptionInfo descFromConfig : ballotFromConfig
					.getBallotDescription().getBallotDescriptionInfo()) {

				BallotDescriptionInfo descToList = new BallotDescriptionInfo();
				// Description
				descToList.setBallotDescriptionLong(descFromConfig.getBallotDescriptionLong());
				descToList.setBallotDescriptionShort(descFromConfig.getBallotDescriptionShort());
				// Language
				LanguageType language = LanguageType.fromValue(descFromConfig.getLanguage().value());
				descToList.setLanguage(language);
				descInfoList.add(descToList);
			}
			ballotDescription.setBallotDescriptionInfo(descInfoList);
			ballotResult.setBallotDescription(ballotDescription);
		}

		// UnaccountedBlankBallots
		ResultDetailType unaccountedBlank = new ResultDetailType();

		if (vote.isEmptyVote()) {
			unaccountedBlank.setTotal(BigInteger.ZERO);
		} else {
			unaccountedBlank.setTotal(getUnaccountedBlankForBallot(vote.getBallotResultList(), ballotFromConfig.getBallotIdentification()));
		}
		ballotResult.setCountOfUnaccountedBlankBallots(unaccountedBlank);

		// UnaccountedBlankInvalidBallots
		ResultDetailType unaccountedInvalid = new ResultDetailType();
		unaccountedInvalid.setTotal(BigInteger.ZERO);
		ballotResult.setCountOfUnaccountedInvalidBallots(unaccountedInvalid);

		// UnaccountedTotalBallots
		ResultDetailType unaccountedTotal = new ResultDetailType();
		// Although we know for now that unaccountedInvalid is ZERO,
		// we add unaccounterBlank to unaccountedInvalid
		// to get the unaccountedTotal
		unaccountedTotal.setTotal(unaccountedBlank.getTotal().add(unaccountedInvalid.getTotal()));
		ballotResult.setCountOfUnaccountedBallotsTotal(unaccountedTotal);

		// Standard Ballot
		if (ballotFromConfig.getStandardBallot() != null) {
			ballotResult.setStandardBallot(getStandardBallotResult(ballotFromConfig.getStandardBallot(), vote.getVotesToAnswersById()));

			// AccountedBallots
			ResultDetailType accountedBallotResult = new ResultDetailType();
			// Yes + NO
			accountedBallotResult.setTotal(ballotResult.getStandardBallot().getCountOfAnswerYes().getTotal()
					.add(ballotResult.getStandardBallot().getCountOfAnswerNo().getTotal()));
			ballotResult.setCountOfAccountedBallotsTotal(accountedBallotResult);

		}

		// Variant Ballot
		if (ballotFromConfig.getVariantBallot() != null) {
			ballotResult.setVariantBallot(getVariantBallotResult(ballotFromConfig.getVariantBallot(), vote.getVotesToAnswersById()));
			// AccountedBallots
			ResultDetailType accountedBallotResult = new ResultDetailType();
			// Yes + NO + Empty
			if (ballotResult.getVariantBallot().getQuestionInformation().get(0) != null) {
				BigInteger accBallots = ballotResult.getVariantBallot().getQuestionInformation().get(0).getCountOfAnswerYes().getTotal()
						.add(ballotResult.getVariantBallot().getQuestionInformation().get(0).getCountOfAnswerNo().getTotal())
						.add(ballotResult.getVariantBallot().getQuestionInformation().get(0).getCountOfAnswerEmpty().getTotal());
				accountedBallotResult.setTotal(accBallots);
			}
			ballotResult.setCountOfAccountedBallotsTotal(accountedBallotResult);
		}

		// Received Ballots
		ResultDetailType receivedBallotResult = new ResultDetailType();
		receivedBallotResult
				.setTotal(ballotResult.getCountOfAccountedBallotsTotal().getTotal().add(ballotResult.getCountOfUnaccountedBallotsTotal().getTotal()));
		ballotResult.setCountOfReceivedBallotsTotal(receivedBallotResult);

		return ballotResult;
	}

	private BigInteger getUnaccountedBlankForBallot(List<CBallot> ballotList, String id) {

		BigInteger unaccounted = BigInteger.ZERO;

		for (CBallot bResult : ballotList) {
			if (bResult.getId().equals(id)) {
				unaccounted = unaccounted.add(bResult.getTotalInvalidBlanks());
				break;
			}
		}
		return unaccounted;

	}

	/**
	 * It returns the standard ballot for ech0110 given the standard ballot from config file and a counting map.
	 *
	 * @param stdBallotFromConfig
	 * @param votesToAnswersById
	 * @return StandardBallotResultType
	 */
	private StandardBallotResultType getStandardBallotResult(
			final ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.StandardBallotType stdBallotFromConfig,
			Map<String, BigInteger> votesToAnswersById) {

		StandardBallotResultType standardBallot = new StandardBallotResultType();

		if (stdBallotFromConfig != null) {
			// Question Identification
			standardBallot.setQuestionIdentification(stdBallotFromConfig.getQuestionIdentification());

			// Answer type
			AnswerInformationType answerType = new AnswerInformationType();
			answerType.setAnswerType(stdBallotFromConfig.getAnswerType());
			standardBallot.setAnswerType(answerType);

			// Ballot Question
			standardBallot.setQuestion(getBallotQuestionType(stdBallotFromConfig.getBallotQuestion()));

			// count of answers
			setAnswersInStandard(standardBallot, stdBallotFromConfig.getAnswer(), votesToAnswersById);
		}

		return standardBallot;
	}

	/**
	 * @param varBallotFromConfig
	 * @param votesToAnswersById
	 * @return
	 */
	private VariantBallotResultType getVariantBallotResult(
			final ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VariantBallotType varBallotFromConfig,
			Map<String, BigInteger> votesToAnswersById) {

		VariantBallotResultType variantBallot = new VariantBallotResultType();

		if (varBallotFromConfig != null) {
			// Standard questions
			if (varBallotFromConfig.getStandardQuestion() != null && !varBallotFromConfig.getStandardQuestion().isEmpty()) {

				List<StandardBallotResultType> standardQuestionList = new ArrayList<StandardBallotResultType>();

				for (ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.StandardQuestionType stdQuestionFromConfig : varBallotFromConfig
						.getStandardQuestion()) {
					StandardBallotResultType stdQuestion = new StandardBallotResultType();
					// Question identification
					stdQuestion.setQuestionIdentification(stdQuestionFromConfig.getQuestionIdentification());
					// Answer type
					AnswerInformationType answerType = new AnswerInformationType();
					answerType.setAnswerType(stdQuestionFromConfig.getAnswerType());
					stdQuestion.setAnswerType(answerType);
					// Question type
					stdQuestion.setQuestion(getBallotQuestionType(stdQuestionFromConfig.getBallotQuestion()));

					// count of answers
					setAnswersInStandard(stdQuestion, stdQuestionFromConfig.getAnswer(), votesToAnswersById);

					standardQuestionList.add(stdQuestion);
				}
				variantBallot.setQuestionInformation(standardQuestionList);
			}
			// Tie break
			if (varBallotFromConfig.getTieBreakQuestion() != null && !varBallotFromConfig.getTieBreakQuestion().isEmpty()) {

				List<TieBreak> tieBreakList = new ArrayList<>();

				for (ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.TieBreakQuestionType tbQuestionFromConfig : varBallotFromConfig
						.getTieBreakQuestion()) {
					TieBreak tbQuestion = new TieBreak();
					BigInteger numberOfEmpty = BigInteger.ZERO;

					// Question identification
					tbQuestion.setQuestionIdentification(tbQuestionFromConfig.getQuestionIdentification());
					// Answer type
					AnswerInformationType answerType = new AnswerInformationType();
					answerType.setAnswerType(tbQuestionFromConfig.getAnswerType());
					tbQuestion.setAnswerType(answerType);
					// Tie break Question type
					tbQuestion.setTieBreakQuestion(getTieBreakQuestionType(tbQuestionFromConfig.getBallotQuestion()));
					// List of count in favour of
					List<CountInFavourOf> countInFavourOfList = new ArrayList<>();
					if (tbQuestionFromConfig.getAnswer() != null && !tbQuestionFromConfig.getAnswer().isEmpty()) {
						for (TiebreakAnswerType tbAnswer : tbQuestionFromConfig.getAnswer()) {
							// Search for count in favour of
							if (tbAnswer.getStandardQuestionReference() != null) {
								CountInFavourOf countInFavourOf = new CountInFavourOf();
								// Referenced question
								countInFavourOf.setQuestionIdentification(tbAnswer.getStandardQuestionReference());
								// Count of valid answers
								ResultDetailType countOfvalidAnswer = new ResultDetailType();
								if (votesToAnswersById != null && votesToAnswersById.get(tbAnswer.getAnswerIdentification()) != null) {
									countOfvalidAnswer.setTotal(votesToAnswersById.get(tbAnswer.getAnswerIdentification()));
								} else {
									countOfvalidAnswer.setTotal(BigInteger.ZERO);
								}
								countInFavourOf.setCountOfValidAnswers(countOfvalidAnswer);
								countInFavourOfList.add(countInFavourOf);
							} else {
								// Count of empty answers
								if (votesToAnswersById != null && votesToAnswersById.get(tbAnswer.getAnswerIdentification()) != null) {
									numberOfEmpty = votesToAnswersById.get(tbAnswer.getAnswerIdentification());
								}
								if (tbQuestion.getCountOfAnswerEmpty() != null && tbQuestion.getCountOfAnswerEmpty().getTotal() != null) {
									numberOfEmpty.add(tbQuestion.getCountOfAnswerEmpty().getTotal());
								}
							}
						}
					}
					tbQuestion.setCountInFavourOf(countInFavourOfList);
					// Count of invalid answers
					ResultDetailType countOfInvalid = new ResultDetailType();
					countOfInvalid.setTotal(BigInteger.ZERO);
					tbQuestion.setCountOfAnswerInvalid(countOfInvalid);
					// Count of invalid answers
					ResultDetailType countOfEmpty = new ResultDetailType();
					countOfEmpty.setTotal(numberOfEmpty);
					tbQuestion.setCountOfAnswerEmpty(countOfEmpty);

					tieBreakList.add(tbQuestion);
				}
				variantBallot.setTieBreak(tieBreakList);
			}

		}

		return variantBallot;
	}

	/**
	 * Get the ballot question type for ech0110 from ballot question from config file.
	 *
	 * @param ballotQuestionFromConfig
	 * @return
	 */
	private BallotQuestionType getBallotQuestionType(
			ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotQuestionType ballotQuestionFromConfig) {

		BallotQuestionType ballotQuestion = new BallotQuestionType();
		List<BallotQuestionInfo> ballotQuestions = new ArrayList<BallotQuestionInfo>();
		if (ballotQuestionFromConfig != null && ballotQuestionFromConfig.getBallotQuestionInfo() != null && !ballotQuestionFromConfig
				.getBallotQuestionInfo().isEmpty()) {
			// List of questions titles
			for (ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotQuestionType.BallotQuestionInfo questionInfoFromConfig : ballotQuestionFromConfig
					.getBallotQuestionInfo()) {
				BallotQuestionInfo ballotQuestionToList = new BallotQuestionInfo();
				// Ballot Question
				ballotQuestionToList.setBallotQuestion(questionInfoFromConfig.getBallotQuestion());
				// Ballot Question title
				ballotQuestionToList.setBallotQuestionTitle(questionInfoFromConfig.getBallotQuestionTitle());
				// Language
				LanguageType language = LanguageType.fromValue(questionInfoFromConfig.getLanguage().value());
				ballotQuestionToList.setLanguage(language);
				ballotQuestions.add(ballotQuestionToList);
			}
			ballotQuestion.setBallotQuestionInfo(ballotQuestions);
		}
		return ballotQuestion;
	}

	/**
	 * @param ballotQuestionFromConfig
	 * @return
	 */
	private TieBreakQuestionType getTieBreakQuestionType(
			ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotQuestionType ballotQuestionFromConfig) {

		TieBreakQuestionType tieBreakQuestion = new TieBreakQuestionType();
		List<TieBreakQuestionInfo> tieBreakQuestions = new ArrayList<TieBreakQuestionInfo>();
		if (ballotQuestionFromConfig != null && ballotQuestionFromConfig.getBallotQuestionInfo() != null && !ballotQuestionFromConfig
				.getBallotQuestionInfo().isEmpty()) {
			// List of tie break questions titles
			for (ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotQuestionType.BallotQuestionInfo questionInfoFromConfig : ballotQuestionFromConfig
					.getBallotQuestionInfo()) {
				TieBreakQuestionInfo tieBreakQuestionToList = new TieBreakQuestionInfo();
				// Tie break Question
				tieBreakQuestionToList.setTieBreakQuestion(questionInfoFromConfig.getBallotQuestion());
				// Tie break Question title
				tieBreakQuestionToList.setTieBreakQuestionTitle(questionInfoFromConfig.getBallotQuestionTitle());
				// Language
				LanguageType language = LanguageType.fromValue(questionInfoFromConfig.getLanguage().value());
				tieBreakQuestionToList.setLanguage(language);
				tieBreakQuestions.add(tieBreakQuestionToList);
			}
			tieBreakQuestion.setTieBreakQuestionInfo(tieBreakQuestions);
		}
		return tieBreakQuestion;
	}

	/**
	 * Set counting of answer YES, NO, EMPTY and INVALID
	 *
	 * @param standardBallot
	 * @param answersFromConfig
	 * @param votesToAnswersById
	 */
	private void setAnswersInStandard(StandardBallotResultType standardBallot, List<StandardAnswerType> answersFromConfig,
			Map<String, BigInteger> votesToAnswersById) {

		if (answersFromConfig != null && !answersFromConfig.isEmpty()) {
			Map<String, String> idAnswerByTypeOfAnswer = getIdAnswerByTypeOfAnswer(answersFromConfig);

			// Count of YES
			ResultDetailType countOfYes = new ResultDetailType();
			if (votesToAnswersById == null || idAnswerByTypeOfAnswer.get(YES_ANSWER) == null
					|| votesToAnswersById.get(idAnswerByTypeOfAnswer.get(YES_ANSWER)) == null) {
				countOfYes.setTotal(BigInteger.ZERO);
			} else {
				countOfYes.setTotal(votesToAnswersById.get(idAnswerByTypeOfAnswer.get(YES_ANSWER)));
			}
			standardBallot.setCountOfAnswerYes(countOfYes);

			// Count of NO
			ResultDetailType countOfNo = new ResultDetailType();
			if (votesToAnswersById == null || idAnswerByTypeOfAnswer.get(NO_ANSWER) == null
					|| votesToAnswersById.get(idAnswerByTypeOfAnswer.get(NO_ANSWER)) == null) {
				countOfNo.setTotal(BigInteger.ZERO);
			} else {
				countOfNo.setTotal(votesToAnswersById.get(idAnswerByTypeOfAnswer.get(NO_ANSWER)));
			}
			standardBallot.setCountOfAnswerNo(countOfNo);

			// Count of Empty
			ResultDetailType countOfEmpty = new ResultDetailType();
			if (votesToAnswersById == null || idAnswerByTypeOfAnswer.get(EMPTY_ANSWER) == null
					|| votesToAnswersById.get(idAnswerByTypeOfAnswer.get(EMPTY_ANSWER)) == null) {
				countOfEmpty.setTotal(BigInteger.ZERO);
			} else {
				countOfEmpty.setTotal(votesToAnswersById.get(idAnswerByTypeOfAnswer.get(EMPTY_ANSWER)));
			}
			standardBallot.setCountOfAnswerEmpty(countOfEmpty);

			// Count of Invalid
			ResultDetailType countOfInvalid = new ResultDetailType();
			countOfInvalid.setTotal(BigInteger.ZERO);
			standardBallot.setCountOfAnswerInvalid(countOfInvalid);
		}
	}

	/**
	 * This method returns a map of id answers by type of answer.
	 *
	 * @param answersFromConfig
	 * @return
	 */
	private Map<String, String> getIdAnswerByTypeOfAnswer(List<StandardAnswerType> answersFromConfig) {

		Map<String, String> idAnswerByTypeOfAnswer = new HashMap<String, String>();

		if (answersFromConfig != null && !answersFromConfig.isEmpty()) {
			for (StandardAnswerType answer : answersFromConfig) {
				// YES
				if (answer.getStandardAnswerType() != null && answer.getStandardAnswerType().equals(YES_ANSWER)) {
					idAnswerByTypeOfAnswer.put(YES_ANSWER, answer.getAnswerIdentification());
					// NO
				} else if (answer.getStandardAnswerType() != null && answer.getStandardAnswerType().equals(NO_ANSWER)) {
					idAnswerByTypeOfAnswer.put(NO_ANSWER, answer.getAnswerIdentification());
				} else if (answer.getStandardAnswerType() != null && answer.getStandardAnswerType().equals(EMPTY_ANSWER)) {
					idAnswerByTypeOfAnswer.put(EMPTY_ANSWER, answer.getAnswerIdentification());
				}
			}
		}

		return idAnswerByTypeOfAnswer;
	}
}
