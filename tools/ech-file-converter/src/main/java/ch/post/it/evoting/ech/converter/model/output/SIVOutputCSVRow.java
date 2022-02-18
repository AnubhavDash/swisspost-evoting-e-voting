/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.model.output;

import java.io.Serializable;

import ch.post.it.evoting.tools.commons.utils.CSVRow;

/**
 * The type Siv output csv row.
 */
public class SIVOutputCSVRow implements CSVRow, Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -7385103830256395061L;

	private String voterId;

	private String timeStamp;

	private String errorCode;

	private String content;

	/**
	 * Gets voter id.
	 *
	 * @return the voter id
	 */
	public String getVoterId() {
		return voterId;
	}

	/**
	 * Sets voter id.
	 *
	 * @param voterId the voter id
	 */
	public void setVoterId(String voterId) {
		this.voterId = voterId;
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
	public void setTimeStamp(String timeStamp) {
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
		return new String[] { voterId, timeStamp, errorCode, content };
	}
}
