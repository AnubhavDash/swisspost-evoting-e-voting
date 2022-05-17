/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.annotation.processing.Generated;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.tools.commons.constants.AnswerTypesEnum;
import ch.post.it.evoting.tools.commons.constants.OptionTypesEnum;

/**
 * The type dataConfig question.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "id", "alias", "answerType", "options" })
public class DCQuestion implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -8227400437496416002L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("answerType")
	private BigInteger answerType;

	@JsonProperty("options")
	private List<DCAnswer> options = new ArrayList<>();

	@JsonIgnore
	private BigInteger countOfReceivedBallotsTotal = BigInteger.ZERO;

	@JsonIgnore
	private BigInteger countOfAccountedBallotsTotal = BigInteger.ZERO;

	@JsonIgnore
	private BigInteger countOfUnaccountedBallotsTotal = BigInteger.ZERO;

	@JsonIgnore
	private BigInteger countOfUnaccountedBlankBallots = BigInteger.ZERO;

	@JsonIgnore
	private BigInteger countOfUnaccountedInvalidBallots = BigInteger.ZERO;

	/**
	 * No args constructor for use in serialization
	 */
	public DCQuestion() {
		//DO nothing
	}

	/**
	 * Instantiates a new dataConfig question.
	 *
	 * @param id                      the id
	 * @param alias                   the alias
	 * @param answerType              the answer type
	 * @param echBallotIdentification the ech ballot identification
	 * @param options                 the options
	 */
	public DCQuestion(String id, String alias, BigInteger answerType, List<DCAnswer> options) {
		this.id = id;
		this.alias = alias;
		this.answerType = answerType;
		this.options = options;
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
	 * With id dataConfig question.
	 *
	 * @param id the id
	 * @return the dataConfig question
	 */
	public DCQuestion withId(String id) {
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
	 * With alias dataConfig question.
	 *
	 * @param alias the alias
	 * @return the dataConfig question
	 */
	public DCQuestion withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	/**
	 * Gets answer type.
	 *
	 * @return The      answerType
	 */
	@JsonProperty("answerType")
	public BigInteger getAnswerType() {
		return answerType;
	}

	/**
	 * Sets answer type.
	 *
	 * @param answerType The answerType
	 */
	@JsonProperty("answerType")
	public void setAnswerType(BigInteger answerType) {
		this.answerType = answerType;
	}

	/**
	 * With answer type dataConfig question.
	 *
	 * @param answerType the answer type
	 * @return the dataConfig question
	 */
	public DCQuestion withAnswerType(BigInteger answerType) {
		this.answerType = answerType;
		return this;
	}

	/**
	 * Gets options.
	 *
	 * @return The      options
	 */
	@JsonProperty("options")
	public List<DCAnswer> getOptions() {
		return options;
	}

	/**
	 * Sets options.
	 *
	 * @param options The options
	 */
	@JsonProperty("options")
	public void setOptions(List<DCAnswer> options) {
		this.options = options;
	}

	/**
	 * With options dataConfig question.
	 *
	 * @param options the options
	 * @return the dataConfig question
	 */
	public DCQuestion withOptions(List<DCAnswer> options) {
		this.options = options;
		return this;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder().append(id).append(alias).append(answerType).append(options).toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if (!(other instanceof DCQuestion)) {
			return false;
		}
		DCQuestion rhs = (DCQuestion) other;
		return new EqualsBuilder().append(id, rhs.id).append(alias, rhs.alias).append(answerType, rhs.answerType).append(options, rhs.options)
				.isEquals();
	}

	public DCQuestion copy() {
		return new DCQuestion().withAlias(this.alias).withId(this.id).withAnswerType(this.answerType)
				.withOptions(this.options.stream().map(DCAnswer::copy).collect(Collectors.toList()));
	}

	/**
	 * Get the votes for the option with alias alias
	 *
	 * @param alias the alias
	 * @return votes votes for option
	 */
	public BigInteger getVotesForOption(String alias) {

		return getOptions().stream().filter(answer -> answer.getAlias().equals(alias)).findFirst().get().getTotalVotes();

	}

	/**
	 * Aggregates the votes for the option
	 *
	 * @param alias the alias
	 * @param votes the votes
	 */
	public void setVotesForOption(String alias, BigInteger votes) {

		for (DCAnswer option : getOptions()) {
			if (option.getAlias().equals(alias)) {
				option.incrementTotalVotes(votes);
			}
		}

	}

	/**
	 * Is standard boolean.
	 *
	 * @return the boolean
	 */
	@JsonIgnore
	public boolean isStandard() {
		//standard => answerType 1, 2 and 3
		int answerTypeValue = this.getAnswerType().intValue();
		if (answerTypeValue == AnswerTypesEnum.ANSWER_YES_NO.getType() || answerTypeValue == AnswerTypesEnum.ANSWER_YES_NO_VOID.getType()
				|| answerTypeValue == AnswerTypesEnum.ANSWER_MARKED_UNMARKED.getType()) {
			return true;
		}
		return false;
	}

	/**
	 * Is variant boolean.
	 *
	 * @return the boolean
	 */
	@JsonIgnore
	public boolean isVariant() {
		//variant => answerType 4, 5, 6 and 7
		int answerTypeValue = this.getAnswerType().intValue();
		if (answerTypeValue == AnswerTypesEnum.ANSWER_INITIATIVE_COUNTER_PROJECT.getType()
				|| answerTypeValue == AnswerTypesEnum.ANSWER_INITIATIVE_COUNTER_PROPOSITION.getType()
				|| answerTypeValue == AnswerTypesEnum.ANSWER_OBJECT_COUNTER_PROPOSITION.getType()
				|| answerTypeValue == AnswerTypesEnum.ANSWER_MAIN_SUB_PROPOSAL.getType()) {
			return true;
		}
		return false;
	}

	/**
	 * Gets option by prime number.
	 *
	 * @param primeNumber the prime number
	 * @return the option by prime number
	 */
	@JsonIgnore
	public DCAnswer getOptionByPrimeNumber(BigInteger primeNumber) {
		for (DCAnswer option : getOptions()) {
			if (option.getPrimeNumber().equals(primeNumber)) {
				return option;
			}
		}
		return null;
	}

	/**
	 * Gets count of received ballots total.
	 *
	 * @return the count of received ballots total
	 */
	public BigInteger getCountOfReceivedBallotsTotal() {
		return countOfReceivedBallotsTotal;
	}

	/**
	 * Sets count of received ballots total.
	 *
	 * @param countOfReceivedBallotsTotal the count of received ballots total
	 */
	public void setCountOfReceivedBallotsTotal(BigInteger countOfReceivedBallotsTotal) {
		this.countOfReceivedBallotsTotal = countOfReceivedBallotsTotal;
	}

	/**
	 * Gets count of accounted ballots total.
	 *
	 * @return the count of accounted ballots total
	 */
	public BigInteger getCountOfAccountedBallotsTotal() {
		return countOfAccountedBallotsTotal;
	}

	/**
	 * Sets count of accounted ballots total.
	 *
	 * @param countOfAccountedBallotsTotal the count of accounted ballots total
	 */
	public void setCountOfAccountedBallotsTotal(BigInteger countOfAccountedBallotsTotal) {
		this.countOfAccountedBallotsTotal = countOfAccountedBallotsTotal;
	}

	/**
	 * Gets count of unaccounted ballots total.
	 *
	 * @return the count of unaccounted ballots total
	 */
	public BigInteger getCountOfUnaccountedBallotsTotal() {
		return countOfUnaccountedBallotsTotal;
	}

	/**
	 * Sets count of unaccounted ballots total.
	 *
	 * @param countOfUnaccountedBallotsTotal the count of unaccounted ballots total
	 */
	public void setCountOfUnaccountedBallotsTotal(BigInteger countOfUnaccountedBallotsTotal) {
		this.countOfUnaccountedBallotsTotal = countOfUnaccountedBallotsTotal;
	}

	/**
	 * Gets count of unaccounted blank ballots.
	 *
	 * @return the count of unaccounted blank ballots
	 */
	public BigInteger getCountOfUnaccountedBlankBallots() {
		return countOfUnaccountedBlankBallots;
	}

	/**
	 * Sets count of unaccounted blank ballots.
	 *
	 * @param countOfUnaccountedBlankBallots the count of unaccounted blank ballots
	 */
	public void setCountOfUnaccountedBlankBallots(BigInteger countOfUnaccountedBlankBallots) {
		this.countOfUnaccountedBlankBallots = countOfUnaccountedBlankBallots;
	}

	/**
	 * Gets count of unaccounted invalid ballots.
	 *
	 * @return the count of unaccounted invalid ballots
	 */
	public BigInteger getCountOfUnaccountedInvalidBallots() {
		return countOfUnaccountedInvalidBallots;
	}

	/**
	 * Sets count of unaccounted invalid ballots.
	 *
	 * @param countOfUnaccountedInvalidBallots the count of unaccounted invalid ballots
	 */
	public void setCountOfUnaccountedInvalidBallots(BigInteger countOfUnaccountedInvalidBallots) {
		this.countOfUnaccountedInvalidBallots = countOfUnaccountedInvalidBallots;
	}

	/**
	 * Gets prime number for blank option.
	 *
	 * @return the prime number for blank option
	 */
	@JsonIgnore
	public BigInteger getPrimeNumberForBlankOption() {

		for (DCAnswer option : this.getOptions()) {
			if (option.getOptionType().intValue() == OptionTypesEnum.BLANK.getType()) {
				return option.getPrimeNumber();
			}
		}

		return null;
	}
}
