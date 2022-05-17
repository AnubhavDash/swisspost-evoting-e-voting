/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.annotation.processing.Generated;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * The type dataConfig list.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "listIdentification", "isBlank", "totalPositionsOnList", "primeNumber", "candidatePositions" })
public class DCList implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 2881553395296707463L;

	@JsonProperty("listIdentification")
	private String listIdentification;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("primeNumber")
	private BigInteger primeNumber;

	@JsonProperty("isBlank")
	private boolean isBlank = false;

	@JsonProperty("totalPositionsOnList")
	private BigInteger totalPositionsOnList;

	@JsonProperty("candidatePositions")
	private List<DCCandidatePosition> candidatePositions = new ArrayList<>();

	private BigInteger changedBallots = BigInteger.ZERO;

	private BigInteger candidateVotes = BigInteger.ZERO;

	private BigInteger additionalVotes = BigInteger.ZERO;

	private BigInteger partyVotes = BigInteger.ZERO;

	/**
	 * No args constructor for use in serialization
	 */
	public DCList() {
		//DO nothing
	}

	/**
	 * Instantiates a new dataConfig list.
	 *
	 * @param listIdentification    the list identification
	 * @param listOrderOfPrecedence the list order of precedence
	 * @param totalPositionsOnList  the total positions on list
	 * @param emptyListPositions    the empty list positions
	 * @param primeNumber           the prime number
	 * @param isBlank               the is blank
	 * @param refListInfo           the ref list info
	 * @param candidatePositions    the candidate positions
	 */
	public DCList(String listIdentification, String alias, BigInteger totalPositionsOnList, BigInteger primeNumber, Boolean isBlank,
			List<DCCandidatePosition> candidatePositions) {
		this.listIdentification = listIdentification;
		this.alias = alias;
		this.totalPositionsOnList = totalPositionsOnList;
		this.primeNumber = primeNumber;
		this.isBlank = isBlank;
		this.candidatePositions = candidatePositions;
	}

	/**
	 * Gets list identification.
	 *
	 * @return The      listIdentification
	 */
	@JsonProperty("listIdentification")
	public String getListIdentification() {
		return listIdentification;
	}

	/**
	 * Sets list identification.
	 *
	 * @param listIdentification The listIdentification
	 */
	@JsonProperty("listIdentification")
	public void setListIdentification(String listIdentification) {
		this.listIdentification = listIdentification;
	}

	/**
	 * With list identification dataConfig list.
	 *
	 * @param listIdentification the list identification
	 * @return the dataConfig list
	 */
	public DCList withListIdentification(String listIdentification) {
		this.listIdentification = listIdentification;
		return this;
	}

	/**
	 * Gets total positions on list.
	 *
	 * @return The      totalPositionsOnList
	 */
	@JsonProperty("totalPositionsOnList")
	public BigInteger getTotalPositionsOnList() {
		return totalPositionsOnList;
	}

	/**
	 * Sets total positions on list.
	 *
	 * @param totalPositionsOnList The totalPositionsOnList
	 */
	@JsonProperty("totalPositionsOnList")
	public void setTotalPositionsOnList(BigInteger totalPositionsOnList) {
		this.totalPositionsOnList = totalPositionsOnList;
	}

	/**
	 * With total positions on list dataConfig list.
	 *
	 * @param totalPositionsOnList the total positions on list
	 * @return the dataConfig list
	 */
	public DCList withTotalPositionsOnList(BigInteger totalPositionsOnList) {
		this.totalPositionsOnList = totalPositionsOnList;
		return this;
	}

	/**
	 * Gets prime number.
	 *
	 * @return The      primeNumber
	 */
	@JsonProperty("primeNumber")
	public BigInteger getPrimeNumber() {
		return primeNumber;
	}

	/**
	 * Sets prime number.
	 *
	 * @param primeNumber The primeNumber
	 */
	@JsonProperty("primeNumber")
	public void setPrimeNumber(BigInteger primeNumber) {
		this.primeNumber = primeNumber;
	}

	/**
	 * With prime number dataConfig list.
	 *
	 * @param primeNumber the prime number
	 * @return the dataConfig list
	 */
	public DCList withPrimeNumber(BigInteger primeNumber) {
		this.primeNumber = primeNumber;
		return this;
	}

	/**
	 * Is blank boolean.
	 *
	 * @return The      isBlank
	 */
	@JsonProperty("isBlank")
	public boolean isBlank() {
		return isBlank;
	}

	/**
	 * Is blank.
	 *
	 * @param isBlank The isBlank
	 */
	@JsonProperty("isBlank")
	public void isBlank(boolean isBlank) {
		this.isBlank = isBlank;
	}

	/**
	 * With is blank dataConfig list.
	 *
	 * @param isBlank the is blank
	 * @return the dataConfig list
	 */
	public DCList withIsBlank(Boolean isBlank) {
		this.isBlank = isBlank;
		return this;
	}

	/**
	 * Gets candidate positions.
	 *
	 * @return The      candidatePositions
	 */
	@JsonProperty("candidatePositions")
	public List<DCCandidatePosition> getCandidatePositions() {
		return candidatePositions;
	}

	/**
	 * Sets candidate positions.
	 *
	 * @param candidatePositions The candidatePositions
	 */
	@JsonProperty("candidatePositions")
	public void setCandidatePositions(List<DCCandidatePosition> candidatePositions) {
		this.candidatePositions = candidatePositions;
	}

	/**
	 * With candidate positions dataConfig list.
	 *
	 * @param candidatePositions the candidate positions
	 * @return the dataConfig list
	 */
	public DCList withCandidatePositions(List<DCCandidatePosition> candidatePositions) {
		this.candidatePositions = candidatePositions;
		return this;
	}

	/**
	 * Gets changed ballots.
	 *
	 * @return the changed ballots
	 */
	@JsonIgnore
	public BigInteger getChangedBallots() {
		return changedBallots;
	}

	/**
	 * Sets changed ballots.
	 *
	 * @param changedBallots the changed ballots
	 */
	@JsonIgnore
	public void setChangedBallots(BigInteger changedBallots) {
		this.changedBallots = changedBallots;
	}

	/**
	 * Increment changed ballots.
	 *
	 * @param increment the increment
	 */
	@JsonIgnore
	public void incrementChangedBallots(BigInteger increment) {
		this.changedBallots = changedBallots.add(increment);
	}

	/**
	 * Gets candidate votes.
	 *
	 * @return the candidate votes
	 */
	@JsonIgnore
	public BigInteger getCandidateVotes() {
		return candidateVotes;
	}

	/**
	 * Sets candidate votes.
	 *
	 * @param candidateVotes the candidate votes
	 */
	@JsonIgnore
	public void setCandidateVotes(BigInteger candidateVotes) {
		this.candidateVotes = candidateVotes;
	}

	/**
	 * Increment candidate votes.
	 *
	 * @param increment the increment
	 */
	@JsonIgnore
	public void incrementCandidateVotes(BigInteger increment) {
		this.candidateVotes = candidateVotes.add(increment);
	}

	/**
	 * Gets additional votes.
	 *
	 * @return the additional votes
	 */
	@JsonIgnore
	public BigInteger getAdditionalVotes() {
		return additionalVotes;
	}

	/**
	 * Sets additional votes.
	 *
	 * @param additionalVotes the additional votes
	 */
	@JsonIgnore
	public void setAdditionalVotes(BigInteger additionalVotes) {
		this.additionalVotes = additionalVotes;
	}

	/**
	 * Increment additional votes.
	 *
	 * @param increment the increment
	 */
	@JsonIgnore
	public void incrementAdditionalVotes(BigInteger increment) {
		this.additionalVotes = additionalVotes.add(increment);
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(final String alias) {
		this.alias = alias;
	}

	public DCList withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	/**
	 * Gets party votes.
	 *
	 * @return the party votes
	 */
	@JsonIgnore
	public BigInteger getPartyVotes() {
		return partyVotes;
	}

	/**
	 * Sets party votes.
	 *
	 * @param partyVotes the party votes
	 */
	@JsonIgnore
	public void setPartyVotes(BigInteger partyVotes) {
		this.partyVotes = partyVotes;
	}

	/**
	 * Increment party votes.
	 *
	 * @param increment the increment
	 */
	@JsonIgnore
	public void incrementPartyVotes(BigInteger increment) {
		this.partyVotes = partyVotes.add(increment);
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder().append(listIdentification).append(totalPositionsOnList).append(primeNumber).append(isBlank)
				.append(candidatePositions).toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if (!(other instanceof DCList)) {
			return false;
		}
		DCList rhs = (DCList) other;
		return new EqualsBuilder().append(listIdentification, rhs.listIdentification).append(totalPositionsOnList, rhs.totalPositionsOnList)
				.append(primeNumber, rhs.primeNumber).append(isBlank, rhs.isBlank).append(candidatePositions, rhs.candidatePositions).isEquals();
	}

	/**
	 * Get candidate by prime number optional.
	 *
	 * @param primeNumber the prime number
	 * @return the optional
	 */
	@JsonIgnore
	public Optional<DCCandidatePosition> getCandidateByPrimeNumber(BigInteger primeNumber) {
		return this.candidatePositions.stream().filter(cp -> cp.getPrimeNumber().equals(primeNumber)).findFirst();
	}

}
