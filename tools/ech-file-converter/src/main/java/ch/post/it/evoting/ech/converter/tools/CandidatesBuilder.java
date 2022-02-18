/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import ch.post.it.evoting.ech.converter.constants.Attributes;
import ch.post.it.evoting.ech.converter.utils.CandidateAttributesUtils;
import ch.post.it.evoting.tools.commons.constants.ExtraDataTypesEnum;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidatePositionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidateType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Attribute;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.AttributeProperties;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.CandidateList;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ExtraDataValues;

public class CandidatesBuilder {

	private String language;

	/**
	 * Instantiates a new Candidates builder.
	 *
	 * @param language the language
	 */
	public CandidatesBuilder(String language) {
		this.language = language;
	}

	/**
	 * Method to get the children of a list
	 *
	 * @param list
	 * @param candidatesMap
	 * @param hasInitialCumul
	 * @param attributeProperties
	 * @return List<Attribute>
	 * @throws ValidationException
	 */
	public List<Attribute> getCandidateList(ListType list, Map<String, CandidateType> candidatesMap, boolean hasInitialCumul,
			AttributeProperties attributeProperties, boolean isOnlyCandidates) throws ValidationException {

		List<Attribute> attributesList = new ArrayList<>();

		if (candidatesMap == null || candidatesMap.isEmpty()) {
			throw new ValidationException("No candidates were found to create candidates", ErrorCode.CONTENT_NOT_VALID);
		}

		if (list == null || list.getListIdentification() == null || list.getCandidatePosition() == null || list.getCandidatePosition().isEmpty()) {
			throw new ValidationException("List to create candidates is empty", ErrorCode.CONTENT_NOT_VALID);
		}

		LogHelper.log(LogAction.ELECTION_IMPORT, "Creating candidates for list " + list.getListIdentification(), LogSeverity.DEBUG);

		// Sort candidates
		final List<CandidatePositionType> sortedCandidates = list.getCandidatePosition().stream().sorted(new Comparator<CandidatePositionType>() {
			@Override
			public int compare(CandidatePositionType c1, CandidatePositionType c2) {
				return c1.getPositionOnList().compareTo(c2.getPositionOnList());
			}
		}).collect(Collectors.toList());

		Set<String> idCandidateList = new TreeSet<>();
		for (CandidatePositionType candidatePosition : sortedCandidates) {

			int cumul = 1;
			String positions = "";
			if (hasInitialCumul && !idCandidateList.contains(candidatePosition.getCandidateIdentification())) {
				List<CandidatePositionType> initialCumul = getInitialAccumulationForCandidate(list, candidatePosition);
				if (initialCumul != null) {
					cumul = initialCumul.size();
					List<String> positionList = initialCumul.stream().map(c -> c.getPositionOnList().toString()).collect(Collectors.toList());
					positions = positions + String.join(",", positionList);
					List<String> idCandidates = initialCumul.stream().map(c -> c.getCandidateIdentification()).collect(Collectors.toList());
					idCandidateList.addAll(idCandidates);
				}
			} else if (hasInitialCumul && idCandidateList.contains(candidatePosition.getCandidateIdentification())) {
				continue;
			}

			CandidateType candidate = candidatesMap.get(candidatePosition.getCandidateIdentification());

			if (candidate == null) {
				throw new ValidationException(
						"Candidate position " + candidatePosition.getCandidateListIdentification() + " is not defined as a candidate",
						ErrorCode.CONTENT_NOT_VALID);
			}

			// In case position is empty (no initialCumul), then get the
			// candidate position
			positions = positions.isEmpty() ? candidatePosition.getPositionOnList().toString() : positions;

			attributesList.add(createCandidate(candidate, candidatePosition, list, cumul, hasInitialCumul, positions,
					attributeProperties.getCandidateList(), isOnlyCandidates));
		}

		return attributesList;
	}

