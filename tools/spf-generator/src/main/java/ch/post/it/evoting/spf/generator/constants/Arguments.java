/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.spf.generator.constants;

/**
 * The type Arguments.
 */
public class Arguments {

	/**
	 * The constant OUTPUT.
	 */
	public static final String OUTPUT = "-output";
	/**
	 * The constant LOGGER.
	 */
	public static final String LOGGER = "-log";
	/**
	 * The constant FOLDER.
	 */
	public static final String FOLDER = "-folder";
	/**
	 * The constant PATTERN.
	 */
	public static final String PATTERN = "-pattern";
	/**
	 * The constant VOTING_CARD_ALIAS_TO_ID_IN.
	 */
	public static final String VOTING_CARD_ALIAS_TO_ID_IN = "-vca2id_in";
	/**
	 * The constant PRIVATE_KEY.
	 */
	public static final String PRIVATE_KEY = "-privateKey";
	/**
	 * The constant DATA_CONFIG.
	 */
	public static final String DATA_CONFIG = "-dataConfig";
	/**
	 * The constant CSR_PATH.
	 */
	public static final String CSR_PATH = "-csrPath";
	/**
	 * The constant CA_CHAIN_PATH
	 */
	public static final String AB_CA_PATH = "-abCaPath";
	/**
	 * The constant ELECTION_EXPORT_IN
	 */
	public static final String ELECTION_EXPORT_IN = "-election_export_in";
	/**
	 * The constant ELECTION_EVENT_ID
	 */
	public static final String ELECTION_EVENT_ID = "-eeId";

	/**
	 * constructor
	 */
	private Arguments() {
		throw new IllegalAccessError("Utils method");

	}
}
