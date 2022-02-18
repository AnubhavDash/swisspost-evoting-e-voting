/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.constants;

import java.math.BigInteger;

/**
 * The type Converter constants.
 */
public class ConverterConstants {

	/**
	 * The constant CONTEST_PRE.
	 */
	public static final String CONTEST_PRE = "contest_";

	/**
	 * The constant BALLOT_PRE.
	 */
	public static final String BALLOT_PRE = "ballot";

	/**
	 * The constant VOTING_CARD_SET_PRE.
	 */
	public static final String VOTING_CARD_SET_PRE = "vcs_";

	/**
	 * The constant ELECTORAL_AUTHORITY.
	 */
	public static final String ELECTORAL_AUTHORITY = "ea1";

	/**
	 * The constant BALLOT_BOX_PRE.
	 */
	public static final String BALLOT_BOX_PRE = "bb_";

	/**
	 * The constant MEMBER_1.
	 */
	public static final String MEMBER_1 = "Member 1";

	/**
	 * The constant MEMBER_2.
	 */
	public static final String MEMBER_2 = "Member 2";

	/**
	 * The constant MINIMUM_THRESHOLD.
	 */
	public static final String MINIMUM_THRESHOLD = "1";

	/**
	 * The constant CONTEST_TYPE_VOTATION.
	 */
	public static final String CONTEST_TYPE_VOTATION = "options";

	/**
	 * The constant CONTEST_TYPE_ELECTION.
	 */
	public static final String CONTEST_TYPE_ELECTION = "election";

	/**
	 * The constant CONTEST_TYPE_ELECTION_PREFET.
	 */
	public static final String CONTEST_TYPE_ELECTION_PREFET = "prefect";

	/**
	 * The constant SIGNED_BY.
	 */
	public static final String SIGNED_BY = "EB_ENV";

	/**
	 * The constant SIGNED_ITEM.
	 */
	public static final String SIGNED_ITEM = "VERIFICATION_DATA";

	/**
	 * The constant SIGNED_SERIAL_NUMBER.
	 */
	public static final String SIGNED_SERIAL_NUMBER = "";

	/**
	 * The constant OPTION_CANDIDATE.
	 */
	public static final String OPTION_CANDIDATE = "candidate";

	/**
	 * The constant OPTION_LIST.
	 */
	public static final String OPTION_LIST = "list";

	/**
	 * The constant OPTION_LIST_GROUP.
	 */
	public static final String OPTION_LIST_GROUP = "listgroup";

	/**
	 * The constant ALIAS_NOT_FOUND.
	 */
	public static final String ALIAS_NOT_FOUND = "alias_not_found";

	/**
	 * The constant DATE_FORMAT_TO.
	 */
	public static final String DATE_FORMAT_TO = "yyyy-MM-dd'T'HH:mm:ss'Z'";

	/**
	 * The constant DATE_FORMAT_FROM.
	 */
	public static final String DATE_FORMAT_FROM = "dd/MM/yyyy HH:mm";

	/**
	 * The constant DATE_FORMAT_SHORT.
	 */
	public static final String DATE_FORMAT_SHORT = "yyyy-MM-dd HH:mm";

	/**
	 * The constant DATE_FORMAT_NO_TIME.
	 */
	public static final String DATE_FORMAT_NO_TIME = "yyyy-MM-dd";

	/**
	 * The constant GMT.
	 */
	public static final String GMT = "GMT";

	/**
	 * The constant BALLOT_BOXES_DIRECTORY.
	 */
	public static final String BALLOT_BOXES_DIRECTORY = "ballotBoxes";

	/**
	 * The constant XML_FILE_EXTENSION.
	 */
	public static final String XML_FILE_EXTENSION = ".xml";

	/**
	 * The constant ZIP_FILE_EXTENSION.
	 */
	public static final String ZIP_FILE_EXTENSION = ".zip";

	/**
	 * The constant LANGUAGE_GERMAN.
	 */
	public static final String LANGUAGE_GERMAN = "de";

	/**
	 * The constant LANGUAGE_ITALIAN.
	 */
	public static final String LANGUAGE_ITALIAN = "it";

	/**
	 * The constant LANGUAGE_FRENCH.
	 */
	public static final String LANGUAGE_FRENCH = "fr";

	/**
	 * The constant LANGUAGE_ROMAN.
	 */
	public static final String LANGUAGE_ROMAN = "rm";

