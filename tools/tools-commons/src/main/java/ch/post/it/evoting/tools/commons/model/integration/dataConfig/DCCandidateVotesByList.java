/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig;

import java.io.Serializable;
import java.math.BigInteger;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * The DCCandidateVotesByList class
 */
public class DCCandidateVotesByList implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -7221398197790682360L;

	private String listIdentification;

	private BigInteger countOfVotesFromUnchangedBallots = BigInteger.ZERO;

	private BigInteger countOfVotesFromChangedBallots = BigInteger.ZERO;

	/**
	 * Instantiates a new Rcc candidate votes by list.
	 */
	public DCCandidateVotesByList() {
		//Do nothing

	}

	/**
	 * Instantiates a new Rcc candidate votes by list.
	 *
	 * @param listIdentification               the list identification
	 * @param countOfvotesFromUnchangedBallots the count ofvotes from unchanged ballots
	 * @param countOfvotesFromChangedBallots   the count ofvotes from changed ballots
	 */
	public DCCandidateVotesByList(String listIdentification, BigInteger countOfvotesFromUnchangedBallots, BigInteger countOfvotesFromChangedBallots) {
		this.listIdentification = listIdentification;
		this.countOfVotesFromUnchangedBallots = countOfvotesFromUnchangedBallots;
		this.countOfVotesFromChangedBallots = countOfvotesFromChangedBallots;
	}

	/**
	 * Gets list identification.
	 *
	 * @return The      listIdentification
	 */
	public String getListIdentification() {
		return listIdentification;
	}

	/**
	 * Sets list identification.
	 *
	 * @param listIdentification The listIdentification
	 */
	public void setListIdentification(String listIdentification) {
		this.listIdentification = listIdentification;
	}

	/**
	 * With list identification rcc candidate votes by list.
	 *
	 * @param listIdentification the list identification
	 * @return the rcc candidate votes by list
	 */
	public DCCandidateVotesByList withListIdentification(String listIdentification) {
		this.listIdentification = listIdentification;
		return this;
	}

	/**
	 * Gets count of votes from unchanged ballots.
	 *
	 * @return The      countOfVotesFromUnchangedBallots
	 */
	public BigInteger getCountOfVotesFromUnchangedBallots() {
		return countOfVotesFromUnchangedBallots;
	}

	/**
	 * Sets count of votes from unchanged ballots.
	 *
	 * @param countOfVotesFromUnchangedBallots the count of votes from unchanged ballots
	 */
	public void setCountOfVotesFromUnchangedBallots(BigInteger countOfVotesFromUnchangedBallots) {
		this.countOfVotesFromUnchangedBallots = countOfVotesFromUnchangedBallots;
	}

	/**
	 * Increment count of votes from unchanged ballots.
	 *
	 * @param increment the increment
	 */
	public void incrementCountOfVotesFromUnchangedBallots(BigInteger increment) {
		this.countOfVotesFromUnchangedBallots = countOfVotesFromUnchangedBallots.add(increment);
	}

	/**
	 * With count ofvotes from unchanged ballots rcc candidate votes by list.
	 *
	 * @param countOfvotesFromUnchangedBallots the count ofvotes from unchanged ballots
	 * @return the rcc candidate votes by list
	 */
	public DCCandidateVotesByList withCountOfvotesFromUnchangedBallots(BigInteger countOfvotesFromUnchangedBallots) {
		this.countOfVotesFromUnchangedBallots = countOfvotesFromUnchangedBallots;
		return this;
	}

	/**
	 * Gets count of votes from changed ballots.
	 *
	 * @return The      countOfVotesFromChangedBallots
	 */
	public BigInteger getCountOfVotesFromChangedBallots() {
		return countOfVotesFromChangedBallots;
	}

	/**
	 * Sets count of votes from changed ballots.
	 *
	 * @param countOfVotesFromChangedBallots The countOfVotesFromChangedBallots
	 */
	public void setCountOfVotesFromChangedBallots(BigInteger countOfVotesFromChangedBallots) {
		this.countOfVotesFromChangedBallots = countOfVotesFromChangedBallots;
	}

	/**
	 * Increment count of votes from changed ballots.
	 *
	 * @param increment the increment
	 */
	public void incrementCountOfVotesFromChangedBallots(BigInteger increment) {
		this.countOfVotesFromChangedBallots = countOfVotesFromChangedBallots.add(increment);
	}

	/**
	 * With count ofvotes from changed ballots rcc candidate votes by list.
	 *
	 * @param countOfvotesFromChangedBallots the count ofvotes from changed ballots
	 * @return the rcc candidate votes by list
	 */
	public DCCandidateVotesByList withCountOfvotesFromChangedBallots(BigInteger countOfvotesFromChangedBallots) {
		this.countOfVotesFromChangedBallots = countOfvotesFromChangedBallots;
		return this;
	}

	/**
	 * Increment count of votes.
	 *
	 * @param increment       the increment
	 * @param fromChangedList the from changed list
	 */
	public void incrementCountOfVotes(BigInteger increment, boolean fromChangedList) {
		if (fromChangedList) {
			this.countOfVotesFromChangedBallots = this.countOfVotesFromChangedBallots.add(increment);
			return;
		}
		this.countOfVotesFromUnchangedBallots = this.countOfVotesFromUnchangedBallots.add(increment);
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder().append(listIdentification).append(countOfVotesFromUnchangedBallots).append(countOfVotesFromChangedBallots)
				.toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if (!(other instanceof DCCandidateVotesByList)) {
			return false;
		}
		DCCandidateVotesByList rhs = (DCCandidateVotesByList) other;
		return new EqualsBuilder().append(listIdentification, rhs.listIdentification)
				.append(countOfVotesFromUnchangedBallots, rhs.countOfVotesFromUnchangedBallots)
				.append(countOfVotesFromChangedBallots, rhs.countOfVotesFromChangedBallots).isEquals();

	}

	public DCCandidateVotesByList copy() {
		return new DCCandidateVotesByList().withListIdentification(this.listIdentification)
				.withCountOfvotesFromUnchangedBallots(this.countOfVotesFromUnchangedBallots)
				.withCountOfvotesFromChangedBallots(this.countOfVotesFromChangedBallots);

	}
}
