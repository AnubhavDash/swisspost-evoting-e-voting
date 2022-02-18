/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.log;

/**
 * The enum Log action.
 */
public enum LogAction {

	/**
	 * The App.
	 */
	APP("General information", "{}"),
	/**
	 * Result counting log action.
	 */
	RESULT_COUNTING("Processing", "{}"),
	/**
	 * The Result counting ok.
	 */
	RESULT_COUNTING_OK("Votes counted successfully", "{}"),
	/**
	 * The Result counting ko.
	 */
	RESULT_COUNTING_KO("Failure counting votes", "{}"),

	/**
	 * Build ech 0110 log action.
	 */
	BUILD_ECH0110("Processing", "{}"),
	/**
	 * The Build ech 0110 ok.
	 */
	BUILD_ECH0110_OK("Successful creation of eCH0110.xml file", "{}"),
	/**
	 * The Build ech 0110 ko.
	 */
	BUILD_ECH0110_KO("Failure creating eCH0110.xml file", "{}"),

	/**
	 * Spf log action.
	 */
	SPF("Processing", "{}"),
	/**
	 * The Spf ok.
	 */
	SPF_OK("Successful creation of evoting-print file", "{}"),
	/**
	 * The Spf ko.
	 */
	SPF_KO("Failure creating evoting-print file", "{}"),

	/**
	 * Election import log action.
	 */
	ELECTION_IMPORT("Processing", "{}"),
	/**
	 * The Election import ok.
	 */
	ELECTION_IMPORT_OK("Successful creation of AP_election_import.json", "{}"),
	/**
	 * The Election import ko.
	 */
	ELECTION_IMPORT_KO("Failure creating AP_election_import.json", "{}"),

	/**
	 * Siv log action.
	 */
	SIV("Processing", "{}"),
	/**
	 * The Siv ok.
	 */
	SIV_OK("Successful creation of SIV file", "{}"),
	/**
	 * The Siv ko.
	 */
	SIV_KO("Failure creating SIV file", "{}"),

	/**
	 * Election event alias to id log action.
	 */
	ELECTION_EVENT_ALIAS_TO_ID("Processing", "{}"),
	/**
	 * The Election event alias to id ok.
	 */
	ELECTION_EVENT_ALIAS_TO_ID_OK("Successful creation of election event alias to id file", "{}"),
	/**
	 * The Election event alias to id ko.
	 */
	ELECTION_EVENT_ALIAS_TO_ID_KO("Failure creating election event alias to id file", "{}"),

	/**
	 * Svv log action.
	 */
	SVV("Processing", "{}"),
	/**
	 * The Svv ok.
	 */
	SVV_OK("Successful creation of SVV file", "{}"),
	/**
	 * The Svv ko.
	 */
	SVV_KO("Failure creating SVV file", "{}"),

	/**
	 * Voting card alias log action.
	 */
	VOTING_CARD_ALIAS("Processing", "{}"),
	/**
	 * The Voting card alias ok.
	 */
	VOTING_CARD_ALIAS_OK("Successful creation of voting card alias file", "{}"),
	/**
	 * The Voting card alias ko.
	 */
	VOTING_CARD_ALIAS_KO("Failure creating voting card alias file", "{}"),

	/**
	 * Voting card alias to id log action.
	 */
	VOTING_CARD_ALIAS_TO_ID("Processing", "{}"),
	/**
	 * The Voting card alias to id ok.
	 */
	VOTING_CARD_ALIAS_TO_ID_OK("Successful creation of voting card alias to id file", "{}"),
	/**
	 * The Voting card alias to id ko.
	 */
	VOTING_CARD_ALIAS_TO_ID_KO("Failure creating voting card alias to id file", "{}"),

	/**
	 * Sdf log action.
	 */
	SDF("Processing", "{}"),
	/**
	 * The Sdf ok.
	 */
	SDF_OK("Successful creation of evoting-decrypt file", "{}"),
	/**
	 * The Sdf ko.
	 */
	SDF_KO("Failure creating evoting-decrypt file", "{}"),

	/**
	 * Siv from decryption log action.
	 */
	SIV_FROM_DECRYPTION("Processing", "{}"),
	/**
	 * The Siv from decryption ok.
	 */
	SIV_FROM_DECRYPTION_OK("Successful creation of siv from decryption file", "{}"),
	/**
	 * The Siv from decryption ko.
	 */
	SIV_FROM_DECRYPTION_KO("Failure creating siv from decryption file", "{}"),

	/**
	 * The Election export ok.
	 */
	ELECTION_EXPORT_OK("Successful creation of AP_election_export.json", "{}"),
	/**
	 * The Election export ko.
	 */
	ELECTION_EXPORT_KO("Failure creating AP_election_export.json", "{}"),

	/**
	 * Voting card alias ea code log action.
	 */
	VOTING_CARD_ALIAS_EA_CODE("Processing", "{}"),
	/**
	 * The Voting card alias ea code ok.
	 */
	VOTING_CARD_ALIAS_EA_CODE_OK("Successful creation of voting_card_alias_ea_code file", "{}"),
	/**
	 * The Voting card alias ea code ko.
	 */
	VOTING_CARD_ALIAS_EA_CODE_KO("Failure creating voting_card_alias_ea_code file", "{}"),

	/**
	 * The Dc config.
	 */
	DATA_CONFIG("Data config config action", "{}"),
	/**
	 * The Dc config ok.
	 */
	DATA_CONFIG_OK("Successful data config file", "{}"),
	/**
	 * The Dc config ko.
	 */
	DATA_CONFIG_KO("Data config file generation failed:", "{}"),

	/**
	 * The Xml.
	 */
	XML("Proccessing xml", "{}");

	private final String text;

	private final String message;

	/**
	 * Instantiates a new Log action.
	 *
	 * @param text    the text
	 * @param message the message
	 */
	LogAction(final String text, final String message) {
		this.text = text;
		this.message = message;
	}

	/**
	 * Gets message.
	 *
	 * @return the message
	 */
	public String getMessage() {
		return message;
	}

	/**
	 * Gets text.
	 *
	 * @return the text
	 */
	public String getText() {
		return text;
	}

}
