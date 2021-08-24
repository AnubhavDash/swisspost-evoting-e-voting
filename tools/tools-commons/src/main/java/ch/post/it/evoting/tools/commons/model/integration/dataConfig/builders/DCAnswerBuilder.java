/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.exception.ElementNotFoundException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCAnswer;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCQuestion;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Contest;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Option;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Question;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Attribute;
import ch.post.it.evoting.tools.commons.utils.CollectionsUtils;

/**
 * The RCCOptionsBuilder type
 */
public class DCAnswerBuilder {

	/**
	 * Build answer list.
	 *
	 * @param answers the answers
	 * @return the list
	 */
	public List<DCAnswer> buildAnswers(List<Attribute> answers) {
		List<DCAnswer> answerList = new ArrayList<>();
		for (Attribute answer : answers) {
			answerList.add(buildOption(answer));
		}
		return answerList;
	}

	/**
	 * Method to build an rcc option
	 *
	 * @param answer the base answer
	 * @return the option
	 */
	private DCAnswer buildOption(Attribute answer) {

		LogHelper.log(LogAction.DATA_CONFIG, "Building DC for option " + answer.getAlias(), LogSeverity.DEBUG);
		DCAnswer dcAnswer = new DCAnswer();
		dcAnswer.setAlias(answer.getAlias());
		dcAnswer.setOptionType(answer.getAnswerType());
		dcAnswer.setOptionReferencedQuestion(answer.getQuestionReferenced());
		return dcAnswer;
	}

	/**
	 * Update options list.
	 *
	 * @param dcQuestion            the rcc options
	 * @param electionExportContest the election export options
	 * @return the list
	 */
	public List<DCAnswer> updateOptions(DCQuestion dcQuestion, Contest electionExportContest) {
		return dcQuestion.getOptions().stream().map(option -> updateOption(option, electionExportContest, dcQuestion.getAlias()))
				.collect(Collectors.toList());
	}

	/**
	 * Method to update an option
	 *
	 * @param target                the option to update
	 * @param electionExportContest the list of options
	 * @return the updated option
	 */
	private DCAnswer updateOption(DCAnswer target, Contest electionExportContest, String aliasQuestion) {
		LogHelper.log(LogAction.DATA_CONFIG, "Updating DC for option " + target.getAlias(), LogSeverity.DEBUG);

		Option option;

		try {
			Optional<ch.post.it.evoting.tools.commons.model.integration.electionExport.Attribute> optionalAtt = electionExportContest.getAttributes()
					.stream().filter(att -> att.getAlias() != null && att.getAlias().equals(target.getAlias())).findFirst();

			if (optionalAtt.isPresent()) {
				option = CollectionsUtils.findSingle(op -> op.getAttribute() != null && op.getAttribute().equals(optionalAtt.get().getId()),
						electionExportContest.getOptions(),
						String.format("Option with alias %s not found in election export", optionalAtt.get().getAlias()),
						String.format("Duplicate option with alias %s found in election export", optionalAtt.get().getAlias()));
				return target.withId(option.getId()).withPrimeNumber(new BigInteger(option.getRepresentation()));
			} else {
				Optional<ch.post.it.evoting.tools.commons.model.integration.electionExport.Attribute> optionalAttQuestion = electionExportContest
						.getAttributes().stream().filter(att -> att.getAlias() != null && att.getAlias().equals(aliasQuestion)).findFirst();
				if (optionalAttQuestion.isPresent()) {
					Optional<Question> optionalQuestion = electionExportContest.getQuestions().stream()
							.filter(q -> q.getAttribute() != null && q.getAttribute().equals(optionalAttQuestion.get().getId())).findFirst();
					if (optionalQuestion.isPresent()) {
						Optional<Option> optionalAttBlankAnsw = electionExportContest.getOptions().stream()
								.filter(op -> op.getAttribute() != null && op.getAttribute().equals(optionalQuestion.get().getBlankAttribute()))
								.findFirst();
						if (optionalAttBlankAnsw.isPresent()) {
							option = optionalAttBlankAnsw.get();
							return target.withId(option.getId()).withPrimeNumber(new BigInteger(option.getRepresentation()));
						}
					}
				}
			}

		} catch (ElementNotFoundException e) {
			LogHelper.log(LogAction.APP, e, LogSeverity.WARNING);
			return target;
		}

		return target;
	}

}
