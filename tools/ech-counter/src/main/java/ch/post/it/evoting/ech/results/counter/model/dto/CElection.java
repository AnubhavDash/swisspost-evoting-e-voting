/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.results.counter.model.dto;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CElection implements Serializable {

	private static final long serialVersionUID = 3322225701L;

	private String idElection;

	// Info for lists
	private Map<String, BigInteger> changedBallotsLists = new HashMap<String, BigInteger>();

	private Map<String, BigInteger> candidateVotesLists = new HashMap<String, BigInteger>();

	private Map<String, BigInteger> additionalVotesLists = new HashMap<String, BigInteger>();

	// Info for candidates
	private Map<String, BigInteger> unchangedCandidates = new HashMap<String, BigInteger>();

	private Map<String, BigInteger> changedCandidates = new HashMap<String, BigInteger>();

	private Map<String, BigInteger> candidatesTotal = new HashMap<String, BigInteger>();

	private List<WriteInsDTO> writeInsCandidates = new ArrayList<>();

	// Info for election
	private BigInteger blankVotes;

	private BigInteger accountedVotes;

	private BigInteger changedBallotsWithPartyAffiliation;

	private BigInteger changedBallotsWithoutPartyAffiliation;

	private BigInteger emptyVotesOfChangedBallotsWithoutPartyAffiliation;

	/**
	 * @return the idElection
	 */
	public String getIdElection() {
		return idElection;
	}

	/**
	 * @param idElection the idElection to set
	 */
	public void setIdElection(String idElection) {
		this.idElection = idElection;
	}

	/**
	 * @return the changedBallotsLists
	 */
	public Map<String, BigInteger> getChangedBallotsLists() {
		return changedBallotsLists;
	}

	/**
	 * @param changedBallotsLists the changedBallotsLists to set
	 */
	public void setChangedBallotsLists(Map<String, BigInteger> changedBallotsLists) {
		this.changedBallotsLists = changedBallotsLists;
	}

	/**
	 * @return the candidateVotesLists
	 */
	public Map<String, BigInteger> getCandidateVotesLists() {
		return candidateVotesLists;
	}

	/**
	 * @param candidateVotesLists the candidateVotesLists to set
	 */
	public void setCandidateVotesLists(Map<String, BigInteger> candidateVotesLists) {
		this.candidateVotesLists = candidateVotesLists;
	}

	/**
	 * @return the additionalVotesLists
	 */
	public Map<String, BigInteger> getAdditionalVotesLists() {
		return additionalVotesLists;
	}

	/**
	 * @param additionalVotesLists the additionalVotesLists to set
	 */
	public void setAdditionalVotesLists(Map<String, BigInteger> additionalVotesLists) {
		this.additionalVotesLists = additionalVotesLists;
	}

	/**
	 * @return the unchangedCandidates
	 */
	public Map<String, BigInteger> getUnchangedCandidates() {
		return unchangedCandidates;
	}

	/**
	 * @param unchangedCandidates the unchangedCandidates to set
	 */
	public void setUnchangedCandidates(Map<String, BigInteger> unchangedCandidates) {
		this.unchangedCandidates = unchangedCandidates;
	}

	/**
	 * @return the changedCandidates
	 */
	public Map<String, BigInteger> getChangedCandidates() {
		return changedCandidates;
	}

	/**
	 * @param changedCandidates the changedCandidates to set
	 */
	public void setChangedCandidates(Map<String, BigInteger> changedCandidates) {
		this.changedCandidates = changedCandidates;
	}

	/**
	 * @return the candidatesTotal
	 */
	public Map<String, BigInteger> getCandidatesTotal() {
		return candidatesTotal;
	}

	/**
	 * @param candidatesTotal the candidatesTotal to set
	 */
	public void setCandidatesTotal(Map<String, BigInteger> candidatesTotal) {
		this.candidatesTotal = candidatesTotal;
	}

	/**
	 * @return the blankVotes
	 */
	public BigInteger getBlankVotes() {
		return blankVotes;
	}

	/**
	 * @param blankVotes the blankVotes to set
	 */
	public void setBlankVotes(BigInteger blankVotes) {
		this.blankVotes = blankVotes;
	}

	/**
	 * @return the accountedVotes
	 */
	public BigInteger getAccountedVotes() {
		return accountedVotes;
	}

	/**
	 * @param accountedVotes the accountedVotes to set
	 */
	public void setAccountedVotes(BigInteger accountedVotes) {
		this.accountedVotes = accountedVotes;
	}

	/**
	 * @return the changedBallotsWithPartyAffiliation
	 */
	public BigInteger getChangedBallotsWithPartyAffiliation() {
		return changedBallotsWithPartyAffiliation;
	}

	/**
	 * @param changedBallotsWithPartyAffiliation the changedBallotsWithPartyAffiliation to set
	 */
	public void setChangedBallotsWithPartyAffiliation(BigInteger changedBallotsWithPartyAffiliation) {
		this.changedBallotsWithPartyAffiliation = changedBallotsWithPartyAffiliation;
	}

	/**
	 * @return the changedBallotsWithoutPartyAffiliation
	 */
	public BigInteger getChangedBallotsWithoutPartyAffiliation() {
		return changedBallotsWithoutPartyAffiliation;
	}

	/**
	 * @param changedBallotsWithoutPartyAffiliation the changedBallotsWithoutPartyAffiliation to set
	 */
	public void setChangedBallotsWithoutPartyAffiliation(BigInteger changedBallotsWithoutPartyAffiliation) {
		this.changedBallotsWithoutPartyAffiliation = changedBallotsWithoutPartyAffiliation;
	}

	/**
	 * @return the emptyVotesOfChangedBallotsWithoutPartyAffiliation
	 */
	public BigInteger getEmptyVotesOfChangedBallotsWithoutPartyAffiliation() {
		return emptyVotesOfChangedBallotsWithoutPartyAffiliation;
	}

	/**
	 * @param emptyVotesOfChangedBallotsWithoutPartyAffiliation the emptyVotesOfChangedBallotsWithoutPartyAffiliation to set
	 */
	public void setEmptyVotesOfChangedBallotsWithoutPartyAffiliation(BigInteger emptyVotesOfChangedBallotsWithoutPartyAffiliation) {
		this.emptyVotesOfChangedBallotsWithoutPartyAffiliation = emptyVotesOfChangedBallotsWithoutPartyAffiliation;
	}

	/**
	 * @return the writeInsCandidates
	 */
	public List<WriteInsDTO> getWriteInsCandidates() {
		return writeInsCandidates;
	}

	/**
	 * @param writeInsCandidates the writeInsCandidates to set
	 */
	public void setWriteInsCandidates(List<WriteInsDTO> writeInsCandidates) {
		this.writeInsCandidates = writeInsCandidates;
	}

	/**
	 * It returns if an election is empty checking that all fields are empty or null except the id.
	 *
	 * @return
	 */
	public boolean isAnEmptyElection() {

		boolean emptyElection = false;

		if (changedBallotsLists.isEmpty() && candidateVotesLists.isEmpty() && additionalVotesLists.isEmpty() && unchangedCandidates.isEmpty()
				&& changedCandidates.isEmpty() && candidatesTotal.isEmpty() && writeInsCandidates.isEmpty() && blankVotes == null
				&& accountedVotes == null && changedBallotsWithPartyAffiliation == null && changedBallotsWithoutPartyAffiliation == null
				&& emptyVotesOfChangedBallotsWithoutPartyAffiliation == null) {
			emptyElection = true;
		}

		return emptyElection;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		CElection cElection = (CElection) o;
		return Objects.equals(idElection, cElection.idElection);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idElection);
	}

}
