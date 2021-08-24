/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import ch.post.it.evoting.ech.converter.constants.Attributes;
import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.constants.ExtraDataTypesEnum;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidatePositionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidateTextInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidateType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListDescriptionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListUnionDescriptionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VarListTextInfoType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Attribute;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.AttributeList;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.AttributeProperties;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ExtraDataValues;

public class ListsBuilder {

	private String language;

	/**
	 * Instantiates a new Lists builder.
	 *
	 * @param language the language
	 */
	public ListsBuilder(String language) {
		this.language = language;
	}

	/**
	 * Method to create a list of attributes from a electionInformation
	 *
	 * @param electionInformation
	 * @param candidatesMap
	 * @return the list of attributes
	 * @throws ValidationException
	 */
	public List<Attribute> getPartyList(ElectionInformationType electionInformation, Map<String, CandidateType> candidatesMap,
			Map<String, ListUnionDescriptionType> apparentments, Map<String, ListUnionDescriptionType> sousApparentments, boolean hasInitialCumul,
			AttributeProperties attributeFile) throws ValidationException {

		List<Attribute> partyList = new ArrayList<>();

		if (electionInformation == null || electionInformation.getList() == null || electionInformation.getList().isEmpty()) {
			throw new ValidationException("No list, creating lists", ErrorCode.CONTENT_NOT_VALID);
		}

		LogHelper.log(LogAction.ELECTION_IMPORT, "Creating lists for election " + electionInformation.getElection().getElectionIdentification(),
				LogSeverity.DEBUG);

		// Sort lists depending on the order
		List<ListType> sortedLists = electionInformation.getList().stream().sorted(new Comparator<ListType>() {
			@Override
			public int compare(ListType l1, ListType l2) {
				return l1.getListOrderOfPrecedence().compareTo(l2.getListOrderOfPrecedence());
			}
		}).collect(Collectors.toList());

		for (ListType list : sortedLists) {
			if (!list.isListEmpty()) {
				partyList.add(createParty(list, candidatesMap, apparentments, sousApparentments, hasInitialCumul, false, attributeFile));
			}
		}

		return partyList;
	}

	/**
	 * Get attribute lists when only candidates happens
	 *
	 * @param electionInformation
	 * @param candidatesWithListMap
	 * @param candidatesWithoutListMap
	 * @param apparentments
	 * @param sousApparentments
	 * @param hasInitialCumul
	 * @param attributeFile
	 * @return list of attributes
	 * @throws ValidationException
	 */
	public List<Attribute> getPartyListForOnlyCandidates(ElectionInformationType electionInformation,
			Map<String, CandidateType> candidatesWithListMap, Map<String, CandidateType> candidatesWithoutListMap,
			Map<String, ListUnionDescriptionType> apparentments, Map<String, ListUnionDescriptionType> sousApparentments, boolean hasInitialCumul,
			AttributeProperties attributeFile) throws ValidationException {

		List<Attribute> partyList = new ArrayList<>();

		LogHelper.log(LogAction.ELECTION_IMPORT,
				"Creating lists for election only candidates: " + electionInformation.getElection().getElectionIdentification(), LogSeverity.DEBUG);

		// Join candidates with lists and without them
		Map<String, CandidateType> candidatesMap = new HashMap<>();
		if (!candidatesWithoutListMap.isEmpty()) {
			candidatesMap.putAll(candidatesWithoutListMap);
		}
		if (candidatesWithListMap.isEmpty()) {
			candidatesMap.putAll(candidatesWithListMap);
		}

		// Create attributes for candidates with lists
		if (!candidatesWithListMap.isEmpty()) {
			List<Attribute> existingParties = getPartyList(electionInformation, candidatesMap, apparentments, sousApparentments, hasInitialCumul,
					attributeFile);
			partyList.addAll(existingParties);
		}

		// Create attributes for candidates without lists
		if (!candidatesWithoutListMap.isEmpty()) {
			// Sort candidate by position
			List<CandidateType> candidateList = candidatesWithoutListMap.values().stream().sorted((c1, c2) -> {
				if (c1.getPosition() != null && c2.getPosition() != null) {
					return c1.getPosition().compareTo(c2.getPosition());
				}
				return 0;
			}).collect(Collectors.toList());

			for (CandidateType entry : candidateList) {
				ListType list = createList(entry, partyList.size() + 1);
				partyList.add(createParty(list, candidatesMap, apparentments, sousApparentments, hasInitialCumul, true, attributeFile));
			}
		}

		return partyList;
	}

