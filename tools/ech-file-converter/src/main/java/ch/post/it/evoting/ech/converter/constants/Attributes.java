/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.constants;

/**
 * The type Attributes.
 */
public class Attributes {

	/**
	 * The constant LIST_DESCRIPTION.
	 */
	public static final String LIST_DESCRIPTION = "listDescription";

	/**
	 * The constant LIST_DESCRIPTION_SHORT
	 */
	public static final String LIST_DESCRIPTION_SHORT = "listDescriptionShort";

	/**
	 * The constant LIST_INDENTURE_NUMBER
	 */
	public static final String LIST_INDENTURE_NUMBER = "listIndentureNumber";

	/**
	 * The constant LIST_ORDER_PROCEDENCE
	 */
	public static final String LIST_ORDER_PROCEDENCE = "listOrderOfPrecedence";

	/**
	 * The constant LIST_TOTAL_POSITION.
	 */
	public static final String LIST_TOTAL_POSITION = "listTotalPositions";

	/**
	 * The constant varListText1
	 */
	public static final String LIST_VAR_LIST_1_TEXT = "varListText1";

	/**
	 * The constant varListText2
	 */
	public static final String LIST_VAR_LIST_2_TEXT = "varListText2";

	/**
	 * The constant CANDIDATE_FIRST_NAME.
	 */
	public static final String CANDIDATE_FIRST_NAME = "candidateFirstName";

	/**
	 * The constant CANDIDATE_FAMILY_NAME.
	 */
	public static final String CANDIDATE_FAMILY_NAME = "candidateFamilyName";

	/**
	 * The constant CANDIDATE_BIRTHDATE.
	 */
	public static final String CANDIDATE_BIRTHDATE = "candidateDateOfBirth";

	/**
	 * The constant CANDIDATE_AGE.
	 */
	public static final String CANDIDATE_AGE = "candidateAge";

	/**
	 * The constant CANDIDATE_OCCUPATION.
	 */
	public static final String CANDIDATE_OCCUPATION = "candidateOccupationTitle";

	/**
	 * The constant CANDIDATE_GENDER.
	 */
	public static final String CANDIDATE_GENDER = "candidateGender";

	/**
	 * The constant CANDIDATE_MR_MRS.
	 */
	public static final String CANDIDATE_MR_MRS = "candidateMrMrs";

	/**
	 * The constant CANDIDATE_TITLE.
	 */
	public static final String CANDIDATE_TITLE = "candidateTitle";

	/**
	 * The constant CANDIDATE_TEXT_ON_POSITION.
	 */
	public static final String CANDIDATE_TEXT_ON_POSITION = "candidateTextOnPosition";

	/**
	 * The constant CANDIDATE_TEXT.
	 */
	public static final String CANDIDATE_TEXT = "candidateText";

	/**
	 * The constant CANDIDATE_REFERENCE_ON_POSITION.
	 */
	public static final String CANDIDATE_REFERENCE_ON_POSITION = "candidateReferenceOnPosition";

	/**
	 * The constant CANDIDATE_CONTACT_ADDRESS.
	 */
	public static final String CANDIDATE_CONTACT_ADDRESS = "candidateContactAddress";

	/**
	 * The constant CANDIDATE_POLITICAL_ADDRESS.
	 */
	public static final String CANDIDATE_POLITICAL_ADDRESS = "candidatePoliticalAddress";

	/**
	 * The constant CANDIDATE_CALL_NAME
	 */
	public static final String CANDIDATE_CALL_NAME = "candidateCallName";

	/**
	 * The constant CANDIDATE_INCUMBENT_TEXT
	 */
	public static final String CANDIDATE_INCUMBENT_TEXT = "incumbentText";

	/**
	 * The constant CANDIDATE_PARTY_AFFILIATION_SHORT
	 */
	public static final String CANDIDATE_PARTY_AFFILIATION_SHORT = "partyAffiliationShort";

	/**
	 * The constant CANDIDATE_PARTY_AFFILIATION_LONG
	 */
	public static final String CANDIDATE_PARTY_AFFILIATION_LONG = "partyAffiliationLong";

	public static final int MIN_CAND_ATT = 1;

	public static final int MAX_CAND_ATT = 3;

	public static final String CAND_ATT = "candidate.";

	public static final String ATT = "attribute";

	public static final int MIN_LIST_ATT = 1;

	public static final int MAX_LIST_ATT = 3;

	public static final String LIST_ATT = "list.";

	public static final String TEXT = "text";

	public static final String HEADER = "header";

	public static final String TRANSLATION = "translation.";

	public static final String APPARENTMTENT_KEY = "list.attribute.4.header.translation.";

	public static final String APPARENTMTENT_TYPE = "%listUnion%";

	public static final String APPARENTMTENT_ATT = "apparentment";

	public static final String SOUS_APPARENTMTENT_KEY = "list.attribute.5.header.translation.";

	public static final String SOUS_APPARENTMTENT_TYPE = "%subListUnion%";

	public static final String SOUS_APPARENTMTENT_ATT = "sousApparentment";

	public static final String INITIAL_CUMUL_KEY = "candidate.attribute.4.header.translation.";

	public static final String INITIAL_CUMUL_TYPE = "%initialAccumulation%";

	public static final String INITIAL_CUMUL_ATT = "initialAccumulation";

	public static final String POSITION_ON_LIST_KEY = "candidate.attribute.5.header.translation.";

	public static final String POSITION_ON_LIST_TYPE = "%positionOnList%";

	public static final String POSITION_ON_LIST_ATT = "positionOnList";

	/**
	 * constructor
	 */
	private Attributes() {

	}
}
