/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.converter.utils;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import javax.xml.datatype.XMLGregorianCalendar;

import ch.post.it.evoting.ech.converter.constants.Attributes;
import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidatePositionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidateTextInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidateType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.IncumbentTextInfoType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.IncumbentType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListDescriptionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.OccupationalTitleInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.PartyAffiliationformationType;

public class CandidateAttributesUtils {

	/**
	 * Get a map with attributes for a candidate.
	 *
	 * @param candidateType
	 * @param candidatePosition
	 * @param list
	 * @param language
	 * @return the map
	 */
	public static Map<String, String> getAttributeCandidateMap(CandidateType candidateType, CandidatePositionType candidatePosition, ListType list,
			String language) {

		Map<String, String> map = new HashMap<>();

		if (candidateType == null) {
			map.put(Attributes.CANDIDATE_FIRST_NAME, "");
			map.put(Attributes.CANDIDATE_FAMILY_NAME, "");
			map.put(Attributes.CANDIDATE_BIRTHDATE, "");
			map.put(Attributes.CANDIDATE_AGE, "");
			map.put(Attributes.CANDIDATE_OCCUPATION, "");
			map.put(Attributes.CANDIDATE_GENDER, "");
			map.put(Attributes.CANDIDATE_MR_MRS, "");
			map.put(Attributes.CANDIDATE_TITLE, "");
			map.put(Attributes.CANDIDATE_TEXT, "");
			map.put(Attributes.CANDIDATE_CALL_NAME, "");
			map.put(Attributes.CANDIDATE_INCUMBENT_TEXT, "");
			map.put(Attributes.CANDIDATE_PARTY_AFFILIATION_SHORT, "");
			map.put(Attributes.CANDIDATE_PARTY_AFFILIATION_LONG, "");
		} else {
			map.put(Attributes.CANDIDATE_FIRST_NAME, candidateType.getFirstName() != null ? candidateType.getFirstName() : "");
			map.put(Attributes.CANDIDATE_FAMILY_NAME, candidateType.getFamilyName() != null ? candidateType.getFamilyName() : "");
			map.put(Attributes.CANDIDATE_BIRTHDATE, candidateType.getDateOfBirth() != null ? candidateType.getDateOfBirth().toString() : "");
			map.put(Attributes.CANDIDATE_AGE, calculateAge(candidateType.getDateOfBirth()));
			map.put(Attributes.CANDIDATE_OCCUPATION, getOccupationalTitle(candidateType.getOccupationalTitle(), language));
			map.put(Attributes.CANDIDATE_GENDER, candidateType.getSex() != null ? candidateType.getSex() : "");
			map.put(Attributes.CANDIDATE_MR_MRS, candidateType.getMrMrs() != null ? candidateType.getMrMrs() : "");
			map.put(Attributes.CANDIDATE_TITLE, candidateType.getTitle() != null ? candidateType.getTitle() : "");
			map.put(Attributes.CANDIDATE_TEXT, getCandidateText(candidateType.getCandidateText(), language));
			map.put(Attributes.CANDIDATE_CALL_NAME, candidateType.getCallName() != null ? candidateType.getCallName() : "");
			map.put(Attributes.CANDIDATE_INCUMBENT_TEXT, getIncumbentText(candidateType.getIncumbent(), language));
			putPartyAffiliation(map, candidateType, language);

		}

		map.put(Attributes.CANDIDATE_TEXT_ON_POSITION, getCandidateTextOnPosition(candidatePosition, candidateType, language));
		map.put(Attributes.CANDIDATE_REFERENCE_ON_POSITION, getCandidateReferenceOnPosition(candidatePosition, candidateType));

		map.put(Attributes.CANDIDATE_CONTACT_ADDRESS, "");
		map.put(Attributes.CANDIDATE_POLITICAL_ADDRESS, "");

		putListDescription(map, list, language);

		return map;
	}

	/**
	 * Calculate age from a gregorian calendar date.
	 *
	 * @param birthdate
	 * @return the age
	 */
	private static String calculateAge(XMLGregorianCalendar birthdate) {

		Calendar calendar = birthdate.toGregorianCalendar();
		SimpleDateFormat sdf = new SimpleDateFormat(ConverterConstants.DATE_FORMAT_NO_TIME);
		String bd = sdf.format(calendar.getTime());

		LocalDate start = LocalDate.parse(bd);
		LocalDate end = LocalDate.now();
		long years = ChronoUnit.YEARS.between(start, end);

		return String.valueOf(years);

	}

	/**
	 * Get occupational title from occupational candidate
	 *
	 * @param occupationalTitleType
	 * @param language
	 * @return the occupational title
	 */
	private static String getOccupationalTitle(OccupationalTitleInformationType occupationalTitleType, String language) {

		if (occupationalTitleType == null || occupationalTitleType.getOccupationalTitleInfo() == null) {
			return "";
		}

		for (OccupationalTitleInformationType.OccupationalTitleInfo occupationalTitle : occupationalTitleType.getOccupationalTitleInfo()) {
			if (occupationalTitle.getLanguage().value().equals(language)) {
				return occupationalTitle.getOccupationalTitle();
			}
		}
		return "";
	}

