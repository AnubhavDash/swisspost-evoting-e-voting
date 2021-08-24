/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.model.output;

import java.io.Serializable;

import ch.post.it.evoting.tools.commons.utils.CSVRow;

/**
 * The type Svv output csv row.
 */
public class SVVOutputCSVRow implements CSVRow, Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 845104100568144816L;

	private String voterId;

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
	 * This method returns the values to be written
	 */
	public String[] getAttributesToBeWritten() {
		return new String[] { voterId };
	}
}
