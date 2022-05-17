/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig;

import java.io.Serializable;
import java.math.BigInteger;

import javax.annotation.processing.Generated;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * The type dc answer.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "id", "alias", "optionType", "optionReferencedQuestion", "primeNumber" })
public class DCAnswer implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 6698410781539899282L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("optionType")
	private BigInteger optionType;

	@JsonProperty("optionReferencedQuestion")
	private String optionReferencedQuestion;

	@JsonProperty("primeNumber")
	private BigInteger primeNumber;

	@JsonIgnore
	private BigInteger totalVotes;

	/**
	 * No args constructor for use in serialization
	 */
	public DCAnswer() {
		this.totalVotes = BigInteger.ZERO;
	}

	/**
	 * Instantiates a new Rcc option.
	 *
	 * @param id                       the id
	 * @param alias                    the alias
	 * @param optionType               the option type
	 * @param optionReferencedQuestion the option referenced question
	 * @param primeNumber              the prime number
	 * @param totalVotes               the total votes
	 */
	public DCAnswer(String id, String alias, BigInteger optionType, String optionReferencedQuestion, BigInteger primeNumber, BigInteger totalVotes) {
		this.id = id;
		this.alias = alias;
		this.optionType = optionType;
		this.optionReferencedQuestion = optionReferencedQuestion;
		this.primeNumber = primeNumber;
		this.totalVotes = totalVotes;
	}

	/**
	 * Gets id.
	 *
	 * @return The      id
	 */
	@JsonProperty("id")
	public String getId() {
		return id;
	}

	/**
	 * Sets id.
	 *
	 * @param id The id
	 */
	@JsonProperty("id")
	public void setId(String id) {
		this.id = id;
	}

	/**
	 * With id rcc option.
	 *
	 * @param id the id
	 * @return the rcc option
	 */
	public DCAnswer withId(String id) {
		this.id = id;
		return this;
	}

	/**
	 * Gets alias.
	 *
	 * @return The      alias
	 */
	@JsonProperty("alias")
	public String getAlias() {
		return alias;
	}

	/**
	 * Sets alias.
	 *
	 * @param alias The alias
	 */
	@JsonProperty("alias")
	public void setAlias(String alias) {
		this.alias = alias;
	}

	/**
	 * With alias rcc option.
	 *
	 * @param alias the alias
	 * @return the rcc option
	 */
	public DCAnswer withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	/**
	 * Gets option type.
	 *
	 * @return The      optionType
	 */
	@JsonProperty("optionType")
	public BigInteger getOptionType() {
		return optionType;
	}

	/**
	 * Sets option type.
	 *
	 * @param optionType The optionType
	 */
	@JsonProperty("optionType")
	public void setOptionType(BigInteger optionType) {
		this.optionType = optionType;
	}

	/**
	 * With option type rcc option.
	 *
	 * @param optionType the option type
	 * @return the rcc option
	 */
	public DCAnswer withOptionType(BigInteger optionType) {
		this.optionType = optionType;
		return this;
	}

	/**
	 * Gets option referenced question.
	 *
	 * @return The      optionReferencedQuestion
	 */
	@JsonProperty("optionReferencedQuestion")
	public String getOptionReferencedQuestion() {
		return optionReferencedQuestion;
	}

	/**
	 * Sets option referenced question.
	 *
	 * @param optionReferencedQuestion The optionReferencedQuestion
	 */
	@JsonProperty("optionReferencedQuestion")
	public void setOptionReferencedQuestion(String optionReferencedQuestion) {
		this.optionReferencedQuestion = optionReferencedQuestion;
	}

	/**
	 * With option referenced question rcc option.
	 *
	 * @param optionReferencedQuestion the option referenced question
	 * @return the rcc option
	 */
	public DCAnswer withOptionReferencedQuestion(String optionReferencedQuestion) {
		this.optionReferencedQuestion = optionReferencedQuestion;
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
	 * With prime number rcc option.
	 *
	 * @param primeNumber the prime number
	 * @return the rcc option
	 */
	public DCAnswer withPrimeNumber(BigInteger primeNumber) {
		this.primeNumber = primeNumber;
		return this;
	}

	/**
	 * Gets total votes.
	 *
	 * @return The      totalVotes
	 */
	public BigInteger getTotalVotes() {
		return totalVotes;
	}

	/**
	 * Sets total votes.
	 *
	 * @param totalVotes The totalVotes
	 */
	public void setTotalVotes(BigInteger totalVotes) {
		this.totalVotes = totalVotes;
	}

	/**
	 * With total votes rcc option.
	 *
	 * @param totalVotes the total votes
	 * @return the rcc option
	 */
	public DCAnswer withTotalVotes(BigInteger totalVotes) {
		this.totalVotes = totalVotes;
		return this;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder().append(id).append(alias).append(optionType).append(optionReferencedQuestion).append(primeNumber).toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if (!(other instanceof DCAnswer)) {
			return false;
		}
		DCAnswer rhs = (DCAnswer) other;
		return new EqualsBuilder().append(id, rhs.id).append(alias, rhs.alias).append(optionType, rhs.optionType)
				.append(optionReferencedQuestion, rhs.optionReferencedQuestion).append(primeNumber, rhs.primeNumber).isEquals();
	}

	public DCAnswer copy() {
		return new DCAnswer().withAlias(this.alias).withId(this.id).withOptionType(this.optionType)
				.withOptionReferencedQuestion(this.optionReferencedQuestion).withPrimeNumber(this.primeNumber);
	}

	/**
	 * Increment total votes.
	 *
	 * @param increment the increment
	 */
	public void incrementTotalVotes(BigInteger increment) {
		this.totalVotes = this.totalVotes.add(increment);
	}

}
