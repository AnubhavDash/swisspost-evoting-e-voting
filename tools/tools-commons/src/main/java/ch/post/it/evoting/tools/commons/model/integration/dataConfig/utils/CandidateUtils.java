/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.dataConfig.utils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Attribute;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Contest;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Option;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Question;

public class CandidateUtils {

	/**
	 * Get the blank options from election export
	 *
	 * @param electionExpContest
	 * @return
	 */
	public static List<Option> getBlankCandidateOptions(Contest electionExpContest) {

		List<Option> blankOptions = null;

		if (electionExpContest != null && electionExpContest.getAttributes() != null && !electionExpContest.getAttributes().isEmpty()) {
			// Search in attributes
			Optional<Attribute> opAtt = electionExpContest.getAttributes().stream()
					.filter(att -> att.getAlias() != null && att.getAlias().equals(Constants.QUESTION_CANDIDATE)).findFirst();
			if (opAtt.isPresent()) {
				// Search in questions
				Optional<Question> opQ = electionExpContest.getQuestions().stream()
						.filter(q -> q.getAttribute() != null && q.getAttribute().equals(opAtt.get().getId())).findFirst();
				if (opQ.isPresent()) {
					// Search in options
					blankOptions = electionExpContest.getOptions().stream()
							.filter(op -> op.getAttribute() != null && op.getAttribute().equals(opQ.get().getBlankAttribute()))
							.collect(Collectors.toList());
				}
			}
		}

		return blankOptions;
	}

}
