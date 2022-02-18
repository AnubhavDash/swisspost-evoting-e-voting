/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.converter.tools;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.ech.converter.utils.BuildersUtils;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidateType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionDescriptionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListUnionDescriptionType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.AttributeList;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.AttributeProperties;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.CandidateList;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.EIContest;

/**
 * The type Election builder.
 */
public class ElectionBuilder {

	private String language;

	/**
	 * Instantiates a new Election builder.
	 *
	 * @param language the language
	 */
	public ElectionBuilder(String language) {
		this.language = language;
	}

	/**
	 * Create a contest of election type.
	 *
	 * @param electionInformation
	 * @param attributeProperties
	 * @return the contest
	 * @throws ValidationException
	 */
	public EIContest createContest(final ElectionInformationType electionInformation, AttributeProperties attributeProperties)
			throws ValidationException {

		EIContest contest = new EIContest();

		validateParameters(electionInformation, attributeProperties);

		// Set alias and entity in contest
		contest.setEntityId(ConverterConstants.CONTEST_PRE + electionInformation.getElection().getElectionIdentification());
		contest.setAlias(electionInformation.getElection().getElectionIdentification());

		LogHelper.log(LogAction.ELECTION_IMPORT, "Creating contest with alias " + contest.getAlias(), LogSeverity.DEBUG);

		// Set properties to contest
		if (electionInformation.getElection().getTypeOfElection().equals(BigInteger.valueOf(ConverterConstants.LIST_TYPE_PROPORTIONAL))
				|| electionInformation.getElection().getTypeOfElection().equals(BigInteger.valueOf(ConverterConstants.LIST_TYPE_MAJORITY))) {

			setTitleAndDescriptionToContest(contest, electionInformation);
			// Always true for list&candidates
			contest.setFullBlank("true");

			// Get attributes extraDataTypes
			// Attributes of list
			Map<String, String> attributesListMap = getAttributeListMap(attributeProperties.getAttributeList());
			new HashMap<String, String>();
			// Attributes of candidates
			Map<String, String> attributesCandidateMap = getAttributeCandidateMap(attributeProperties.getCandidateList());

			// Apparentments
			Map<String, ListUnionDescriptionType> apparentments = BuildersUtils
					.getApparentments(electionInformation, ConverterConstants.APPARENTMENT_TYPE);
			Map<String, String> attributesAppMap = null;
			if (apparentments != null && !apparentments.isEmpty()) {
				attributesAppMap = BuildersUtils.getAttributeForListMap(attributeProperties.getApparentmentList(), getLanguage(),
						electionInformation.getElection().getElectionIdentification());
			}

			// Sous-Apparentments
			Map<String, ListUnionDescriptionType> sousApparentments = BuildersUtils
					.getApparentments(electionInformation, ConverterConstants.SOUS_APPARENTMENT_TYPE);
			Map<String, String> attributesSousAppMap = null;
			if (sousApparentments != null && !sousApparentments.isEmpty()) {
				attributesSousAppMap = BuildersUtils.getAttributeForListMap(attributeProperties.getSousApparentmentList(), getLanguage(),
						electionInformation.getElection().getElectionIdentification());
			}

			// Initial accumulation
			Map<String, String> attributesInitialAccumulMap = null;
			boolean hasInitialCumul = hasInitialAcummulations(electionInformation.getList(),
					electionInformation.getElection().getCandidateAccumulation().intValue());
			if (hasInitialCumul) {
				attributesInitialAccumulMap = BuildersUtils.getAttributeForListMap(attributeProperties.getInitialAccumulationList(), getLanguage(),
						electionInformation.getElection().getElectionIdentification());
			}

			Map<String, CandidateType> candidatesWithListByIdMap = getCandidatesDataByIdMap(electionInformation, true);

			Map<String, CandidateType> candidatesWithoutListByIdMap = getCandidatesDataByIdMap(electionInformation, false);

			ListsBuilder listBuilder = new ListsBuilder(getLanguage());
			QuestionBuilder questionBuilder = new QuestionBuilder(getLanguage());

			contest.setTemplate(Constants.LIST_AND_CANDIDATES);

			// Check only candidates
			boolean onlyCandidate = false;
			if (electionInformation.getElection().getTypeOfElection().equals(BigInteger.valueOf(ConverterConstants.LIST_TYPE_MAJORITY))
					&& !candidatesWithoutListByIdMap.isEmpty()) {
				contest.setAttributes(listBuilder
						.getPartyListForOnlyCandidates(electionInformation, candidatesWithListByIdMap, candidatesWithoutListByIdMap, apparentments,
								sousApparentments, hasInitialCumul, attributeProperties));
				onlyCandidate = true;
			} else {
				contest.setAttributes(listBuilder
						.getPartyList(electionInformation, candidatesWithListByIdMap, apparentments, sousApparentments, hasInitialCumul,
								attributeProperties));
			}
			contest.setQuestions(questionBuilder.createQuestions(electionInformation, hasInitialCumul, onlyCandidate));

			// Position On List
			Map<String, String> attributesPositionOnListMap = new HashMap<>();
			if (!onlyCandidate) {
				attributesPositionOnListMap = BuildersUtils.getAttributeForListMap(attributeProperties.getPositionOnListList(), getLanguage(),
						electionInformation.getElection().getElectionIdentification());
			}

			contest.setExtraDataTypes(BuildersUtils
					.getExtraDataTypesElection(attributesListMap, attributesCandidateMap, attributesAppMap, attributesSousAppMap,
							attributesInitialAccumulMap, attributesPositionOnListMap, onlyCandidate, language));
		}

		return contest;
	}

