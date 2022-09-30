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