	/**
	 * Create a list.
	 *
	 * @param list
	 * @param candidatesMap
	 * @param apparentments
	 * @param sousApparentments
	 * @param hasInitialCumul
	 * @param isOnlyCandidates
	 * @return the attribute.
	 */
	private Attribute createParty(ListType list, Map<String, CandidateType> candidatesMap, Map<String, ListUnionDescriptionType> apparentments,
			Map<String, ListUnionDescriptionType> sousApparentments, boolean hasInitialCumul, boolean isOnlyCandidates,
			AttributeProperties attributeProperties) throws ValidationException {

		Attribute party = new Attribute();

		party.setAlias(list.getListIdentification());
		party.setExtraDataType(ExtraDataTypesEnum.LIST.getValue());

		// Apparentments
		ListUnionDescriptionType apparentment = null;
		if (apparentments != null && apparentments.get(list.getListIdentification()) != null) {
			apparentment = apparentments.get(list.getListIdentification());
		} else if (apparentments != null && !apparentments.isEmpty()) {
			apparentment = new ListUnionDescriptionType();
		}
		// Sous-Apparentments
		ListUnionDescriptionType sousApparentment = null;
		if (sousApparentments != null && sousApparentments.get(list.getListIdentification()) != null) {
			sousApparentment = sousApparentments.get(list.getListIdentification());
		} else if (sousApparentments != null && !sousApparentments.isEmpty()) {
			sousApparentment = new ListUnionDescriptionType();
		}

		CandidatesBuilder candidateBuilder = new CandidatesBuilder(getLanguage());
		Attribute candidateForOnlyCandidates = null;

		// Set candidates in lists
		if (!list.isListEmpty()) {
			List<Attribute> candidates = candidateBuilder
					.getCandidateList(list, candidatesMap, hasInitialCumul, attributeProperties, isOnlyCandidates);
			if (isOnlyCandidates) {
				candidateForOnlyCandidates = (candidates != null && !candidates.isEmpty()) ? candidates.get(0) : null;
			}
			party.setChildren(candidates);
		}

		if (isOnlyCandidates) {
			party.setExtraDataValues(getAttributeListOnlyCandidate(candidateForOnlyCandidates));
		} else {
			party.setExtraDataValues(getExtraDataValueForList(list, apparentment, sousApparentment, attributeProperties.getAttributeList()));
		}

		return party;
	}

	/**
	 * Get the extra data values for the list
	 *
	 * @param list
	 * @return list of extra data values
	 */
	private List<ExtraDataValues> getExtraDataValueForList(ListType list, ListUnionDescriptionType apparentment,
			ListUnionDescriptionType sousApparentment, List<AttributeList> attributeList) throws ValidationException {

		List<ExtraDataValues> extraDataValuesList = new ArrayList<>();

		// List description
		extraDataValuesList.addAll(getExtraDataValuesFromList(list, attributeList));

		// Apparentment description
		if (apparentment != null) {
			if (apparentment.getListUnionDescriptionInfo() != null && !apparentment.getListUnionDescriptionInfo().isEmpty()) {
				for (ListUnionDescriptionType.ListUnionDescriptionInfo listUnionDescriptionText : apparentment.getListUnionDescriptionInfo()) {
					// Get Apparentment description for actual language
					if (listUnionDescriptionText.getLanguage() != null && listUnionDescriptionText.getLanguage().value().equals(getLanguage())) {

						ExtraDataValues value = new ExtraDataValues();
						value.setText(listUnionDescriptionText.getListUnionDescription());
						extraDataValuesList.add(value);
						break;
					}
				}
			} else if (apparentment.getListUnionDescriptionInfo() == null || apparentment.getListUnionDescriptionInfo().isEmpty()) {
				ExtraDataValues value = new ExtraDataValues();
				value.setText("");
				extraDataValuesList.add(value);
			}
		}

		// Sous-apparentment description
		if (sousApparentment != null) {
			if (sousApparentment.getListUnionDescriptionInfo() != null && !sousApparentment.getListUnionDescriptionInfo().isEmpty()) {
				for (ListUnionDescriptionType.ListUnionDescriptionInfo listUnionDescriptionText : sousApparentment.getListUnionDescriptionInfo()) {
					// Get Sous-apparentment description for actual language
					if (listUnionDescriptionText.getLanguage() != null && listUnionDescriptionText.getLanguage().value().equals(getLanguage())) {

						ExtraDataValues value = new ExtraDataValues();
						value.setText(listUnionDescriptionText.getListUnionDescription());
						extraDataValuesList.add(value);
						break;
					}
				}
			} else if (sousApparentment.getListUnionDescriptionInfo() == null || sousApparentment.getListUnionDescriptionInfo().isEmpty()) {
				ExtraDataValues value = new ExtraDataValues();
				value.setText("");
				extraDataValuesList.add(value);
			}
		}

		return extraDataValuesList;
	}

