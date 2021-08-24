/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.log;

/**
 * The enum Log severity.
 */
public enum LogSeverity {

	/**
	 * Error log severity.
	 */
	ERROR("ERROR"),
	/**
	 * Info log severity.
	 */
	INFO("INFO"),
	/**
	 * Warning log severity.
	 */
	WARNING("WARN"),
	/**
	 * Debug log severity.
	 */
	DEBUG("DEBUG");

	private final String text;

	/**
	 * Instantiates a new Log severity.
	 *
	 * @param text the text
	 */
	LogSeverity(final String text) {
		this.text = text;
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