	/**
	 * Create a candidate.
	 *
	 * @param candidateToCreate
	 * @param candidatePosition
	 * @param list
	 * @param candidateAccumulation
	 * @param hasInitialCumul
	 * @param positions
	 * @param candidateList
	 * @param isOnlyCandidates
	 * @return
	 * @throws ValidationException
	 */
	private Attribute createCandidate(CandidateType candidateToCreate, CandidatePositionType candidatePosition, ListType list,
			int candidateAccumulation, boolean hasInitialCumul, String positions, List<CandidateList> candidateList, boolean isOnlyCandidates)
			throws ValidationException {

		Attribute candidateResult = new Attribute();

		if (candidatePosition == null || candidatePosition.getCandidateListIdentification() == null
				|| candidatePosition.getPositionOnList() == null) {
			throw new ValidationException("Candidate is null for list " + list.getListIdentification() + ", creating candidate",
					ErrorCode.CONTENT_NOT_VALID);
		}

		candidateResult.setAlias(candidatePosition.getCandidateListIdentification());
		if (candidatePosition.getCandidateIdentification() != null) {
			candidateResult.setCandidateId(candidatePosition.getCandidateIdentification());
		}

		candidateResult.setExtraDataType(ExtraDataTypesEnum.CANDIDATE.getValue());
		candidateResult.setExtraDataValues(
				getExtraDataValueForCandidate(candidateToCreate, candidatePosition, list, candidateAccumulation, hasInitialCumul, positions,
						candidateList, isOnlyCandidates));

		return candidateResult;
	}

	/**
	 * Method to get the extra data values for a candidate
	 *
	 * @param candidate
	 * @param candidatePosition
	 * @param list
	 * @param candidateAccumulation
	 * @param hasInitialCumul
	 * @param positions
	 * @param candidateList
	 * @param isOnlyCandidates
	 * @return
	 * @throws ValidationException
	 */
	private List<ExtraDataValues> getExtraDataValueForCandidate(CandidateType candidate, CandidatePositionType candidatePosition, ListType list,
			int candidateAccumulation, boolean hasInitialCumul, String positions, List<CandidateList> candidateList, boolean isOnlyCandidates)
			throws ValidationException {

		List<ExtraDataValues> extraDataValuesList = new ArrayList<>();

		// Get attributes from properties
		Map<String, String> map = CandidateAttributesUtils.getAttributeCandidateMap(candidate, candidatePosition, list, getLanguage());
		for (CandidateList attCand : candidateList) {

			ExtraDataValues extraDataValue = new ExtraDataValues();
			extraDataValue.setText(getTextValue(attCand, map));
			extraDataValuesList.add(extraDataValue);
		}

		// Get attribute for accumulation
		if (hasInitialCumul) {
			ExtraDataValues value = new ExtraDataValues();
			value.setText(String.valueOf(candidateAccumulation));
			extraDataValuesList.add(value);
		}

		// Position on List
		if (!isOnlyCandidates) {
			ExtraDataValues value = new ExtraDataValues();
			value.setText(positions);
			extraDataValuesList.add(value);
		}

		return extraDataValuesList;

	}

	/**
	 * This method returns a list of accumulated candidates.
	 *
	 * @param list
	 * @param candidatePosition
	 * @return the list of object
	 */
	private List<CandidatePositionType> getInitialAccumulationForCandidate(ListType list, CandidatePositionType candidatePosition) {

		List<CandidatePositionType> accumulatedCandidate = null;

		if (list != null && list.getCandidatePosition() != null && !list.getCandidatePosition().isEmpty()) {
			accumulatedCandidate = new ArrayList<>();
			for (CandidatePositionType candInList : list.getCandidatePosition()) {
				if (candInList.getCandidateIdentification() != null && candInList.getCandidateIdentification()
						.equals(candidatePosition.getCandidateIdentification())) {
					accumulatedCandidate.add(candInList);
				}

			}
		}

		return accumulatedCandidate;
	}

	/**
	 * Get the value for the type given in candidate, corresponding to the map
	 * of information of candidate.
	 *
	 * @param candidate
	 * @param map
	 * @return the string
	 */
	private String getTextValue(CandidateList candidate, Map<String, String> map) throws ValidationException {

		String type = candidate.getType();

		if (candidate.getTranslation() != null && candidate.getTranslation().get(getLanguage()) != null && !candidate.getTranslation()
				.get(getLanguage()).isEmpty()) {
			type = candidate.getTranslation().get(getLanguage());
		}

		for (Map.Entry<String, String> entry : map.entrySet()) {
			// Checking attribute has value
			// except Incumbent, despite of having no value
			// it is valid
			if (type.contains("%" + entry.getKey() + "%") && !entry.getKey().equals(Attributes.CANDIDATE_INCUMBENT_TEXT) && map.get(entry.getKey())
					.isEmpty()) {
				throw new ValidationException("There is not value for " + entry.getKey(), ErrorCode.CONTENT_NOT_VALID);
			}

			type = type.replaceAll("%" + entry.getKey() + "%", map.get(entry.getKey()));
		}

		return type;
	}

	/**
	 * @return the language
	 */
	public String getLanguage() {
		return language;
	}

}