	/**
	 * The constant LIMIT_ALIAS.
	 */
	public static final int LIMIT_ALIAS = 47;

	/**
	 * The constant LIMIT_TITLE.
	 */
	public static final int LIMIT_TITLE = 97;

	/**
	 * The constant LIMIT_DESCRIPTION.
	 */
	public static final int LIMIT_DESCRIPTION = 197;

	/**
	 * The constant BLANK_CANDIDATE_ALIAS_TEMPLATE.
	 */
	public static final String BLANK_CANDIDATE_ALIAS_TEMPLATE = "%s_BLC@@@%s";

	/**
	 * The constant LIST_TYPE_PROPORTIONALL.
	 */
	public static final int LIST_TYPE_PROPORTIONAL = 1;

	/**
	 * The constant LIST_TYPE_MAJORITY
	 */
	public static final int LIST_TYPE_MAJORITY = 2;

	/**
	 * The constant ANSWER_TYPE_EMPTY
	 */
	public static final String ANSWER_TYPE_EMPTY = "EMPTY";

	/**
	 * The constant ANSWER_TYPE_YES
	 */
	public static final String ANSWER_TYPE_YES = "YES";

	/**
	 * The constant ANSWER_TYPE_NO
	 */
	public static final String ANSWER_TYPE_NO = "NO";

	/**
	 * The constant QUESTION_MAX
	 */
	public static final String QUESTION_MAX = "1";

	/**
	 * The constant QUESTION_MIN_EXPLICIT_BLANK
	 */
	public static final String QUESTION_MIN_EXPLICIT_BLANK = "1";

	/**
	 * The constant QUESTION_MIN_IMIPLICIT_BLANK
	 */
	public static final String QUESTION_MIN_IMIPLICIT_BLANK = "0";

	/**
	 * The constant QUESTION_WRITE_IN
	 */
	public static final String QUESTION_WRITE_IN = "false";

	/**
	 * The constant DEFAULT_ACCUMULATION
	 */
	public static final String DEFAULT_ACCUMULATION = "1";

	/**
	 * The constant DEFAULT_MIN_LISTS
	 */
	public static final String DEFAULT_MIN_LISTS = "0";

	/**
	 * The constant DEFAULT_MIN_CANDIDATES
	 */
	public static final String DEFAULT_MIN_CANDIDATES = "1";

	/**
	 * The constant APPARENTMENT_TYPE
	 */
	public static final int APPARENTMENT_TYPE = 1;

	/**
	 * The constant SOUS_APPARENTMENT_TYPE
	 */
	public static final int SOUS_APPARENTMENT_TYPE = 2;

	/**
	 * The constant EXTRA_DATA_TYPE_OPTION
	 */
	public static final String EXTRA_DATA_TYPE_OPTION = "text";

	/**
	 * The constant PATTERN_DATE_FROM_CONFIG
	 */
	public static final String PATTERN_DATE_FROM_CONFIG = "yyyy-MM-dd";

	/**
	 * The constant PATTERN_DATE_TO_VOTING_CARD
	 */
	public static final String PATTERN_DATE_TO_VOTING_CARD = "ddMMyyyy";

	/**
	 * The constant PATTERN_SPLIT_WRITE_INS
	 */
	public static final String PATTERN_SPLIT_WRITE_INS = "#";

	/**
	 * The constant POSITION_ON_LIST_ONLY_CAND
	 */
	public static final BigInteger POSITION_ON_LIST_ONLY_CAND = BigInteger.ONE;

	public static final String TEMPORARY_SIV = "temporaryFailedVotes.csv";

	public static final String TEMPORARY_SVV = "temporarySuccesfulVotes.csv";

	public static final String description_FR = "Liste description";

	public static final String description_DE = "Liste Beschreibung";

	public static final String description_IT = "Descrizione di Lista";

	public static final String description_RM = "Liste description";

	public static final String SIGNER_CERTIFICATE = "signerCertificate";

	public static final String CHAIN_CERTIFICATES = "chainCertificate";

	/**
	 * Number of fields per vote row in file "successfulVotes.csv"
	 */
	public static final int NUM_FIELDS_PER_SUCCESSFUL_VOTE_ROW = 3;

	/**
	 * constructor
	 */
	private ConverterConstants() {

	}
}