	/**
	 * Get text on position from candidate.
	 *
	 * @param candidatePosition
	 * @param candidateType
	 * @param language
	 * @return the text on position
	 */
	private static String getCandidateTextOnPosition(CandidatePositionType candidatePosition, CandidateType candidateType, String language) {

		if (candidatePosition == null || candidatePosition.getCandidateTextOnPosition() == null
				|| candidatePosition.getCandidateTextOnPosition().getCandidateTextInfo() == null) {
			if (candidateType != null && candidateType.getCandidateText() != null && candidateType.getCandidateText().getCandidateTextInfo() != null
					&& !candidateType.getCandidateText().getCandidateTextInfo().isEmpty()) {
				for (CandidateTextInformationType.CandidateTextInfo candidateText : candidateType.getCandidateText().getCandidateTextInfo()) {
					if (candidateText.getLanguage().value().equals(language)) {
						return candidateText.getCandidateText();
					}
				}
			} else {
				return "";
			}
		}

		for (CandidateTextInformationType.CandidateTextInfo candidateText : candidatePosition.getCandidateTextOnPosition().getCandidateTextInfo()) {
			if (candidateText.getLanguage().value().equals(language)) {
				return candidateText.getCandidateText();
			}
		}
		return "";
	}

	/**
	 * Get reference on position of a candidate
	 *
	 * @param candidatePosition
	 * @param candidateType
	 * @return
	 */
	private static String getCandidateReferenceOnPosition(CandidatePositionType candidatePosition, CandidateType candidateType) {

		if (candidatePosition == null || candidatePosition.getCandidateReferenceOnPosition() == null || candidatePosition
				.getCandidateReferenceOnPosition().isEmpty()) {
			if (candidateType != null && candidateType.getReferenceOnPosition() != null && !candidateType.getReferenceOnPosition().isEmpty()) {
				return candidateType.getReferenceOnPosition();
			} else {
				return "";
			}
		}

		return candidatePosition.getCandidateReferenceOnPosition();
	}

	/**
	 * Get candidate text from candidate.
	 *
	 * @param candidateInfo
	 * @param language
	 * @return the candidate text
	 */
	private static String getCandidateText(CandidateTextInformationType candidateInfo, String language) {

		if (candidateInfo == null || candidateInfo.getCandidateTextInfo() == null) {
			return "";
		}

		for (CandidateTextInformationType.CandidateTextInfo candidateText : candidateInfo.getCandidateTextInfo()) {
			if (candidateText.getLanguage().value().equals(language)) {
				return candidateText.getCandidateText();
			}
		}
		return "";
	}

	/**
	 * This method puts in map LIST_DESCRIPTION and LIST_DESCRIPTION_SHORT
	 * attributes.
	 *
	 * @param map
	 * @param list
	 * @param language
	 */
	private static void putListDescription(Map<String, String> map, ListType list, String language) {

		if (list != null && list.getListDescription() != null && list.getListDescription().getListDescriptionInfo() != null && !list
				.getListDescription().getListDescriptionInfo().isEmpty()) {
			for (ListDescriptionInformationType.ListDescriptionInfo listDescriptionText : list.getListDescription().getListDescriptionInfo()) {
				// Get List description for actual language
				if (listDescriptionText.getLanguage() != null && listDescriptionText.getLanguage().value().equals(language)) {
					map.put(Attributes.LIST_DESCRIPTION, listDescriptionText.getListDescription());
					if (listDescriptionText.getListDescriptionShort() != null) {
						map.put(Attributes.LIST_DESCRIPTION_SHORT, listDescriptionText.getListDescriptionShort());
					} else {
						map.put(Attributes.LIST_DESCRIPTION_SHORT, "");
					}

					break;
				}
			}
		} else {
			map.put(Attributes.LIST_DESCRIPTION, "");
			map.put(Attributes.LIST_DESCRIPTION_SHORT, "");
		}
	}

	/**
	 * This method returns the incumbent text
	 *
	 * @param incumbentType
	 * @param language
	 * @return
	 */
	private static String getIncumbentText(IncumbentType incumbentType, String language) {

		if (incumbentType != null && incumbentType.isIncumbent() && incumbentType.getIncumbentText() != null
				&& incumbentType.getIncumbentText().getIncumbentTextInfo() != null && !incumbentType.getIncumbentText().getIncumbentTextInfo()
				.isEmpty()) {
			for (IncumbentTextInfoType incumbentText : incumbentType.getIncumbentText().getIncumbentTextInfo()) {
				if (incumbentText.getLanguage().value().equals(language)) {
					return incumbentText.getIncumbentText();
				}
			}
		}

		return "";
	}

	/**
	 * This method puts the attributes CANDIDATE_PARTY_AFFILIATION_SHORT and
	 * CANDIDATE_PARTY_AFFILIATION_LONG in the received map
	 *
	 * @param map
	 * @param candidate
	 * @param language
	 */
	private static void putPartyAffiliation(Map<String, String> map, CandidateType candidate, String language) {

		if (candidate != null && candidate.getPartyAffiliation() != null && candidate.getPartyAffiliation().getPartyAffiliationInfo() != null
				&& !candidate.getPartyAffiliation().getPartyAffiliationInfo().isEmpty()) {
			for (PartyAffiliationformationType.PartyAffiliationInfo partyAffiliation : candidate.getPartyAffiliation().getPartyAffiliationInfo()) {
				// Get party affiliation for actual language
				if (partyAffiliation.getLanguage() != null && partyAffiliation.getLanguage().value().equals(language)) {
					map.put(Attributes.CANDIDATE_PARTY_AFFILIATION_SHORT, partyAffiliation.getPartyAffiliationShort());
					if (partyAffiliation.getPartyAffiliationLong() != null) {
						map.put(Attributes.CANDIDATE_PARTY_AFFILIATION_LONG, partyAffiliation.getPartyAffiliationLong());
					} else {
						map.put(Attributes.CANDIDATE_PARTY_AFFILIATION_LONG, "");
					}

					break;
				}
			}
		} else {
			map.put(Attributes.CANDIDATE_PARTY_AFFILIATION_SHORT, "");
			map.put(Attributes.CANDIDATE_PARTY_AFFILIATION_LONG, "");
		}
	}
}