	/**
	 * Validate input parameters. It throws an exception if any validation is
	 * not correct.
	 *
	 * @param electionInformation
	 * @param attributeFile
	 * @throws ValidationException
	 */
	private void validateParameters(final ElectionInformationType electionInformation, AttributeProperties attributeFile) throws ValidationException {

		if (electionInformation.getElection() == null || electionInformation.getElection().getElectionIdentification() == null || electionInformation
				.getElection().getElectionIdentification().isEmpty()) {
			throw new ValidationException("Election identification is null or empty", ErrorCode.CONTENT_NOT_VALID);
		}
		if (electionInformation.getElection().getNumberOfMandates() == null) {
			throw new ValidationException("Number of seats for contest " + electionInformation.getElection().getElectionIdentification() + " is null",
					ErrorCode.CONTENT_NOT_VALID);
		}

		if (electionInformation.getElection().getTypeOfElection() == null) {
			throw new ValidationException(
					"Type of Election for contest " + electionInformation.getElection().getElectionIdentification() + " is null",
					ErrorCode.CONTENT_NOT_VALID);
		}

		if (attributeFile == null) {
			throw new ValidationException("Attributes properties are null", ErrorCode.CONTENT_NOT_VALID);
		}
		if (attributeFile.getCandidateList() == null) {
			throw new ValidationException("Attribute properties of candidates are null", ErrorCode.CONTENT_NOT_VALID);
		}
	}

	/**
	 * Set title and description properties to contest.
	 *
	 * @param contest
	 * @param electionInformation
	 * @throws ValidationException
	 */
	private void setTitleAndDescriptionToContest(EIContest contest, ElectionInformationType electionInformation) throws ValidationException {

		boolean isLanguageFound = false;

		for (ElectionDescriptionInformationType.ElectionDescriptionInfo elecDescriptionInfo : electionInformation.getElection()
				.getElectionDescription().getElectionDescriptionInfo()) {
			if (elecDescriptionInfo.getLanguage().value().equals(language)) {
				if (elecDescriptionInfo.getElectionDescription() == null || elecDescriptionInfo.getElectionDescription().isEmpty()) {
					throw new ValidationException(
							"Election description for contest " + contest.getAlias() + " in language " + language + " is missing",
							ErrorCode.CONTENT_NOT_VALID);
				} else {
					contest.setTitle(elecDescriptionInfo.getElectionDescription());
					contest.setDescription(elecDescriptionInfo.getElectionDescription());
					contest.setExplanationText("");
				}
				isLanguageFound = true;
				break;
			}
		}

		if (!isLanguageFound) {
			throw new ValidationException("Election description info for " + contest.getAlias() + " in language " + language + " is missing",
					ErrorCode.CONTENT_NOT_VALID);
		}
	}

	/**
	 * Get a map candidateId, candidate
	 *
	 * @param electionInformation
	 * @return the map
	 * @throws ValidationException
	 */
	private Map<String, CandidateType> getCandidatesDataByIdMap(final ElectionInformationType electionInformation, final boolean withLists)
			throws ValidationException {

		Map<String, CandidateType> candidatesByListMap = new HashMap<>();

		if (electionInformation == null || electionInformation.getCandidate() == null || electionInformation.getCandidate().isEmpty()) {
			throw new ValidationException("Candidates for election are empty", ErrorCode.CONTENT_NOT_VALID);
		}

		electionInformation.getCandidate().stream().forEach(c -> {
			if (electionInformation.getList() != null && !electionInformation.getList().isEmpty()) {
				boolean candidateWithList = false;
				for (ListType l : electionInformation.getList()) {
					if (isCandidateInList(l, c.getCandidateIdentification())) {
						candidateWithList = true;
						// If candidates with list,
						// add the found candidate and look for the next
						// candidate
						if (withLists) {
							candidatesByListMap.put(c.getCandidateIdentification(), c);
						}
						break;
					}
				}
				// If candidates without list, add the found one
				if (!withLists && !candidateWithList) {
					candidatesByListMap.put(c.getCandidateIdentification(), c);
				} else if (withLists && !candidateWithList) {
					// If the election is with lists but the candidate is not in
					// any list, warning
					LogHelper.log(LogAction.ELECTION_IMPORT, "Candidate without list: " + c.getCandidateIdentification(), LogSeverity.WARNING);
				}
			}
		});

		return candidatesByListMap;
	}

