/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCCandidatePosition;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.utils.CandidateUtils;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Contest;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Option;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Attribute;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ExtraDataTypes;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Question;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Type1;

/**
 * The DCCandidatePositionBuilder type
 */
public class DCCandidatePositionBuilder {

	/**
	 * Build candidate positions list.
	 *
	 * @param candidates the candidates
	 * @return the list
	 */
	public List<DCCandidatePosition> buildCandidatePositions(List<Attribute> candidates, List<Question> questions, ExtraDataTypes extraDataTypes) {

		List<DCCandidatePosition> dcCandidates = new ArrayList<DCCandidatePosition>();

		// Search in attributes the initial accumulation one
		// If there is not any attribute of this kind, then
		// The position will be -1
		if (candidates != null && !candidates.isEmpty()) {
			boolean hasInitialCumulAttribute = false;
			int positionOfInitialCumulAttribute = 0;
			if (extraDataTypes != null && extraDataTypes.getCandidateType() != null && !extraDataTypes.getCandidateType().isEmpty()) {
				for (Type1 type : extraDataTypes.getCandidateType()) {
					if (type.getKey() != null && type.getKey().equals(Constants.INITIAL_ACCUMULATION_KEY)) {
						hasInitialCumulAttribute = true;
						break;
					}
					positionOfInitialCumulAttribute++;
				}
				if (!hasInitialCumulAttribute) {
					positionOfInitialCumulAttribute = -1;
				}
			}

			for (Attribute attCand : candidates) {
				dcCandidates.add(buildCandidatePosition(attCand, questions, positionOfInitialCumulAttribute));
			}
		}

		return dcCandidates;
	}

	/**
	 * @param candidate
	 * @param questions
	 * @param positionOfInitialCumulAttribute
	 * @return
	 */
	private DCCandidatePosition buildCandidatePosition(Attribute candidate, List<Question> questions, int positionOfInitialCumulAttribute) {
		LogHelper.log(LogAction.DATA_CONFIG, "Building DC for Candidate Position " + candidate.getAlias(), LogSeverity.DEBUG);

		boolean isBlank = false;
		if (questions != null && !questions.isEmpty()) {
			for (Question q : questions) {
				if (q.getAlias().equals(Constants.QUESTION_CANDIDATE) && q.getBlankAliasCandidateList() != null && q.getBlankAliasCandidateList()
						.contains(candidate.getAlias())) {
					isBlank = true;
				}
			}
		}

		BigInteger initalAccumulation = BigInteger.ONE;
		if (positionOfInitialCumulAttribute > -1 && candidate.getExtraDataValues() != null && !candidate.getExtraDataValues().isEmpty()) {
			for (int i = 0; i < candidate.getExtraDataValues().size(); i++) {
				if (i == positionOfInitialCumulAttribute && candidate.getExtraDataValues().get(i).getText() != null) {
					initalAccumulation = new BigInteger(candidate.getExtraDataValues().get(i).getText());
				}
			}
		}

		return new DCCandidatePosition().withIsBlank(isBlank).withAlias(candidate.getCandidateId()).withCandidateListId(candidate.getAlias())
				.withInitialAccumulation(initalAccumulation);
	}

	/**
	 * Get blank candidate list.
	 *
	 * @param question
	 * @return
	 */
	public List<DCCandidatePosition> buildBlankCandidateList(Question question) {

		List<DCCandidatePosition> blankCandidateList = new ArrayList<>();

		if (question != null && question.getBlankAliasCandidateList() != null && !question.getBlankAliasCandidateList().isEmpty()) {

			for (String aliasCandidate : question.getBlankAliasCandidateList()) {
				blankCandidateList.add(new DCCandidatePosition().withIsBlank(true).withAlias(aliasCandidate).withCandidateListId(aliasCandidate));
			}
		}

		return blankCandidateList;
	}

	/**
	 * Update candidate positions list.
	 *
	 * @param candidates         the candidates
	 * @param electionExpContest the election export options
	 * @return the list
	 */
	public List<DCCandidatePosition> updateCandidatePositions(List<DCCandidatePosition> candidates, Contest electionExpContest) {
		return candidates.stream().map(target -> updateCandidatePosition(target, electionExpContest)).collect(Collectors.toList());
	}

	/**
	 * Method to update CandidatePosition
	 *
	 * @param target             the candidate position to update
	 * @param electionExpContest the list of options
	 * @return the updated candidate position
	 */
	private DCCandidatePosition updateCandidatePosition(DCCandidatePosition target, Contest electionExpContest) {
		LogHelper.log(LogAction.DATA_CONFIG, "Updating DC for option " + target.getCandidateListId() + " in list", LogSeverity.DEBUG);

		Optional<ch.post.it.evoting.tools.commons.model.integration.electionExport.Attribute> opAtt = electionExpContest.getAttributes().stream()
				.filter(att -> att.getAlias() != null && att.getAlias().equals(target.getCandidateListId())).findFirst();

		if (opAtt.isPresent()) {
			List<Option> optionList = electionExpContest.getOptions().stream()
					.filter(op -> op.getAttribute() != null && op.getAttribute().equals(opAtt.get().getId())).collect(Collectors.toList());
			if (optionList != null && !optionList.isEmpty()) {
				List<BigInteger> primeNumberList = new ArrayList<>();
				for (Option op : optionList) {
					primeNumberList.add(new BigInteger(op.getRepresentation()));
				}
				return target.withPrimeNumber(primeNumberList);
			}
		} else {
			LogHelper.log(LogAction.DATA_CONFIG, "Attribute with alias " + target.getCandidateListId() + " is not found in election_config.json",
					LogSeverity.WARNING);
		}

		return target;
	}

	/**
	 * @param candidates
	 * @param electionExpContest
	 * @return
	 */
	public List<DCCandidatePosition> updateBlankCandidatePositions(List<DCCandidatePosition> candidates, Contest electionExpContest) {

		List<Option> blankOptions = CandidateUtils.getBlankCandidateOptions(electionExpContest);

		if (blankOptions != null && !blankOptions.isEmpty()) {
			int i = 0;
			for (DCCandidatePosition blankCandidate : candidates) {

				List<BigInteger> primeNumberList = new ArrayList<>();
				primeNumberList.add(new BigInteger(blankOptions.get(i).getRepresentation()));
				blankCandidate.withPrimeNumber(primeNumberList);
				i++;
			}
		}

		return candidates;
	}
}
