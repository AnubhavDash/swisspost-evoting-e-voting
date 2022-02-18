/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCAnswer;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCQuestion;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Contest;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Attribute;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Question;

/**
 * The DCQuestionsBuilder type
 */
public class DCQuestionsBuilder {

	private DCAnswerBuilder answersBuilder = new DCAnswerBuilder();

	/**
	 * Build questions list.
	 *
	 * @param questions the questions
	 * @return the list
	 */
	public List<DCQuestion> buildQuestions(List<Attribute> questions, List<Question> propertyQuestions) {
		List<DCQuestion> questionList = new ArrayList<>();

		for (Attribute question : questions) {
			questionList.add(buildQuestion(question, propertyQuestions));
		}

		return questionList;
	}

	/**
	 * Method to build a rcc question
	 *
	 * @param question the question
	 * @return the rcc question
	 */
	private DCQuestion buildQuestion(final Attribute question, final List<Question> propertyQuestions) {
		LogHelper.log(LogAction.DATA_CONFIG, "Building DC for question " + question.getAlias(), LogSeverity.DEBUG);

		List<DCAnswer> answers = answersBuilder.buildAnswers(question.getChildren());

		// If implicit blank is true, add blank answer
		if (propertyQuestions != null && !propertyQuestions.isEmpty()) {

			Optional<Question> questionWithImplicitBlank = propertyQuestions.stream()
					.filter(o -> o.getBlankText() != null && !o.getBlankText().isEmpty() && !o.getBlankText().equals(Constants.DEFAULT_BLANK_TEXT)
							&& o.getAlias().equals(question.getAlias())).findFirst();

			if (questionWithImplicitBlank.isPresent()) {
				answers.add(new DCAnswer().withAlias(questionWithImplicitBlank.get().getBlankAlias()));
			}

		}

		return new DCQuestion().withAlias(question.getAlias()).withAnswerType(question.getAnswerType()).withOptions(answers);
	}

	/**
	 * Update questions list.
	 *
	 * @param targetQuestions       the target questions
	 * @param electionExportContest the election export options
	 * @return the list
	 */
	public List<DCQuestion> updateQuestions(List<DCQuestion> targetQuestions, Contest electionExportContest) {
		return targetQuestions.stream().map(target -> updateQuestion(target, electionExportContest)).collect(Collectors.toList());
	}

	/**
	 * Method to update a question
	 *
	 * @param target                the question
	 * @param electionExportContest the list of options
	 * @return the updated question
	 */
	private DCQuestion updateQuestion(DCQuestion target, Contest electionExportContest) {
		LogHelper.log(LogAction.DATA_CONFIG, "Updating DC for question " + target.getAlias(), LogSeverity.DEBUG);
		return target.withOptions(answersBuilder.updateOptions(target, electionExportContest));
	}
}
