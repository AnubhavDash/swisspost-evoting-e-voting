/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.ech.converter.utils.BuildersUtils;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.constants.ExtraDataTypesEnum;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AnswerInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotQuestionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotQuestionType.BallotQuestionInfo;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.StandardAnswerType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.StandardBallotType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.StandardQuestionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.TieBreakQuestionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.TiebreakAnswerType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VariantBallotType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoteDescriptionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoteInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoteType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Attribute;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.EIContest;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ExtraDataValues;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Question;

/**
 * The type Vote builder.
 */
public class VoteBuilder {

	private String language;

	private List<Question> implicitBlanks;

	/**
	 * Instantiates a new Vote builder.
	 *
	 * @param language the language
	 */
	public VoteBuilder(String language) {
		this.language = language;
		this.implicitBlanks = new ArrayList<>();
	}

	/**
	 * Create contest ei contest.
	 *
	 * @param voteInformation
	 * @return the contest
	 * @throws ValidationException
	 */
	public EIContest createContest(final VoteInformationType voteInformation) throws ValidationException {

		EIContest contest = new EIContest();
		if (voteInformation.getVote() == null || voteInformation.getVote().getVoteIdentification() == null || voteInformation.getVote()
				.getVoteIdentification().isEmpty()) {
			throw new ValidationException("Vote identification is null or empty", ErrorCode.CONTENT_NOT_VALID);
		}

		contest.setEntityId(ConverterConstants.CONTEST_PRE + voteInformation.getVote().getVoteIdentification());
		contest.setAlias(voteInformation.getVote().getVoteIdentification());

		LogHelper.log(LogAction.ELECTION_IMPORT, "Creating contest with alias " + contest.getAlias(), LogSeverity.DEBUG);

		// Contest of type vote
		contest.setTemplate(Constants.VOTATION);

		// Set extra data types for vote
		contest.setExtraDataTypes(BuildersUtils.getExtraDataTypesVote());
		setTitleAndDescriptionToContest(contest, voteInformation);
		// Full blank
		// Always false for vote
		contest.setFullBlank("false");
		// Attribute list
		contest.setAttributes(createAttributesList(voteInformation.getVote()));
		// Question list
		contest.setQuestions(createQuestionsList(voteInformation.getVote()));

		return contest;
	}

	/**
	 * Set title and description properties to contest.
	 *
	 * @param contest
	 * @param voteInformation
	 * @throws ValidationException
	 */
	private void setTitleAndDescriptionToContest(EIContest contest, VoteInformationType voteInformation) throws ValidationException {

		boolean isLanguageFound = false;

		for (VoteDescriptionInformationType.VoteDescriptionInfo voteDescriptionInfo : voteInformation.getVote().getVoteDescription()
				.getVoteDescriptionInfo()) {
			if (voteDescriptionInfo.getLanguage().value().equals(getLanguage())) {
				if (voteDescriptionInfo.getVoteDescription() == null || voteDescriptionInfo.getVoteDescription().isEmpty()) {
					throw new ValidationException(
							"Vote description for contest " + contest.getAlias() + " in language " + getLanguage() + " is missing",
							ErrorCode.CONTENT_NOT_VALID);
				} else {
					contest.setTitle(voteDescriptionInfo.getVoteDescription());
					contest.setDescription(voteDescriptionInfo.getVoteDescription());
					contest.setExplanationText("");
				}
				isLanguageFound = true;
				break;
			}
		}

		if (!isLanguageFound) {
			throw new ValidationException("Vote description info for " + contest.getAlias() + " in language " + getLanguage() + " is missing",
					ErrorCode.CONTENT_NOT_VALID);
		}
	}