	/**
	 * This method checks if a candidate is in the list.
	 *
	 * @param list
	 * @param candidateIdentification
	 * @return
	 */
	private boolean isCandidateInList(ListType list, String candidateIdentification) {

		boolean candidateInList = false;

		if (list != null && list.getCandidatePosition() != null && !list.getCandidatePosition().isEmpty()) {
			if (list.getCandidatePosition().stream()
					.filter(cP -> cP.getCandidateIdentification() != null && cP.getCandidateIdentification().equals(candidateIdentification))
					.findFirst().isPresent()) {
				candidateInList = true;
			}
		}

		return candidateInList;
	}

	/**
	 * Get attribute list map
	 *
	 * @param attributeListList
	 * @return
	 * @throws ValidationException
	 */
	private Map<String, String> getAttributeListMap(List<AttributeList> attributeListList) throws ValidationException {

		Map<String, String> attributeListMap = new HashMap<>();

		if (attributeListList != null && !attributeListList.isEmpty()) {
			for (AttributeList attList : attributeListList) {
				if (attList.getType() == null) {
					throw new ValidationException("There is not a key for list attributes", ErrorCode.CONTENT_NOT_VALID);
				}
				if (attList.getTranslation() == null || attList.getTranslation().get(getLanguage()) == null) {
					throw new ValidationException(
							"Attribute for translation in language <" + getLanguage() + "> missing for " + attList.getType() + " in uiProperties",
							ErrorCode.CONTENT_NOT_VALID);
				}
				attributeListMap.put(attList.getKey(), attList.getTranslation().get(getLanguage()));
			}
		}

		return attributeListMap;
	}

	/**
	 * Get attribute candidates map
	 *
	 * @param attributeCandidateList
	 * @return
	 * @throws ValidationException
	 */
	private Map<String, String> getAttributeCandidateMap(List<CandidateList> attributeCandidateList) throws ValidationException {

		Map<String, String> attributeCandidateMap = new HashMap<>();

		if (attributeCandidateList != null && !attributeCandidateList.isEmpty()) {
			for (CandidateList attCand : attributeCandidateList) {
				if (attCand.getType() == null) {
					throw new ValidationException("There is not key for candidate attributes", ErrorCode.CONTENT_NOT_VALID);
				}
				if (attCand.getTranslation() == null || attCand.getTranslation().get(getLanguage()) == null) {
					throw new ValidationException(
							"Attribute for translation in language <" + getLanguage() + "> missing for " + attCand.getType() + " in uiProperties",
							ErrorCode.CONTENT_NOT_VALID);
				}
				attributeCandidateMap.put(attCand.getKey(), attCand.getHeader().get(getLanguage()));
			}
		}

		return attributeCandidateMap;
	}

	/**
	 * This method returns true if all requirements are accomplished to have
	 * initial accumulation.
	 *
	 * @param lists
	 * @param cumul
	 * @return
	 */
	private boolean hasInitialAcummulations(List<ListType> lists, int cumul) throws ValidationException {

		boolean hasInitialAccumulation = false;

		if (lists != null && !lists.isEmpty() && cumul > 0) {
			for (ListType list : lists) {
				if (!list.isListEmpty() && list.getCandidatePosition() != null && !list.getCandidatePosition().isEmpty()) {
					List<String> evaluatedCandidates = new ArrayList<>();
					// Get a list of candidate identifications
					List<String> candidateIdentificationList = list.getCandidatePosition().stream().map(cP -> cP.getCandidateIdentification())
							.collect(Collectors.toList());
					// List to save the number of repetitions per candidate
					List<Integer> repetitionsPerCandidates = new ArrayList<>();

					for (String cand : candidateIdentificationList) {
						if (!evaluatedCandidates.contains(cand)) {
							int occurrences = Collections.frequency(candidateIdentificationList, cand);
							if (occurrences > 1) {
								hasInitialAccumulation = true;
							}
							repetitionsPerCandidates.add(occurrences);
							evaluatedCandidates.add(cand);
						}
					}
					if (Collections.max(repetitionsPerCandidates) > cumul) {
						throw new ValidationException("Number of repeated candidates for list " + list.getListIdentification()
								+ " is greater than candidateAccumulation value", ErrorCode.CONTENT_NOT_VALID);
					}
				}
			}
		}

		return hasInitialAccumulation;
	}

	/**
	 * @return the language
	 */
	public String getLanguage() {
		return language;
	}

}
