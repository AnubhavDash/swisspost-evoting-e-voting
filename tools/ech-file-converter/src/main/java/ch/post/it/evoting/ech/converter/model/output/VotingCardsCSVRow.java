/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.model.output;

import java.io.Serializable;

import ch.post.it.evoting.tools.commons.utils.CSVRow;

/**
 * The type Voting cards csv row.
 */
public class VotingCardsCSVRow implements Serializable, CSVRow {

	/**
	 *
	 */
	private static final long serialVersionUID = -8358310231992611617L;

	private String electionEventAlias;

	private String votingCardSetAlias;

	private String votingCardAlias;

	private String extendedAuthenticationCode;

	/**
	 * Instantiates a new Voting cards csv row.
	 *
	 * @param row the row
	 */
	public VotingCardsCSVRow(String[] row) {
		setElectionEventAlias(row[0].trim());
		setVotingCardSetAlias(row[1].trim());
		setVotingCardAlias(row[2].trim());
		setExtendedAuthenticationCode(row[3].trim());
	}

	/**
	 * Instantiates a new Voting cards csv row.
	 *
	 * @param eeAlias  the ee alias
	 * @param vcsAlias the vcs alias
	 * @param vcAlias  the vc alias
	 * @param eaCode   the ea code
	 */
	public VotingCardsCSVRow(String eeAlias, String vcsAlias, String vcAlias, String eaCode) {
		setElectionEventAlias(eeAlias);
		setVotingCardSetAlias(vcsAlias);
		setVotingCardAlias(vcAlias);
		setExtendedAuthenticationCode(eaCode);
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
	 * Gets extended authentication code.
	 *
	 * @return the extended authentication code
	 */
	public String getExtendedAuthenticationCode() {
		return extendedAuthenticationCode;
	}

	/**
	 * Sets extended authentication code.
	 *
	 * @param extendedAuthenticationCode the extended authentication code
	 */
	public void setExtendedAuthenticationCode(String extendedAuthenticationCode) {
		this.extendedAuthenticationCode = extendedAuthenticationCode;
	}

	/**
	 * This method returns the values to be written
	 */
	public String[] getAttributesToBeWritten() {
		return new String[] { electionEventAlias, votingCardSetAlias, votingCardAlias, extendedAuthenticationCode };
	}
}