	/**
	 * Create a list of attributes from a vote
	 *
	 * @param vote
	 * @return the list of attributes
	 * @throws ValidationException
	 */
	private List<Attribute> createAttributesList(VoteType vote) throws ValidationException {

		List<Attribute> questionList = new ArrayList<>();

		if (vote == null || vote.getBallot() == null || vote.getBallot().isEmpty()) {
			throw new ValidationException("Vote or fields of vote are empty, creating attributes", ErrorCode.CONTENT_NOT_VALID);
		}

		LogHelper.log(LogAction.ELECTION_IMPORT, "Creating attributes for vote " + vote.getVoteIdentification(), LogSeverity.DEBUG);

		List<BallotType> sortedBallots = vote.getBallot().stream().sorted(new Comparator<BallotType>() {
			@Override
			public int compare(BallotType b1, BallotType b2) {
				return b1.getBallotPosition().compareTo(b2.getBallotPosition());
			}
		}).collect(Collectors.toList());

		// For each ballot, create standard question or variant questions
		for (BallotType ballot : sortedBallots) {
			if (ballot.getStandardBallot() != null) {
				Attribute question = createQuestionAttribute(ballot.getStandardBallot());
				questionList.add(question);

			} else if (ballot.getVariantBallot() != null) {
				List<Attribute> variantQuestion = createQuestionAttributes(ballot.getVariantBallot());
				questionList.addAll(variantQuestion);
			}
		}

		return questionList;
	}

	/**
	 * Method to create list of attributes from a variant ballot question
	 *
	 * @param variantBallot
	 * @return the list of attributes
	 * @throws ValidationException
	 */
	private List<Attribute> createQuestionAttributes(VariantBallotType variantBallot) throws ValidationException {

		List<Attribute> attributeList = new ArrayList<>();

		// Standard questions
		if (variantBallot.getStandardQuestion() != null && !variantBallot.getStandardQuestion().isEmpty()) {
			List<StandardQuestionType> sortedStandardQuestions = variantBallot.getStandardQuestion().stream()
					.sorted(new Comparator<StandardQuestionType>() {
						@Override
						public int compare(StandardQuestionType stdQ1, StandardQuestionType stdQ2) {
							return stdQ1.getQuestionPosition().compareTo(stdQ2.getQuestionPosition());
						}
					}).collect(Collectors.toList());

			for (StandardQuestionType question : sortedStandardQuestions) {
				if (question == null || question.getQuestionIdentification() == null || question.getBallotQuestion() == null
						|| question.getBallotQuestion().getBallotQuestionInfo() == null || question.getBallotQuestion().getBallotQuestionInfo()
						.isEmpty() || question.getAnswer() == null || question.getAnswer().isEmpty()) {
					throw new ValidationException("Creating standard question in variant ballot: fields in standard ballot are empty",
							ErrorCode.CONTENT_NOT_VALID);
				}
				attributeList.add(createQuestionAttribute(question));
			}
		}

		// Tiebreak questions
		if (variantBallot.getTieBreakQuestion() != null && !variantBallot.getTieBreakQuestion().isEmpty()) {
			List<TieBreakQuestionType> sortedTiebreakQuestions = variantBallot.getTieBreakQuestion().stream()
					.sorted(new Comparator<TieBreakQuestionType>() {
						@Override
						public int compare(TieBreakQuestionType tbQ1, TieBreakQuestionType tbQ2) {
							return tbQ1.getQuestionPosition().compareTo(tbQ2.getQuestionPosition());
						}
					}).collect(Collectors.toList());

			for (TieBreakQuestionType tieBreak : sortedTiebreakQuestions) {

				if (tieBreak == null || tieBreak.getQuestionIdentification() == null || tieBreak.getBallotQuestion() == null
						|| tieBreak.getBallotQuestion().getBallotQuestionInfo() == null || tieBreak.getBallotQuestion().getBallotQuestionInfo()
						.isEmpty() || tieBreak.getAnswer() == null || tieBreak.getAnswer().isEmpty()) {
					throw new ValidationException("Creating tiebreak question: fields in variant ballot are empty", ErrorCode.CONTENT_NOT_VALID);
				}
				attributeList.add(createQuestionAttribute(tieBreak));
			}
		}

		return attributeList;
	}

