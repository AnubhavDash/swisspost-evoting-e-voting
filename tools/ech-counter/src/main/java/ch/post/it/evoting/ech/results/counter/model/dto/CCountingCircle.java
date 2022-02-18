/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.results.counter.model.dto;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.List;

public class CCountingCircle implements Serializable {

	private static final long serialVersionUID = 42314222883L;

	private String idCountingCircle;

	private List<CVote> votes;

	private List<CElection> elections;

	private BigInteger numberOfVotingCards;

	/**
	 * @return the idCountingCircle
	 */
	public String getIdCountingCircle() {
		return idCountingCircle;
	}

	/**
	 * @param idCountingCircle the idCountingCircle to set
	 */
	public void setIdCountingCircle(String idCountingCircle) {
		this.idCountingCircle = idCountingCircle;
	}

	/**
	 * @return the votes
	 */
	public List<CVote> getVotes() {
		return votes;
	}

	/**
	 * @param votes the votes to set
	 */
	public void setVotes(List<CVote> votes) {
		this.votes = votes;
	}

	/**
	 * @return the numberOfVotingCards
	 */
	public BigInteger getNumberOfVotingCards() {
		return numberOfVotingCards;
	}

	/**
	 * @param numberOfVotingCards the numberOfVotingCards to set
	 */
	public void setNumberOfVotingCards(BigInteger numberOfVotingCards) {
		this.numberOfVotingCards = numberOfVotingCards;
	}

	/**
	 * @return the elections
	 */
	public List<CElection> getElections() {
		return elections;
	}

	/**
	 * @param elections the elections to set
	 */
	public void setElections(List<CElection> elections) {
		this.elections = elections;
	}

}