	/**
	 * Get the extra data value for only candidate
	 *
	 * @param candidate
	 * @return
	 */
	private List<ExtraDataValues> getAttributeListOnlyCandidate(Attribute candidate) {

		List<ExtraDataValues> extraDataValuesList = new ArrayList<>();

		if (candidate != null && candidate.getExtraDataValues() != null && !candidate.getExtraDataValues().isEmpty()) {
			extraDataValuesList.add(candidate.getExtraDataValues().get(0));
		}

		return extraDataValuesList;
	}

	/**
	 * Get the list of extra data values for a list corresponding to its
	 * attribute properties.
	 *
	 * @param list
	 * @param attributeList
	 * @return the extra data values
	 * @throws ValidationException
	 */
	private List<ExtraDataValues> getExtraDataValuesFromList(ListType list, List<AttributeList> attributeList) throws ValidationException {

		List<ExtraDataValues> extraDataValueList = new ArrayList<>();

		if (attributeList == null || attributeList.isEmpty()) {
			throw new ValidationException("There are no uiProperties for the list", ErrorCode.CONTENT_NOT_VALID);
		}

		// Get properties and values for the lists
		Map<String, String> dataListMap = getDataListMap(list);

		for (AttributeList attList : attributeList) {

			String type = attList.getType();
			for (Map.Entry<String, String> entry : dataListMap.entrySet()) {
				type = type.replaceAll("%" + entry.getKey() + "%", dataListMap.get(entry.getKey()));
			}

			ExtraDataValues extraDataValue = new ExtraDataValues();
			extraDataValue.setText(type);

			extraDataValueList.add(extraDataValue);
		}

		return extraDataValueList;
	}

	/**
	 * Get the map with all possible properties for a list.
	 *
	 * @param list
	 * @return the map
	 * @throws ValidationException
	 */
	private Map<String, String> getDataListMap(ListType list) throws ValidationException {

		Map<String, String> dataListMap = new HashMap<>();

		if (list == null) {
			throw new ValidationException("List is empty", ErrorCode.CONTENT_NOT_VALID);
		}

		// List description
		if (list.getListDescription() != null && list.getListDescription().getListDescriptionInfo() != null && !list.getListDescription()
				.getListDescriptionInfo().isEmpty()) {
			for (ListDescriptionInformationType.ListDescriptionInfo listDescriptionText : list.getListDescription().getListDescriptionInfo()) {
				// Get List description for actual language
				if (listDescriptionText.getLanguage() != null && listDescriptionText.getLanguage().value().equals(getLanguage())) {
					dataListMap.put(Attributes.LIST_DESCRIPTION, listDescriptionText.getListDescription());
					if (listDescriptionText.getListDescriptionShort() != null) {
						dataListMap.put(Attributes.LIST_DESCRIPTION_SHORT, listDescriptionText.getListDescriptionShort());
					} else {
						dataListMap.put(Attributes.LIST_DESCRIPTION_SHORT, "");
					}

					break;
				}
			}
		} else {
			dataListMap.put(Attributes.LIST_DESCRIPTION, "");
			dataListMap.put(Attributes.LIST_DESCRIPTION_SHORT, "");
		}

		// List indenture
		if (list.getListIndentureNumber() != null) {
			dataListMap.put(Attributes.LIST_INDENTURE_NUMBER, list.getListIndentureNumber());
		} else {
			dataListMap.put(Attributes.LIST_INDENTURE_NUMBER, "");
		}

		// List order of precedence
		if (list.getListOrderOfPrecedence() != null) {
			dataListMap.put(Attributes.LIST_ORDER_PROCEDENCE, list.getListOrderOfPrecedence().toString());
		} else {
			dataListMap.put(Attributes.LIST_ORDER_PROCEDENCE, "");
		}

		// VarList1
		if (list.getVarListText1() != null && list.getVarListText1().getVarListTextInfo() != null && !list.getVarListText1().getVarListTextInfo()
				.isEmpty()) {
			for (VarListTextInfoType varInfo : list.getVarListText1().getVarListTextInfo()) {
				if (varInfo.getLanguage().value().equals(getLanguage())) {
					dataListMap.put(Attributes.LIST_VAR_LIST_1_TEXT, varInfo.getVarListText());
				}
			}
		} else {
			dataListMap.put(Attributes.LIST_VAR_LIST_1_TEXT, "");
		}

		// VarList2
		if (list.getVarListText2() != null && list.getVarListText2().getVarListTextInfo() != null && !list.getVarListText2().getVarListTextInfo()
				.isEmpty()) {
			for (VarListTextInfoType varInfo : list.getVarListText2().getVarListTextInfo()) {
				if (varInfo.getLanguage().value().equals(getLanguage())) {
					dataListMap.put(Attributes.LIST_VAR_LIST_2_TEXT, varInfo.getVarListText());
				}
			}
		} else {
			dataListMap.put(Attributes.LIST_VAR_LIST_2_TEXT, "");
		}

		return dataListMap;
	}