	/**
	 * Method to create an attribute questionType from a tiebreak question
	 *
	 * @param tiebreak
	 * @return the attribute of type questionType
	 * @throws ValidationException
	 */
	private Attribute createQuestionAttribute(TieBreakQuestionType tiebreak) throws ValidationException {

		Attribute attributeQuestion = new Attribute();

		if (tiebreak == null || tiebreak.getQuestionIdentification() == null || tiebreak.getBallotQuestion() == null
				|| tiebreak.getBallotQuestion().getBallotQuestionInfo() == null || tiebreak.getBallotQuestion().getBallotQuestionInfo().isEmpty()
				|| tiebreak.getAnswer() == null || tiebreak.getAnswer().isEmpty()) {
			throw new ValidationException("Creating standard question: fields in standard ballot are empty", ErrorCode.CONTENT_NOT_VALID);
		}

		attributeQuestion.setAlias(tiebreak.getQuestionIdentification());
		attributeQuestion.setExtraDataType(ExtraDataTypesEnum.QUESTION.getValue());
		attributeQuestion.setExtraDataValues(getExtraDataValuesForQuestion(tiebreak.getBallotQuestion()));

		if (attributeQuestion.getExtraDataValues().isEmpty()) {
			throw new ValidationException("Language " + getLanguage() + "not found in question " + tiebreak.getQuestionIdentification(),
					ErrorCode.CONTENT_NOT_VALID);
		}

		LogHelper
				.log(LogAction.ELECTION_IMPORT, "Creating children for attribute question" + tiebreak.getQuestionIdentification(), LogSeverity.DEBUG);

		attributeQuestion.setChildren(getChildrenForTiebreak(tiebreak.getAnswer()));

		return attributeQuestion;
	}

	/**
	 * Method to create an attribute questionType from a standard question
	 *
	 * @param question
	 * @return the attribute of type questionType
	 * @throws ValidationException
	 */
	private Attribute createQuestionAttribute(StandardQuestionType question) throws ValidationException {

		Attribute attributeQuestion = new Attribute();

		if (question == null || question.getQuestionIdentification() == null || question.getBallotQuestion() == null
				|| question.getBallotQuestion().getBallotQuestionInfo() == null || question.getBallotQuestion().getBallotQuestionInfo().isEmpty()
				|| question.getAnswer() == null || question.getAnswer().isEmpty()) {
			throw new ValidationException("Creating standard question: fields in standard ballot are empty", ErrorCode.CONTENT_NOT_VALID);
		}

		attributeQuestion.setAlias(question.getQuestionIdentification());
		attributeQuestion.setExtraDataType(ExtraDataTypesEnum.QUESTION.getValue());
		attributeQuestion.setExtraDataValues(getExtraDataValuesForQuestion(question.getBallotQuestion()));

		if (attributeQuestion.getExtraDataValues().isEmpty()) {
			throw new ValidationException("Language " + getLanguage() + "not found in question " + question.getQuestionIdentification(),
					ErrorCode.CONTENT_NOT_VALID);
		}

		LogHelper
				.log(LogAction.ELECTION_IMPORT, "Creating children for attribute question" + question.getQuestionIdentification(), LogSeverity.DEBUG);

		attributeQuestion.setChildren(getChildrenForQuestion(question.getAnswer()));

		return attributeQuestion;
	}

	/**
	 * Method to create an attribute questionType from a standard ballot
	 *
	 * @param question
	 * @return the attribute of type questionType
	 * @throws ValidationException
	 */
	private Attribute createQuestionAttribute(StandardBallotType question) throws ValidationException {

		Attribute attributeQuestion = new Attribute();

		if (question == null || question.getQuestionIdentification() == null || question.getBallotQuestion() == null
				|| question.getBallotQuestion().getBallotQuestionInfo() == null || question.getBallotQuestion().getBallotQuestionInfo().isEmpty()
				|| question.getAnswer() == null || question.getAnswer().isEmpty()) {
			throw new ValidationException("Creating standard question: fields in standard ballot are empty", ErrorCode.CONTENT_NOT_VALID);
		}

		attributeQuestion.setAlias(question.getQuestionIdentification());
		attributeQuestion.setExtraDataType(ExtraDataTypesEnum.QUESTION.getValue());
		attributeQuestion.setExtraDataValues(getExtraDataValuesForQuestion(question.getBallotQuestion()));

		if (attributeQuestion.getExtraDataValues().isEmpty()) {
			throw new ValidationException("Language " + getLanguage() + "not found in question " + question.getQuestionIdentification(),
					ErrorCode.CONTENT_NOT_VALID);
		}

		LogHelper
				.log(LogAction.ELECTION_IMPORT, "Creating children for attribute question" + question.getQuestionIdentification(), LogSeverity.DEBUG);

		attributeQuestion.setChildren(getChildrenForQuestion(question.getAnswer()));

		return attributeQuestion;
	}

