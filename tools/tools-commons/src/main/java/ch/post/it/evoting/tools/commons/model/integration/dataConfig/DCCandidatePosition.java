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
 * The type dataConfig candidate position.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "candidateIdentification", "alias", "candidateListId", "primeNumber", "initialAccumulation" })
public class DCCandidatePosition implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -6284168569235310574L;

	@JsonProperty("candidateIdentification")
	private String candidateIdentification;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("candidateListId")
	private String candidateListId;

	@JsonProperty("primeNumber")
	private List<BigInteger> primeNumber;

	@JsonProperty("initialAccumulation")
	private BigInteger initialAccumulation;

	private boolean isBlank = false;

	private BigInteger totalVotes = BigInteger.ZERO;

	private List<DCCandidateVotesByList> candidateVotesByListList = new ArrayList<>();

	/**
	 * No args constructor for use in serialization
	 */
	public DCCandidatePosition() {
		//DO nothing
	}

	/**
	 * Instantiates a new dataConfig candidate position.
	 *
	 * @param candidateIdentification      the candidate identification
	 * @param candidateReferenceOnPosition the candidate reference on position
	 * @param positionOnList               the position on list
	 * @param primeNumber                  the prime number
	 * @param isBlank                      the is blank
	 */
	public DCCandidatePosition(String candidateIdentification, List<BigInteger> primeNumber, boolean isBlank) {
		this.candidateIdentification = candidateIdentification;
		this.primeNumber = primeNumber;
		this.isBlank = isBlank;
	}

	/**
	 * Gets candidate identification.
	 *
	 * @return The      candidateIdentification
	 */
	@JsonProperty("candidateIdentification")
	public String getCandidateIdentification() {
		return candidateIdentification;
	}

	/**
	 * Sets candidate identification.
	 *
	 * @param candidateIdentification The candidateIdentification
	 */
	@JsonProperty("candidateIdentification")
	public void setCandidateIdentification(String candidateIdentification) {
		this.candidateIdentification = candidateIdentification;
	}

	/**
	 * With candidate identification rcc candidate position.
	 *
	 * @param candidateIdentification the candidate identification
	 * @return the rcc candidate position
	 */
	public DCCandidatePosition withCandidateIdentification(String candidateIdentification) {
		this.candidateIdentification = candidateIdentification;
		return this;
	}

	/**
	 * Gets prime number.
	 *
	 * @return The      primeNumber
	 */
	@JsonProperty("primeNumber")
	public List<BigInteger> getPrimeNumber() {
		return primeNumber;
	}

	/**
	 * Sets prime number.
	 *
	 * @param primeNumber The primeNumber
	 */
	@JsonProperty("primeNumber")
	public void setPrimeNumber(List<BigInteger> primeNumber) {
		this.primeNumber = primeNumber;
	}

	/**
	 * With prime number dataConfig candidate position.
	 *
	 * @param primeNumber the prime number
	 * @return the rcc candidate position
	 */
	public DCCandidatePosition withPrimeNumber(List<BigInteger> primeNumber) {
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
	 * With is blank dataConfig candidate position.
	 *
	 * @param isBlank the is blank
	 * @return the rcc candidate position
	 */
	public DCCandidatePosition withIsBlank(Boolean isBlank) {
		this.isBlank = isBlank;
		return this;
	}

	/**
	 * Gets total votes.
	 *
	 * @return the total votes
	 */
	@JsonIgnore
	public BigInteger getTotalVotes() {
		return totalVotes;
	}

	/**
	 * Sets total votes.
	 *
	 * @param totalVotes the total votes
	 */
	@JsonIgnore
	public void setTotalVotes(BigInteger totalVotes) {
		this.totalVotes = totalVotes;
	}

	/**
	 * Increment total votes.
	 *
	 * @param increment the increment
	 */
	@JsonIgnore
	public void incrementTotalVotes(BigInteger increment) {
		this.totalVotes = totalVotes.add(increment);
	}

	/**
	 * Gets candidate votes by list list.
	 *
	 * @return the candidate votes by list list
	 */
	@JsonIgnore
	public List<DCCandidateVotesByList> getCandidateVotesByListList() {
		return candidateVotesByListList;
	}

	/**
	 * Sets candidate votes by list list.
	 *
	 * @param candidateVotesByListList the candidate votes by list list
	 */
	@JsonIgnore
	public void setCandidateVotesByListList(List<DCCandidateVotesByList> candidateVotesByListList) {
		this.candidateVotesByListList = candidateVotesByListList;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(final String alias) {
		this.alias = alias;
	}

	public String getCandidateListId() {
		return candidateListId;
	}

	public void setCandidateListId(final String candidateListId) {
		this.candidateListId = candidateListId;
	}

	/**
	 * With candidateListId dataConfig candidate position.
	 *
	 * @param candidateListId the candidateListId
	 * @return the dataConfig candidate position
	 */
	public DCCandidatePosition withCandidateListId(String candidateListId) {
		this.candidateListId = candidateListId;
		return this;
	}

	/**
	 * @return the initialAccumulation
	 */
	@JsonProperty("initialAccumulation")
	public BigInteger getInitialAccumulation() {
		return initialAccumulation;
	}

	/**
	 * @param initialAccumulation the initialAccumulation to set
	 */
	@JsonProperty("initialAccumulation")
	public void setInitialAccumulation(BigInteger initialAccumulation) {
		this.initialAccumulation = initialAccumulation;
	}

	/**
	 * With initialAccumulation dataConfig candidate position.
	 *
	 * @param initialAccumulation
	 * @return
	 */
	public DCCandidatePosition withInitialAccumulation(BigInteger initialAccumulation) {
		this.initialAccumulation = initialAccumulation;
		return this;
	}

	/**
	 * With alias dataConfig candidate position.
	 *
	 * @param alias the alias
	 * @return the dataConfig candidate position
	 */
	public DCCandidatePosition withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder().append(candidateIdentification).append(primeNumber).append(isBlank).toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if (!(other instanceof DCCandidatePosition)) {
			return false;
		}
		DCCandidatePosition rhs = (DCCandidatePosition) other;
		return new EqualsBuilder().append(candidateIdentification, rhs.candidateIdentification).append(primeNumber, rhs.primeNumber)
				.append(isBlank, rhs.isBlank).isEquals();
	}

	/**
	 * Find candidate votes by list optional.
	 *
	 * @param targetListId the target list id
	 * @return the optional
	 */
	public Optional<DCCandidateVotesByList> findCandidateVotesByList(String targetListId) {
		return this.candidateVotesByListList.stream().filter(vbl -> vbl.getListIdentification().equals(targetListId)).findFirst();
	}

}
