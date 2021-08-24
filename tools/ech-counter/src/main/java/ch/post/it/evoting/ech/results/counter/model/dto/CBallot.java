/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.results.counter.model.dto;

import java.io.Serializable;
import java.math.BigInteger;

public class CBallot implements Serializable {

	private static final long serialVersionUID = 334634401L;

	/**
	 * Id
	 */
	private String id;

	/**
	 * totalInvalidBlanks
	 */
	private BigInteger totalInvalidBlanks;

	/**
	 * Constructor
	 */
	public CBallot() {
		//DO nothing
	}

	/**
	 * Get id for the cBallot
	 *
	 * @return
	 */
	public String getId() {
		return id;
	}

	/**
	 * Set id for the cBallot
	 *
	 * @param id
	 */
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * Get total invalid blanks for the cBallot
	 *
	 * @return
	 */
	public BigInteger getTotalInvalidBlanks() {
		return totalInvalidBlanks;
	}

	/**
	 * Set total invalid blanks for the cBallot
	 *
	 * @param totalInvalidBlanks
	 */
	public void setTotalInvalidBlanks(final BigInteger totalInvalidBlanks) {
		this.totalInvalidBlanks = totalInvalidBlanks;
	}

}