	/**
	 * Method to get the extra data values for a question
	 *
	 * @param question
	 * @return list of extra data values
	 */
	private List<ExtraDataValues> getExtraDataValuesForQuestion(BallotQuestionType question) {

		List<ExtraDataValues> extraDataValues = new ArrayList<>();

		for (BallotQuestionInfo questionText : question.getBallotQuestionInfo()) {
			// Get question text for actual language
			if (questionText.getLanguage() != null && questionText.getLanguage().value().equals(getLanguage())) {

				ExtraDataValues value = new ExtraDataValues();
				value.setText(questionText.getBallotQuestion());
				extraDataValues.add(value);
				break;
			}
		}

		return extraDataValues;
	}

	/**
	 * Method to get the extra data values for a list of answer
	 *
	 * @param answers
	 * @return list of extra data values
	 */
	private List<ExtraDataValues> getExtraDataValuesForAnswer(List<AnswerInformationType> answers) {

		List<ExtraDataValues> extraDataValues = new ArrayList<>();

		for (AnswerInformationType answerText : answers) {
			// Get answer text for actual language
			if (answerText.getLanguage() != null && answerText.getLanguage().value().equals(getLanguage())) {

				ExtraDataValues value = new ExtraDataValues();
				value.setText(answerText.getAnswer());
				extraDataValues.add(value);
			}
		}

		return extraDataValues;
	}

	/**
	 * Method to get the list of attributes from a list of standard answers
	 *
	 * @param answersList
	 * @return the list of attributes
	 * @throws ValidationException
	 */
	private List<Attribute> getChildrenForQuestion(List<StandardAnswerType> answersList) throws ValidationException {

		List<Attribute> answerAttributeList = new ArrayList<>();

		if (answersList == null || answersList.isEmpty()) {
			throw new ValidationException("Answers in question are empty, creating answer for questions", ErrorCode.CONTENT_NOT_VALID);
		}

		// Sort answers by position
		List<StandardAnswerType> sortedAnswers = answersList.stream().sorted(new Comparator<StandardAnswerType>() {
			@Override
			public int compare(StandardAnswerType a1, StandardAnswerType a2) {
				return a1.getAnswerPosition().compareTo(a2.getAnswerPosition());
			}
		}).collect(Collectors.toList());

		for (StandardAnswerType answer : sortedAnswers) {

			// If answer type is not blank (YES and NO)
			// or answer is blank and is not hidden (explicit blank)
			if ((!answer.getStandardAnswerType().equals(ConverterConstants.ANSWER_TYPE_EMPTY)) || !answer.isHiddenAnswer()) {
				Attribute answerAtt = new Attribute();
				answerAtt.setAlias(answer.getAnswerIdentification());
				answerAtt.setExtraDataType(ExtraDataTypesEnum.ANSWER.getValue());
				answerAtt.setExtraDataValues(getExtraDataValuesForAnswer(answer.getAnswerInfo()));

				answerAttributeList.add(answerAtt);
			}
		}

		return answerAttributeList;
	}

	/**
	 * Method to get the list of attributes from a list of tiebreak answers
	 *
	 * @param answersList
	 * @return the list of attributes
	 * @throws ValidationException
	 */
	private List<Attribute> getChildrenForTiebreak(List<TiebreakAnswerType> answersList) throws ValidationException {

		List<Attribute> answerAttributeList = new ArrayList<>();

		if (answersList == null || answersList.isEmpty()) {
			throw new ValidationException("Answers in question are empty, creating answer for questions", ErrorCode.CONTENT_NOT_VALID);
		}

		// Sort answers by position
		List<TiebreakAnswerType> sortedAnswers = answersList.stream().sorted(new Comparator<TiebreakAnswerType>() {
			@Override
			public int compare(TiebreakAnswerType a1, TiebreakAnswerType a2) {
				return a1.getAnswerPosition().compareTo(a2.getAnswerPosition());
			}
		}).collect(Collectors.toList());

		for (TiebreakAnswerType answer : sortedAnswers) {

			// If answer type is not blank (YES and NO)
			// or answer is blank and is not hidden (explicit blank)
			if (answer.getStandardQuestionReference() != null) {

				Attribute answerAtt = new Attribute();
				answerAtt.setAlias(answer.getAnswerIdentification());
				answerAtt.setExtraDataType(ExtraDataTypesEnum.ANSWER.getValue());
				answerAtt.setExtraDataValues(getExtraDataValuesForAnswer(answer.getAnswerInfo()));

				answerAttributeList.add(answerAtt);
			}
		}

		return answerAttributeList;
	}

