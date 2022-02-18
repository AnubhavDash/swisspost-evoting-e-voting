/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.results.counter.model.dto;

import java.io.Serializable;

public class WriteInsDTO implements Serializable {

	private static final long serialVersionUID = 33245465701L;

	private String writeInsId;

	private String writeInsValue;

	private String listIdentification;

	/**
	 * @return the writeInsId
	 */
	public String getWriteInsId() {
		return writeInsId;
	}

	/**
	 * @param writeInsId the writeInsId to set
	 */
	public void setWriteInsId(String writeInsId) {
		this.writeInsId = writeInsId;
	}

	/**
	 * @return the writeInsValue
	 */
	public String getWriteInsValue() {
		return writeInsValue;
	}

	/**
	 * @param writeInsValue the writeInsValue to set
	 */
	public void setWriteInsValue(String writeInsValue) {
		this.writeInsValue = writeInsValue;
	}

	/**
	 * @return the listIdentification
	 */
	public String getListIdentification() {
		return listIdentification;
	}

	/**
	 * @param listIdentification the listIdentification to set
	 */
	public void setListIdentification(String listIdentification) {
		this.listIdentification = listIdentification;
	}

}