	/**
	 * @return the language
	 */
	private String getLanguage() {
		return language;
	}

	/**
	 * Create list of candidate, in only candidates
	 *
	 * @param candidate
	 * @param orderOfPrecedence
	 * @return the list
	 */
	private ListType createList(CandidateType candidate, int orderOfPrecedence) {
		ListType list = new ListType();

		list.setListIdentification(Constants.PREFIX_ONLY_CAND_LIST + candidate.getCandidateIdentification());
		String indentureNumber = candidate.getPosition() != null ? candidate.getPosition().toString() : String.valueOf(orderOfPrecedence);
		list.setListIndentureNumber(indentureNumber);
		list.setListDescription(createDescriptionForList(candidate.getCandidateText()));
		list.setListOrderOfPrecedence(BigInteger.valueOf(orderOfPrecedence));
		list.setCandidatePosition(createCandidatePosition(candidate));

		return list;
	}

	/**
	 * This method create description for a list, with the given candidate text.
	 *
	 * @param candidateText
	 * @return the description
	 */
	private ListDescriptionInformationType createDescriptionForList(CandidateTextInformationType candidateText) {

		ListDescriptionInformationType listDescription = new ListDescriptionInformationType();

		List<ListDescriptionInformationType.ListDescriptionInfo> listDescriptionInfo = new ArrayList<>();

		// Set candidate text in different languages
		if (candidateText != null && candidateText.getCandidateTextInfo() != null && !candidateText.getCandidateTextInfo().isEmpty()) {
			for (CandidateTextInformationType.CandidateTextInfo candidateTextInfo : candidateText.getCandidateTextInfo()) {
				// Create a description list for each candidate text
				ListDescriptionInformationType.ListDescriptionInfo descriptionList = new ListDescriptionInformationType.ListDescriptionInfo();
				descriptionList.setListDescription(candidateTextInfo.getCandidateText());
				descriptionList.setLanguage(candidateTextInfo.getLanguage());
				listDescriptionInfo.add(descriptionList);
			}
		}

		listDescription.setListDescriptionInfo(listDescriptionInfo);

		return listDescription;
	}

	/**
	 * Create candidate position for the list when only candidate happens.
	 *
	 * @param candidate
	 * @return the candidate position
	 */
	private List<CandidatePositionType> createCandidatePosition(CandidateType candidate) {

		List<CandidatePositionType> candidateList = new ArrayList<CandidatePositionType>();

		CandidatePositionType candidatePosition = new CandidatePositionType();

		candidatePosition.setCandidateListIdentification(candidate.getCandidateIdentification());
		candidatePosition.setCandidateIdentification(candidate.getCandidateIdentification());
		candidatePosition.setPositionOnList(ConverterConstants.POSITION_ON_LIST_ONLY_CAND);
		candidatePosition.setCandidateReferenceOnPosition("");
		candidateList.add(candidatePosition);

		return candidateList;
	}

}