	/**
	 * Method to create a list of questions from a vote
	 *
	 * @param vote
	 * @return the list of questions
	 * @throws ValidationException
	 */
	private List<Question> createQuestionsList(VoteType vote) throws ValidationException {

		List<Question> questionsList = new ArrayList<>();

		for (BallotType ballot : vote.getBallot()) {

			if (ballot.getStandardBallot() != null) {
				boolean implicitBlank = existImplicitBlankInStd(ballot.getStandardBallot());

				Map<String, String> blankTextById = getBlankDescriptionForAnswersById(ballot.getStandardBallot().getAnswer(), getLanguage());
				List<String> choices = getChoicesForAnswers(ballot.getStandardBallot().getAnswer());
				Question question = createQuestion(ballot.getStandardBallot().getQuestionIdentification(), blankTextById, choices, implicitBlank);
				questionsList.add(question);

			} else if (ballot.getVariantBallot() != null) {
				List<Question> variantQuestion = createQuestions(ballot.getVariantBallot());
				questionsList.addAll(variantQuestion);
			}
		}

		return questionsList;
	}

	/**
	 * Method to get the description of the blank answer in a language
	 *
	 * @param answerList
	 * @param language
	 * @return
	 */
	private Map<String, String> getBlankDescriptionForAnswersById(List<StandardAnswerType> answerList, String language) {

		Map<String, String> blankDescriptionById = new HashMap<String, String>();

		for (StandardAnswerType answer : answerList) {
			if (answer.getStandardAnswerType().equals(ConverterConstants.ANSWER_TYPE_EMPTY)) {
				for (AnswerInformationType an : answer.getAnswerInfo()) {
					if (an.getLanguage().value().equals(language)) {
						blankDescriptionById.put(answer.getAnswerIdentification(), an.getAnswer());
						break;
					}
				}
			}
		}

		return blankDescriptionById;
	}

	/**
	 * Method to get the choices (excluding blank) for the question
	 *
	 * @param answerList
	 * @return list of choices
	 */
	private List<String> getChoicesForAnswers(List<StandardAnswerType> answerList) {
		List<String> choices = new ArrayList<>();

		for (StandardAnswerType answer : answerList) {
			// If answer is hidden is blank
			if (answer.isHiddenAnswer() == null || !answer.isHiddenAnswer()) {
				choices.add(answer.getAnswerIdentification());
			}
		}

		return choices;
	}

	/**
	 * Method to get the description of the blank answer in a language by answer
	 * identification.
	 *
	 * @param answerList
	 * @param language
	 * @return
	 */
	private Map<String, String> getBlankDescriptionForTiebreaks(List<TiebreakAnswerType> answerList, String language) {

		Map<String, String> blankTextById = new HashMap<String, String>();

		for (TiebreakAnswerType answer : answerList) {
			if (answer.getStandardQuestionReference() == null) {
				for (AnswerInformationType an : answer.getAnswerInfo()) {
					if (an.getLanguage().value().equals(language)) {
						blankTextById.put(answer.getAnswerIdentification(), an.getAnswer());
						break;
					}
				}
			}
		}

		return blankTextById;
	}

	/**
	 * Method to get the choices (excluding blank) for the question
	 *
	 * @param answerList
	 * @return list of choices
	 */
	private List<String> getChoicesForTiebreak(List<TiebreakAnswerType> answerList) {
		List<String> choices = new ArrayList<>();

		for (TiebreakAnswerType answer : answerList) {
			// If answer is hidden is blank
			if (answer.getStandardQuestionReference() != null) {
				choices.add(answer.getAnswerIdentification());
			}
		}

		return choices;
	}

	/**
	 * Method to create a question
	 *
	 * @param alias
	 * @param blankAnswerById
	 * @param choices
	 * @param isImplicit
	 * @return the question
	 */
	private Question createQuestion(String alias, Map<String, String> blankAnswerById, List<String> choices, boolean isImplicit) {

		Question question = new Question();
		question.setAlias(alias);
		if (blankAnswerById != null && !blankAnswerById.isEmpty()) {
			question.setBlankText(blankAnswerById.values().stream().findFirst().get());
			question.setBlankAlias(blankAnswerById.keySet().stream().findFirst().get());
		} else {
			question.setBlankAlias("");

		}
		question.setMax(ConverterConstants.QUESTION_MAX);
		if (isImplicit) {
			question.setMin(ConverterConstants.QUESTION_MIN_IMIPLICIT_BLANK);
		} else {
			question.setMin(ConverterConstants.QUESTION_MIN_EXPLICIT_BLANK);
			question.setBlankText(Constants.DEFAULT_BLANK_TEXT);
		}
		question.setAccumulation(ConverterConstants.DEFAULT_ACCUMULATION);
		question.setWriteIn(ConverterConstants.QUESTION_WRITE_IN);
		question.setFusions(new ArrayList<>());
		question.setChoices(choices);

		return question;
	}

