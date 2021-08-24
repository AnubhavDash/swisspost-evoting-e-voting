/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.spf.file.generator.tools;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ch.post.it.evoting.spf.file.generator.model.AnswerType;
import ch.post.it.evoting.spf.file.generator.model.QuestionType;
import ch.post.it.evoting.spf.file.generator.model.VoteType;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCAnswer;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCCountingCircle;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCDomainOfInfluence;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCQuestion;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCVote;

public class VotePrintBuilder {

	private static Map<String, String> primeNumbersByIdAnswers = new HashMap<>();

	/**
	 * Create a list of votes.
	 *
	 * @param countingCircles
	 * @return
	 * @throws ValidationException
	 */
	public static List<VoteType> createVoteList(List<DCCountingCircle> countingCircles) throws ValidationException {

		if (countingCircles == null || countingCircles.isEmpty()) {
			throw new ValidationException("Counting circles are empty for dataConfig", ErrorCode.CONTENT_NOT_VALID);
		}

		List<VoteType> voteList = new ArrayList<>();

		// Reset map of prime number per each creation of vote list
		primeNumbersByIdAnswers = new HashMap<>();

		for (DCCountingCircle dcc : countingCircles) {
			if (dcc.getDomainOfInfluence() != null && !dcc.getDomainOfInfluence().isEmpty()) {
				for (DCDomainOfInfluence doi : dcc.getDomainOfInfluence()) {
					if (doi.getVotes() != null && !doi.getVotes().isEmpty()) {
						for (DCVote dcV : doi.getVotes()) {
							LogHelper.log(LogAction.SPF, "Creating vote " + dcV.getAlias(), LogSeverity.DEBUG);

							VoteType vote = new VoteType();
							vote.setVoteIdentification(dcV.getAlias());
							vote.setQuestion(createQuestionList(dcV.getQuestions()));
							voteList.add(vote);
						}
					}
				}
			}
		}

		return voteList;
	}

	/**
	 * Update vote list with answer choice codes.
	 *
	 * @param voteList
	 * @param printingChoiceCodeMap
	 * @param primeNumbersByIdAnswers
	 */
	public static List<VoteType> updateVoteListWithChoiceCodes(List<VoteType> voteList, Map<String, String> printingChoiceCodeMap,
			Map<String, String> primeNumbersByIdAnswers) {

		List<VoteType> copy = null;

		if (voteList != null && !voteList.isEmpty()) {
			copy = new ArrayList<>(voteList.size());

			for (VoteType vote : voteList) {
				copy.add(updateVoteWithChoiceCodes(vote, printingChoiceCodeMap, primeNumbersByIdAnswers));
			}
		}

		return copy;
	}

	/**
	 * Update vote with choice codes of answers.
	 *
	 * @param vote
	 * @param printingChoiceCodeMap
	 * @param primeNumbersByIdAnswers
	 */
	private static VoteType updateVoteWithChoiceCodes(VoteType vote, Map<String, String> printingChoiceCodeMap,
			Map<String, String> primeNumbersByIdAnswers) {

		VoteType copyVote = new VoteType();

		if (vote != null && vote.getQuestion() != null && !vote.getQuestion().isEmpty()) {

			for (QuestionType question : vote.getQuestion()) {
				copyVote.getQuestion().add(updateQuestionWithChoiceCodes(question, printingChoiceCodeMap, primeNumbersByIdAnswers));
			}
		}
		if (vote != null && vote.getVoteIdentification() != null) {
			copyVote.setVoteIdentification(vote.getVoteIdentification());
		}

		return copyVote;
	}

	/**
	 * Create a list of questions.
	 *
	 * @param dcQuestions
	 * @return
	 * @throws ValidationException
	 */
	private static List<QuestionType> createQuestionList(List<DCQuestion> dcQuestions) throws ValidationException {

		if (dcQuestions == null || dcQuestions.isEmpty()) {
			throw new ValidationException("Questions are empty for dataConfig", ErrorCode.CONTENT_NOT_VALID);
		}

		List<QuestionType> questionList = new ArrayList<>(dcQuestions.size());
		for (DCQuestion dcQ : dcQuestions) {
			QuestionType question = new QuestionType();
			question.setQuestionIdentification(dcQ.getAlias());
			question.setAnswer(createAnswerList(dcQ.getOptions()));
			questionList.add(question);
		}

		return questionList;
	}

	/**
	 * Update answers of question with choice codes.
	 *
	 * @param question
	 * @param printingChoiceCodeMap
	 * @param primeNumbersByIdAnswers
	 */
	private static QuestionType updateQuestionWithChoiceCodes(QuestionType question, Map<String, String> printingChoiceCodeMap,
			Map<String, String> primeNumbersByIdAnswers) {

		QuestionType questionCopy = new QuestionType();

		if (question != null && question.getAnswer() != null && !question.getAnswer().isEmpty()) {

			for (AnswerType answer : question.getAnswer()) {

				AnswerType answerCopy = new AnswerType();
				answerCopy.setAnswerIdentification(answer.getAnswerIdentification());
				answerCopy.setChoiceCode(printingChoiceCodeMap.get(primeNumbersByIdAnswers.get(answer.getAnswerIdentification())));
				questionCopy.getAnswer().add(answerCopy);
			}
		}
		if (question != null && question.getQuestionIdentification() != null) {
			questionCopy.setQuestionIdentification(question.getQuestionIdentification());
		}

		return questionCopy;
	}

	/**
	 * Create a list of answers.
	 *
	 * @param dcAnswers
	 * @return
	 * @throws ValidationException
	 */
	private static List<AnswerType> createAnswerList(List<DCAnswer> dcAnswers) throws ValidationException {

		if (dcAnswers == null || dcAnswers.isEmpty()) {
			throw new ValidationException("Answers are empty in dataConfig", ErrorCode.CONTENT_NOT_VALID);
		}

		List<AnswerType> answerList = new ArrayList<>(dcAnswers.size());
		for (DCAnswer dcAns : dcAnswers) {
			// Skip alias null
			if (dcAns.getAlias() != null && !dcAns.getAlias().isEmpty()) {
				AnswerType answer = new AnswerType();
				answer.setAnswerIdentification(dcAns.getAlias());
				primeNumbersByIdAnswers.put(dcAns.getAlias(), dcAns.getPrimeNumber().toString());
				answerList.add(answer);
			}
		}

		return answerList;
	}

	/**
	 * @return the primeNumbersByIdAnswers
	 */
	public static Map<String, String> getPrimeNumbersByIdAnswers() {
		return primeNumbersByIdAnswers;
	}

}
