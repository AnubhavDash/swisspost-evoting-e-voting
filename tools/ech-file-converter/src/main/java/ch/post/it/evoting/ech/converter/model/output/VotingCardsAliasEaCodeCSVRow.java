/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.model.output;

import java.io.Serializable;

import ch.post.it.evoting.tools.commons.utils.CSVRow;

/**
 * The type Voting cards alias ea code csv row.
 */
public class VotingCardsAliasEaCodeCSVRow implements CSVRow, Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 8113338778406680767L;

	private String votingCardAlias;

	private String eaCode;

	/**
	 * Instantiates a new Voting cards alias ea code csv row.
	 *
	 * @param row the row
	 */
	public VotingCardsAliasEaCodeCSVRow(String[] row) {
		setVotingCardAlias(row[0].trim());
		setEaCode(row[1].trim());
	}

	/**
	 * Instantiates a new Voting cards alias ea code csv row.
	 *
	 * @param alias  the alias
	 * @param eaCode the ea code
	 */
	public VotingCardsAliasEaCodeCSVRow(String alias, String eaCode) {
		setVotingCardAlias(alias);
		setEaCode(eaCode);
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
	 * Gets ea code.
	 *
	 * @return the ea code
	 */
	public String getEaCode() {
		return eaCode;
	}

	/**
	 * Sets ea code.
	 *
	 * @param eaCode the ea code
	 */
	public void setEaCode(String eaCode) {
		this.eaCode = eaCode;
	}

	/**
	 * This method returns the values to be written
	 */
	public String[] getAttributesToBeWritten() {
		return new String[] { votingCardAlias, eaCode };
	}
}
