/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.csv;

import java.io.Serializable;

import ch.post.it.evoting.tools.commons.utils.CSVRow;

/**
 * The type Voting card alias to id csv row.
 */
public class VotingCardAliasToIdCSVRow implements CSVRow, Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -1429588282267230757L;

	private String electionEventId;

	private String votingCardAlias;

	private String votingCardId;

	private String votingCardSetAlias;

	private String verificationCardId;

	/**
	 * Instantiates a new Voting card alias to id csv row.
	 *
	 * @param fields the fields
	 */
	public VotingCardAliasToIdCSVRow(String[] fields) {
		setElectionEventId(fields[0].trim());
		setVotingCardAlias(fields[1].trim());
		setVotingCardId(fields[2].trim());
		setVotingCardSetAlias(fields[3].trim());
		setVerificationCardId(fields[4].trim());
	}

	/**
	 * Instantiates a new Voting card alias to id csv row.
	 */
	public VotingCardAliasToIdCSVRow() {
		// Do nothing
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
	 * Gets voting card alias.
	 *
	 * @return the voting card alias
	 */
	public String getVotingCardAlias() {
		return votingCardAlias;
	}

	/**
	 * Sets voting card alias.
	 *
	 * @param votingCardAlias the voting card alias
	 */
	public void setVotingCardAlias(final String votingCardAlias) {
		this.votingCardAlias = votingCardAlias;
	}

	/**
	 * Gets voting card id.
	 *
	 * @return the voting card id
	 */
	public String getVotingCardId() {
		return votingCardId;
	}

	/**
	 * Sets voting card id.
	 *
	 * @param votingCardId the voting card id
	 */
	public void setVotingCardId(final String votingCardId) {
		this.votingCardId = votingCardId;
	}

	/**
	 * Gets voting card set alias.
	 *
	 * @return the voting card set alias
	 */
	public String getVotingCardSetAlias() {
		return votingCardSetAlias;
	}

	/**
	 * Sets voting card set alias.
	 *
	 * @param votingCardSetAlias the voting card set alias
	 */
	public void setVotingCardSetAlias(final String votingCardSetAlias) {
		this.votingCardSetAlias = votingCardSetAlias;
	}

	/**
	 * Gets verification card id.
	 *
	 * @return the verification card id
	 */
	public String getVerificationCardId() {
		return verificationCardId;
	}

	/**
	 * Sets verification card id.
	 *
	 * @param verificationCardId the verification card id
	 */
	public void setVerificationCardId(final String verificationCardId) {
		this.verificationCardId = verificationCardId;
	}

	/**
	 * This method returns the values to be written
	 */
	public String[] getAttributesToBeWritten() {
		return new String[] { electionEventId, votingCardAlias, votingCardId, votingCardSetAlias, verificationCardId };
	}
}
