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

import ch.post.it.evoting.tools.commons.constants.OptionTypesEnum;
import ch.post.it.evoting.tools.commons.exception.BaseRuntimeException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;

/**
 * The type dataConfig vote.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "id", "alias", "questions" })
public class DCVote implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 6488091689802182197L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("questions")
	private List<DCQuestion> questions = new ArrayList<>();

	private BigInteger countOfReceivedBallotsTotal = BigInteger.ZERO;

	private BigInteger countOfAccountedBallotsTotal = BigInteger.ZERO;

	private BigInteger countOfUnaccountedBallotsTotal = BigInteger.ZERO;

	private BigInteger countOfUnaccountedBlankBallots = BigInteger.ZERO;

	private BigInteger countOfUnaccountedInvalidBallots = BigInteger.ZERO;

	/**
	 * No args constructor for use in serialization
	 */
	public DCVote() {
		//Do nothing
	}

	/**
	 * Instantiates a new dataConfig vote.
	 *
	 * @param id                       the id
	 * @param alias                    the alias
	 * @param type                     the type
	 * @param countOfVotersInformation the count of voters information
	 * @param numberOfSeats            the number of seats
	 * @param questions                the questions
	 * @param lists                    the lists
	 */
	public DCVote(String id, String alias, String type, List<DCQuestion> questions) {
		this.id = id;
		this.alias = alias;
		this.questions = questions;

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
	 * With id dataConfig vote.
	 *
	 * @param id the id
	 * @return the dataConfig vote
	 */
	public DCVote withId(String id) {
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
	 * With alias dataConfig vote.
	 *
	 * @param alias the alias
	 * @return the dataConfig vote
	 */
	public DCVote withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	/**
	 * Gets questions.
	 *
	 * @return The      questions
	 */
	@JsonProperty("questions")
	public List<DCQuestion> getQuestions() {
		return questions;
	}

	/**
	 * Sets questions.
	 *
	 * @param questions The questions
	 */
	@JsonProperty("questions")
	public void setQuestions(List<DCQuestion> questions) {
		this.questions = questions;
	}

	/**
	 * With questions dataConfig vote.
	 *
	 * @param questions the questions
	 * @return the dataConfig vote
	 */
	public DCVote withQuestions(List<DCQuestion> questions) {
		this.questions = questions;
		return this;
	}

	/**
	 * Gets count of received ballots total.
	 *
	 * @return the count of received ballots total
	 */
	@JsonIgnore
	public BigInteger getCountOfReceivedBallotsTotal() {
		return countOfReceivedBallotsTotal;
	}

	/**
	 * With count of received ballots total dataConfig vote.
	 *
	 * @param value the value
	 * @return the dataConfig vote
	 */
	public DCVote withCountOfReceivedBallotsTotal(BigInteger value) {
		this.countOfReceivedBallotsTotal = value;
		return this;
	}

	/**
	 * Increment count of received ballots total.
	 *
	 * @param increment the increment
	 */
	public void incrementCountOfReceivedBallotsTotal(BigInteger increment) {
		this.countOfReceivedBallotsTotal = this.countOfReceivedBallotsTotal.add(increment);
	}

	/**
	 * Gets count of accounted ballots total.
	 *
	 * @return the count of accounted ballots total
	 */
	@JsonIgnore
	public BigInteger getCountOfAccountedBallotsTotal() {
		return countOfAccountedBallotsTotal;
	}

	/**
	 * With count of accounted ballots total dataConfig vote.
	 *
	 * @param value the value
	 * @return the dataConfig vote
	 */
	public DCVote withCountOfAccountedBallotsTotal(BigInteger value) {
		this.countOfAccountedBallotsTotal = value;
		return this;
	}

	/**
	 * Increment count of accounted ballots total.
	 *
	 * @param increment the increment
	 */
	public void incrementCountOfAccountedBallotsTotal(BigInteger increment) {
		this.countOfAccountedBallotsTotal = this.countOfAccountedBallotsTotal.add(increment);
	}

	/**
	 * Gets count of unaccounted ballots total.
	 *
	 * @return the count of unaccounted ballots total
	 */
	@JsonIgnore
	public BigInteger getCountOfUnaccountedBallotsTotal() {
		return countOfUnaccountedBallotsTotal;
	}

	/**
	 * With count of unaccounted ballots total dataConfig vote.
	 *
	 * @param value the value
	 * @return the dataConfig vote
	 */
	public DCVote withCountOfUnaccountedBallotsTotal(BigInteger value) {
		this.countOfUnaccountedBallotsTotal = value;
		return this;
	}

	/**
	 * Increment count of unaccounted ballots total.
	 *
	 * @param increment the increment
	 */
	public void incrementCountOfUnaccountedBallotsTotal(BigInteger increment) {
		this.countOfUnaccountedBallotsTotal = this.countOfUnaccountedBallotsTotal.add(increment);
	}

	/**
	 * Gets count of unaccounted blank ballots.
	 *
	 * @return the count of unaccounted blank ballots
	 */
	@JsonIgnore
	public BigInteger getCountOfUnaccountedBlankBallots() {
		return countOfUnaccountedBlankBallots;
	}

	/**
	 * With count of unaccounted blank ballots dataConfig vote.
	 *
	 * @param value the value
	 * @return the dataConfig vote
	 */
	public DCVote withCountOfUnaccountedBlankBallots(BigInteger value) {
		this.countOfUnaccountedBlankBallots = value;
		return this;
	}

	/**
	 * Increment count of unaccounted blank ballots.
	 *
	 * @param increment the increment
	 */
	public void incrementCountOfUnaccountedBlankBallots(BigInteger increment) {
		this.countOfUnaccountedBlankBallots = this.countOfUnaccountedBlankBallots.add(increment);
	}

	/**
	 * Gets count of unaccounted invalid ballots.
	 *
	 * @return the count of unaccounted invalid ballots
	 */
	@JsonIgnore
	public BigInteger getCountOfUnaccountedInvalidBallots() {
		return countOfUnaccountedInvalidBallots;
	}

	/**
	 * With count of unaccounted invalid ballots dataConfig vote.
	 *
	 * @param value the value
	 * @return the dataConfig vote
	 */
	public DCVote withCountOfUnaccountedInvalidBallots(BigInteger value) {
		this.countOfUnaccountedInvalidBallots = value;
		return this;
	}

	/**
	 * Increment count of unaccounted invalid ballots.
	 *
	 * @param increment the increment
	 */
	public void incrementCountOfUnaccountedInvalidBallots(BigInteger increment) {
		this.countOfUnaccountedInvalidBallots = this.countOfUnaccountedInvalidBallots.add(increment);
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder().append(id).append(alias).append(questions).append(countOfAccountedBallotsTotal)
				.append(countOfReceivedBallotsTotal).append(countOfUnaccountedBallotsTotal).append(countOfUnaccountedBlankBallots)
				.append(countOfUnaccountedInvalidBallots).toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if (!(other instanceof DCVote)) {
			return false;
		}
		DCVote rhs = (DCVote) other;
		return new EqualsBuilder().append(id, rhs.id).append(alias, rhs.alias).append(questions, rhs.questions)
				.append(countOfAccountedBallotsTotal, rhs.countOfAccountedBallotsTotal)
				.append(countOfReceivedBallotsTotal, rhs.countOfReceivedBallotsTotal)
				.append(countOfUnaccountedBallotsTotal, rhs.countOfUnaccountedBallotsTotal)
				.append(countOfUnaccountedBlankBallots, rhs.countOfUnaccountedBlankBallots)
				.append(countOfUnaccountedInvalidBallots, rhs.countOfUnaccountedInvalidBallots).isEquals();
	}

	/**
	 * Gets question.
	 *
	 * @param alias the alias
	 * @return the question
	 */
	@JsonIgnore
	public DCQuestion getQuestion(String alias) {

		Optional<DCQuestion> questionOptional = getQuestions().stream().filter(question -> question.getAlias().equals(alias)).findFirst();

		if (!questionOptional.isPresent()) {
			throw new BaseRuntimeException(String.format("No question with alias %s exists for contest %s", alias, this.alias),
					ErrorCode.CONTENT_NOT_VALID);
		}

		return questionOptional.get();
	}

	/**
	 * Find question by prime number rcc question.
	 *
	 * @param primeNumber the prime number
	 * @return the rcc question
	 */
	@JsonIgnore
	public DCQuestion findQuestionByPrimeNumber(BigInteger primeNumber) {
		for (DCQuestion question : getQuestions()) {
			for (DCAnswer option : question.getOptions()) {
				if (option.getPrimeNumber().equals(primeNumber)) {
					return question;
				}
			}
		}
		return null;
	}

	/**
	 * Is ballot blank boolean.
	 *
	 * @param primeNumber the prime number
	 * @param votes       the votes
	 * @return the boolean
	 */
	public boolean isBallotBlank(BigInteger primeNumber, String[] votes) {

		DCQuestion question = findQuestionByPrimeNumber(primeNumber);

		//if standard ballot, if option type blank => unaccounted
		if (question.isStandard()) {
			if (question.getOptionByPrimeNumber(primeNumber).getOptionType().intValue() == OptionTypesEnum.BLANK.getType()) {
				DCQuestion tieBreak = getTieBreakForQuestion(question.getAlias());
				//if question is not referenced by a variant ballot, then is unaccounted blank
				if (tieBreak == null) {
					return true;
				} else {
					//Check if the variant ballot the question belongs to, is blank
					return isVariantBallotBlank(votes, tieBreak);
				}
			}
			return false;

		} else { // is variant ballot
			return isVariantBallotBlank(votes, question);
		}
	}

	private DCQuestion getTieBreakForQuestion(String alias) {

		for (DCQuestion question : getQuestions()) {
			if (question.isVariant()) {
				for (DCAnswer option : question.getOptions()) {
					if (option.getOptionReferencedQuestion() != null && option.getOptionReferencedQuestion().equals(alias)) {
						return question;
					}
				}
			}
		}

		return null;
	}

	private List<BigInteger> getBlankOptionsForVariantBallot(List<DCAnswer> optionsList) {

		List<BigInteger> blankOptions = new ArrayList<>();

		for (DCAnswer option : optionsList) {
			if (option.getOptionReferencedQuestion() != null) {
				// Get the referenced question
				DCQuestion question = getQuestion(option.getOptionReferencedQuestion());
				// Add the blank prime number for the referenced question
				blankOptions.add(question.getPrimeNumberForBlankOption());
			} else {
				// Add the blank prime number for the tie break question
				blankOptions.add(option.getPrimeNumber());
			}
		}

		return blankOptions;
	}

	private boolean isVariantBallotBlank(String[] votes, DCQuestion tieBreak) {

		List<BigInteger> blankOptionsList = getBlankOptionsForVariantBallot(tieBreak.getOptions());
		boolean blank = false;

		// Look for the blank options in the prime numbers the user voted
		for (BigInteger blankOption : blankOptionsList) {
			blank = false;
			for (String primeNumber : votes) {
				if (primeNumber.equals(blankOption.toString())) {
					blank = true;
				}
			}
			// Did not find one of the blank options within the prime numbers, return false
			if (!blank) {
				return false;
			}
		}

		return blank;
	}
}
