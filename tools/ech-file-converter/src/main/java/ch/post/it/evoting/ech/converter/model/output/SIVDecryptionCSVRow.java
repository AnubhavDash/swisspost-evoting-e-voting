/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.model.output;

import java.io.Serializable;

import ch.post.it.evoting.tools.commons.utils.CSVRow;

/**
 * The type Siv decryption csv row.
 */
public class SIVDecryptionCSVRow implements Serializable, CSVRow {

	/**
	 *
	 */
	private static final long serialVersionUID = -5324672059263714769L;

	private String timeStamp;

	private String reason;

	private String content;

	private String factors;

	/**
	 * Instantiates a new Siv decryption csv row.
	 *
	 * @param fields the fields
	 */
	public SIVDecryptionCSVRow(String[] fields) {
		setTimeStamp(fields[0]);
		setReason(fields[1]);
		setContent(fields[2]);
		setFactors(fields[3]);
	}

	/**
	 * Instantiates a new Siv decryption csv row.
	 *
	 * @param timeStamp the time stamp
	 * @param reason    the reason
	 * @param content   the content
	 * @param factors   the factors
	 */
	public SIVDecryptionCSVRow(String timeStamp, String reason, String content, String factors) {
		setTimeStamp(timeStamp);
		setReason(reason);
		setContent(content);
		setFactors(factors);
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
	 * Gets reason.
	 *
	 * @return the reason
	 */
	public String getReason() {
		return reason;
	}

	/**
	 * Sets reason.
	 *
	 * @param reason the reason
	 */
	public void setReason(final String reason) {
		this.reason = reason;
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
	 * Gets factors.
	 *
	 * @return the factors
	 */
	public String getFactors() {
		return factors;
	}

	/**
	 * Sets factors.
	 *
	 * @param factors the factors
	 */
	public void setFactors(final String factors) {
		this.factors = factors;
	}

	/**
	 * This method returns the values to be written
	 */
	public String[] getAttributesToBeWritten() {
		return new String[] { timeStamp, reason, content, factors };
	}
}