	/**
	 * Method to create a list of question from a variant ballot
	 *
	 * @param ballot
	 * @return list of questions
	 */
	private List<Question> createQuestions(VariantBallotType ballot) {

		List<Question> questions = new ArrayList<>();

		// Read all standard questions
		for (StandardQuestionType question : ballot.getStandardQuestion()) {
			boolean implicitBlank = existImplicitBlankInStdVar(question);
			Map<String, String> blankTextById = getBlankDescriptionForAnswersById(question.getAnswer(), getLanguage());
			List<String> choices = getChoicesForAnswers(question.getAnswer());
			questions.add(createQuestion(question.getQuestionIdentification(), blankTextById, choices, implicitBlank));
		}

		// Read all tiebreaks
		for (TieBreakQuestionType tiebreak : ballot.getTieBreakQuestion()) {
			boolean implicitBlank = existImplicitBlankInTiebreak(tiebreak);
			Map<String, String> blankTextById = getBlankDescriptionForTiebreaks(tiebreak.getAnswer(), getLanguage());
			List<String> choices = getChoicesForTiebreak(tiebreak.getAnswer());
			questions.add(createQuestion(tiebreak.getQuestionIdentification(), blankTextById, choices, implicitBlank));
		}

		return questions;
	}

	/**
	 * This method returns true if exist an implicit blank in the given vote.
	 *
	 * @param stdBallot
	 * @return existImplicitBlank
	 */
	private boolean existImplicitBlankInStd(final StandardBallotType stdBallot) {

		boolean existImplicitBlank = false;

		if (stdBallot != null && stdBallot.getAnswer() != null && !stdBallot.getAnswer().isEmpty()) {
			for (StandardAnswerType stdAnswer : stdBallot.getAnswer()) {
				if (stdAnswer.getStandardAnswerType() != null && stdAnswer.getStandardAnswerType().equals(ConverterConstants.ANSWER_TYPE_EMPTY)
						&& stdAnswer.isHiddenAnswer()) {
					existImplicitBlank = true;
					break;
				}
			}
		}

		return existImplicitBlank;
	}

	/**
	 * @param stdVarQuestion
	 * @return existImplicitBlank
	 */
	private boolean existImplicitBlankInStdVar(StandardQuestionType stdVarQuestion) {

		boolean existImplicitBlank = false;

		if (stdVarQuestion.getAnswer() != null && !stdVarQuestion.getAnswer().isEmpty()) {
			for (StandardAnswerType stdAnswer : stdVarQuestion.getAnswer()) {
				if (stdAnswer.getStandardAnswerType() != null && stdAnswer.getStandardAnswerType().equals(ConverterConstants.ANSWER_TYPE_EMPTY)
						&& stdAnswer.isHiddenAnswer()) {
					existImplicitBlank = true;
					break;
				}
			}
		}

		return existImplicitBlank;
	}

	/**
	 * @param tbQuestion
	 * @return existImplicitBlank
	 */
	private boolean existImplicitBlankInTiebreak(TieBreakQuestionType tbQuestion) {

		boolean existImplicitBlank = true;

		if (tbQuestion.getAnswer() != null && !tbQuestion.getAnswer().isEmpty()) {
			for (TiebreakAnswerType tbAnswer : tbQuestion.getAnswer()) {
				if (tbAnswer.getStandardQuestionReference() == null && tbAnswer.isHiddenAnswer()) {
					existImplicitBlank = true;
					break;
				}
			}
		}

		return existImplicitBlank;
	}

	/**
	 * Get language
	 *
	 * @return
	 */
	public String getLanguage() {
		return language;
	}

	/**
	 * @return the implicitBlanks
	 */
	public List<Question> getImplicitBlanks() {
		return implicitBlanks;
	}

}
