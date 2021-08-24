/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.constants;

import java.math.BigInteger;

/**
 * The type Constants.
 */
public class Constants {

	/**
	 * The constant VOTATION.
	 */
	public static final String VOTATION = "options";

	/**
	 * The constant LIST_AND_CANDIDATES.
	 */
	public static final String LIST_AND_CANDIDATES = "listsAndCandidates";

	/**
	 * The constant ONLY_CANDIDATES.
	 */
	public static final String ONLY_CANDIDATES = "onlyCandidates";

	/**
	 * The constant BALLOT_BOXES_DIRECTORY.
	 */
	public static final String BALLOT_BOXES_DIRECTORY = "ballotBoxes";

	/**
	 * The constant VOTE_NOT_CONFIRMED.
	 */
	public static final String VOTE_NOT_CONFIRMED = "NOT_CONFIRMED";

	/**
	 * The constant JSON_FILE_EXTENSION
	 */
	public static final String JSON_FILE_EXTENSION = ".json";

	/**
	 * The constant CSV_FILE_EXTENSION
	 */
	public static final String CSV_FILE_EXTENSION = ".csv";

	/**
	 * The constant XML_FILE_EXTENSION.
	 */
	public static final String XML_FILE_EXTENSION = ".xml";

	/**
	 * The constant METADATA_EXTENSION.
	 */
	public static final String METADATA_EXTENSION = ".metadata";

	/**
	 * P7_EXTENSION
	 */
	public static final String P7_EXTENSION = ".p7";

	/**
	 * SIGN_EXTENSION
	 */
	public static final String SIGN_EXTENSION = ".sign";

	/**
	 * The constant ECH_0110_XSD.
	 */
	public static final String ECH_0110_XSD = "eCH-0110-3-0.xsd";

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
	 * The constant E_VOTING_CONFIG_XSD.
	 */
	public static final String E_VOTING_CONFIG_XSD = "evoting-config-4-2.xsd";

	/**
	 * The constant E_VOTING_PRINT_XSD.
	 */
	public static final String E_VOTING_PRINT_XSD = "evoting-print-1-1.xsd";

	/**
	 * The constant E_VOTING_DECRYPT_XSD.
	 */
	public static final String E_VOTING_DECRYPT_XSD = "evoting-decrypt-1-2.xsd";

	/**
	 * The constant QUESTION_LIST
	 */
	public static final String QUESTION_LIST = "lists";

	/**
	 * The constant QUESTION_CANDIDATE
	 */
	public static final String QUESTION_CANDIDATE = "candidates";

	/**
	 * The constant PEM_EXTENSION.
	 */
	public static final String PEM_EXTENSION = ".pem";

	/**
	 * The constant INITIAL_ACCUMULATION_KEY
	 */
	public static final String INITIAL_ACCUMULATION_KEY = "initialAccumulation";

	public static final BigInteger TYPE_PROPORTIONAL = BigInteger.ONE;

	public static final BigInteger TYPE_MAJORAL = new BigInteger("2");

	/**
	 * The constant DEFAULT_BLANK_TEXT
	 */
	public static final String DEFAULT_BLANK_TEXT = "Blank text";

	/**
	 * The constant PREFIX_ONLY_CAND_LIST
	 */
	public static final String PREFIX_ONLY_CAND_LIST = "list_for_";

	/**
	 * constructor
	 */
	private Constants() {

	}

}
