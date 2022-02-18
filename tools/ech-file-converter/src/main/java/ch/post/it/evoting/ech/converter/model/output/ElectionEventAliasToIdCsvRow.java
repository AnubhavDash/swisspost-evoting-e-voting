/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.model.output;

import java.io.Serializable;

import ch.post.it.evoting.tools.commons.utils.CSVRow;

/**
 * The type Election event alias to id csv row.
 */
public class ElectionEventAliasToIdCsvRow implements Serializable, CSVRow {

	/**
	 *
	 */
	private static final long serialVersionUID = -8798830225779222801L;

	private String electionEventAlias;

	private String electionEventId;

	/**
	 * Instantiates a new Election event alias to id csv row.
	 *
	 * @param fields the fields
	 */
	public ElectionEventAliasToIdCsvRow(String[] fields) {
		setElectionEventAlias(fields[0]);
		setElectionEventId(fields[1]);
	}

	/**
	 * Instantiates a new Election event alias to id csv row.
	 *
	 * @param alias the alias
	 * @param id    the id
	 */
	public ElectionEventAliasToIdCsvRow(String alias, String id) {
		setElectionEventAlias(alias);
		setElectionEventId(id);
	}

	/**
	 * Gets election event alias.
	 *
	 * @return the election event alias
	 */
	public String getElectionEventAlias() {
		return electionEventAlias;
	}

	/**
	 * Sets election event alias.
	 *
	 * @param electionEventAlias the election event alias
	 */
	public void setElectionEventAlias(final String electionEventAlias) {
		this.electionEventAlias = electionEventAlias;
	}

	/**
	 * Gets election event id.
	 *
	 * @return the election event id
	 */
	public String getElectionEventId() {
		return electionEventId;
	}

	/**
	 * Sets election event id.
	 *
	 * @param electionEventId the election event id
	 */
	public void setElectionEventId(final String electionEventId) {
		this.electionEventId = electionEventId;
	}

	/**
	 * This method returns the values to be written
	 */
	public String[] getAttributesToBeWritten() {
		return new String[] { electionEventAlias, electionEventId };
	}
}
