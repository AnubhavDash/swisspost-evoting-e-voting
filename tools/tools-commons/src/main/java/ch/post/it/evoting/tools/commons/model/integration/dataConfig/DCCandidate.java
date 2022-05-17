/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.List;

import javax.annotation.processing.Generated;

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
@JsonPropertyOrder({ "candidateIdentification", "alias", "primeNumber", "blank" })
public class DCCandidate implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -8759536925524333302L;

	@JsonProperty("candidateIdentification")
	private String candidateIdentification;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("primeNumber")
	private List<BigInteger> primeNumber;

	@JsonProperty("blank")
	private boolean blank;

	private BigInteger totalVotes = BigInteger.ZERO;

	/**
	 * No args constructor for use in serialization
	 */
	public DCCandidate() {
		//DO nothing
	}

	/**
	 * Instantiates a new dataConfig candidate position.
	 *
	 * @param candidateIdentification
	 * @param alias
	 * @param primeNumber
	 */
	public DCCandidate(String candidateIdentification, String alias, List<BigInteger> primeNumber) {
		this.alias = alias;
		this.candidateIdentification = candidateIdentification;
		this.primeNumber = primeNumber;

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
	public DCCandidate withCandidateIdentification(String candidateIdentification) {
		this.candidateIdentification = candidateIdentification;
		return this;
	}

	/**
	 * @return the primeNumber
	 */
	public List<BigInteger> getPrimeNumber() {
		return primeNumber;
	}

	/**
	 * @param primeNumber the primeNumber to set
	 */
	public void setPrimeNumber(List<BigInteger> primeNumber) {
		this.primeNumber = primeNumber;
	}

	/**
	 * With prime number rcc candidate position.
	 *
	 * @param primeNumber the prime number
	 * @return the rcc candidate position
	 */
	public DCCandidate withPrimeNumber(List<BigInteger> primeNumber) {
		this.primeNumber = primeNumber;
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

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	/**
	 * @return the alias
	 */
	public String getAlias() {
		return alias;
	}

	/**
	 * @param alias the alias to set
	 */
	public void setAlias(String alias) {
		this.alias = alias;
	}

	/**
	 * @return the blank
	 */
	public boolean isBlank() {
		return blank;
	}

	/**
	 * @param blank the blank to set
	 */
	public void setBlank(boolean blank) {
		this.blank = blank;
	}
}
