/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.csv;

import java.io.Serializable;

/**
 * The type Voter information csv row.
 */
public class VoterInformationCSVRow implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 1078045551965473521L;

	private String votingCardId;

	private String ballotId;

	private String credentialId;

	private String voterInformationColumn4;

	private String electionEventID;

	private String votingCardSetID;

	private String verificationCardID;

	private String verificationCardSetID;

	/**
	 * Instantiates a new Voter information csv row.
	 */
	public VoterInformationCSVRow() {
		//Do nothing
	}

	/**
	 * Instantiates a new Voter information csv row.
	 *
	 * @param fields the fields
	 */
	public VoterInformationCSVRow(final String[] fields) {
		setVotingCardId(fields[0].trim());
		setBallotId(fields[1].trim());
		setCredentialId(fields[2].trim());
		setVoterInformationColumn4(fields[3].trim());
		setElectionEventId(fields[4].trim());
		setVotingCardSetID(fields[5].trim());
		setVerificationCardId(fields[6].trim());
		setVerificationCardSetID(fields[7].trim());
	}

	/**
	 * Gets verification card id.
	 *
	 * @return the verification card id
	 */
	public String getVerificationCardId() {
		return verificationCardID;
	}

	/**
	 * Sets verification card id.
	 *
	 * @param verificationCardId the verification card id
	 */
	public void setVerificationCardId(final String verificationCardId) {
		verificationCardID = verificationCardId;
	}

	/**
	 * Gets election event id.
	 *
	 * @return the election event id
	 */
	public String getElectionEventId() {
		return electionEventID;
	}

	/**
	 * Sets election event id.
	 *
	 * @param electionEventId the election event id
	 */
	public void setElectionEventId(final String electionEventId) {
		electionEventID = electionEventId;
	}

	/**
	 * Gets credential id.
	 *
	 * @return the credential id
	 */
	public String getCredentialId() {
		return credentialId;
	}

	/**
	 * Sets credential id.
	 *
	 * @param credentialId the credential id
	 */
	public void setCredentialId(final String credentialId) {
		this.credentialId = credentialId;
	}

	/**
	 * Gets ballot id.
	 *
	 * @return the ballot id
	 */
	public String getBallotId() {
		return ballotId;
	}

	/**
	 * Sets ballot id.
	 *
	 * @param ballotId the ballot id
	 */
	public void setBallotId(final String ballotId) {
		this.ballotId = ballotId;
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
	 * Gets voter information column 4.
	 *
	 * @return the voter information column 4
	 */
	public String getVoterInformationColumn4() {
		return voterInformationColumn4;
	}

	/**
	 * Sets voter information column 4.
	 *
	 * @param voterInformationColumn4 the voter information column 4
	 */
	public void setVoterInformationColumn4(final String voterInformationColumn4) {
		this.voterInformationColumn4 = voterInformationColumn4;
	}

	/**
	 * Gets voting card set id.
	 *
	 * @return the voting card set id
	 */
	public String getVotingCardSetID() {
		return votingCardSetID;
	}

	/**
	 * Sets voting card set id.
	 *
	 * @param votingCardSetID the voting card set id
	 */
	public void setVotingCardSetID(final String votingCardSetID) {
		this.votingCardSetID = votingCardSetID;
	}

	/**
	 * Gets verification card set id.
	 *
	 * @return the verification card set id
	 */
	public String getVerificationCardSetID() {
		return verificationCardSetID;
	}

	/**
	 * Sets verification card set id.
	 *
	 * @param verificationCardSetID the verification card set id
	 */
	public void setVerificationCardSetID(final String verificationCardSetID) {
		this.verificationCardSetID = verificationCardSetID;
	}
}
