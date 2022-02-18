/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.csv;

import java.io.Serializable;

import ch.post.it.evoting.tools.commons.utils.CSVRow;

/**
 * The type Svvcsv row.
 */
public class SVVCSVRow implements CSVRow, Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 5799390746016803733L;

	private String votingCredentialID;

	private String timestamp;

	private String errorCode;

	private String content;

	/**
	 * Instantiates a new Svvcsv row.
	 *
	 * @param fields the fields
	 */
	public SVVCSVRow(String[] fields) {
		votingCredentialID = fields[0].trim();
		timestamp = fields[1].trim();
		content = fields[2].trim();
	}

	/**
	 * Gets voting credential id.
	 *
	 * @return the voting credential id
	 */
	public String getVotingCredentialID() {
		return votingCredentialID;
	}

	/**
	 * Sets voting credential id.
	 *
	 * @param votingCredentialID the voting credential id
	 */
	public void setVotingCredentialID(String votingCredentialID) {
		this.votingCredentialID = votingCredentialID;
	}

	/**
	 * Gets timestamp.
	 *
	 * @return the timestamp
	 */
	public String getTimestamp() {
		return timestamp;
	}

	/**
	 * Sets timestamp.
	 *
	 * @param timestamp the timestamp
	 */
	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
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
	public void setErrorCode(String errorCode) {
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
	public void setContent(String content) {
		this.content = content;
	}

	/**
	 * This method returns the values to be written
	 */
	public String[] getAttributesToBeWritten() {
		return new String[] { votingCredentialID, timestamp, errorCode, content };
	}

}
