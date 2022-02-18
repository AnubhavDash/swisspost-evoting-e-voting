/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.csv;

import java.io.Serializable;

import ch.post.it.evoting.tools.commons.utils.CSVRow;

/**
 * The type Sivcsv row.
 */
public class SIVCSVRow implements CSVRow, Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -4016295796637855772L;

	private String votingCredentialId;

	private String timeStamp;

	private String errorCode;

	private String content;

	/**
	 * Instantiates a new Sivcsv row.
	 *
	 * @param fields the fields
	 */
	public SIVCSVRow(final String[] fields) {
		votingCredentialId = fields[0].trim();
		timeStamp = fields[1].trim();
		errorCode = fields[2].trim();
		content = fields[3].trim();
	}

	/**
	 * Gets voting credential id.
	 *
	 * @return the voting credential id
	 */
	public String getVotingCredentialId() {
		return votingCredentialId;
	}

	/**
	 * Sets voting credential id.
	 *
	 * @param votingCredentialId the voting credential id
	 */
	public void setVotingCredentialId(final String votingCredentialId) {
		this.votingCredentialId = votingCredentialId;
	}

	/**
	 * Gets time stamp.
	 *
	 * @return the time stamp
	 */
	public String getTimeStamp() {
		return timeStamp;
	}

	/**
	 * Sets time stamp.
	 *
	 * @param timeStamp the time stamp
	 */
	public void setTimeStamp(final String timeStamp) {
		this.timeStamp = timeStamp;
	}

	/**
	 * Gets error code.
	 *
	 * @return the error code
	 */
	public String getErrorCode() {
		return errorCode;
	}

	/**
	 * Sets error code.
	 *
	 * @param errorCode the error code
	 */
	public void setErrorCode(final String errorCode) {
		this.errorCode = errorCode;
	}

	/**
	 * Gets content.
	 *
	 * @return the content
	 */
	public String getContent() {
		return content;
	}

	/**
	 * Sets content.
	 *
	 * @param content the content
	 */
	public void setContent(final String content) {
		this.content = content;
	}

	/**
	 * This method returns the values to be written
	 */
	public String[] getAttributesToBeWritten() {
		return new String[] { votingCredentialId, timeStamp, errorCode, content };
	}
}
