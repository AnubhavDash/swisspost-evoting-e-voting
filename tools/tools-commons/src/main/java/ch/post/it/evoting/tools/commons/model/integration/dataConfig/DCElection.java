/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.processing.Generated;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * The type dataConfig contest.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "id", "alias", "numberOfSeats", "lists", "candidates", "writeIns" })
public class DCElection implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -5490318612629105505L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("alias")
	private String alias;

	private BigInteger countOfVotersInformation;

	@JsonProperty("numberOfSeats")
	private BigInteger numberOfSeats;

	@JsonProperty("lists")
	private List<DCList> lists = new ArrayList<>();

	@JsonProperty("candidates")
	private List<DCCandidate> candidates = new ArrayList<>();

	@JsonProperty("writeIns")
	private List<String> writeIns = new ArrayList<>();

	/**
	 * No args constructor for use in serialization
	 */
	public DCElection() {
		// Do nothing
	}

	/**
	 * Instantiates a new dataConfig election.
	 *
	 * @param id                       the id
	 * @param alias                    the alias
	 * @param type                     the type
	 * @param countOfVotersInformation the count of voters information
	 * @param numberOfSeats            the number of seats
	 * @param questions                the questions
	 * @param lists                    the lists
	 */
	public DCElection(String id, String alias, BigInteger countOfVotersInformation, BigInteger numberOfSeats, List<DCQuestion> questions,
			List<DCList> lists, List<String> writeIns) {
		this.id = id;
		this.alias = alias;
		this.countOfVotersInformation = countOfVotersInformation;
		this.lists = lists;
		this.writeIns = writeIns;
	}

	/**
	 * Gets id.
	 *
	 * @return The id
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
	 * With id rcc contest.
	 *
	 * @param id the id
	 * @return the rcc contest
	 */
	public DCElection withId(String id) {
		this.id = id;
		return this;
	}

	/**
	 * Gets alias.
	 *
	 * @return The alias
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
	 * With alias dataConfig election.
	 *
	 * @param alias the alias
	 * @return the dataConfig election
	 */
	public DCElection withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	/**
	 * Gets count of voters information.
	 *
	 * @return The countOfVotersInformation
	 */
	@JsonProperty("countOfVotersInformation")
	public BigInteger getCountOfVotersInformation() {
		return countOfVotersInformation;
	}

	/**
	 * Sets count of voters information.
	 *
	 * @param countOfVotersInformation The countOfVotersInformation
	 */
	@JsonProperty("countOfVotersInformation")
	public void setCountOfVotersInformation(BigInteger countOfVotersInformation) {
		this.countOfVotersInformation = countOfVotersInformation;
	}

	/**
	 * With count of voters information dataConfig election.
	 *
	 * @param countOfVotersInformation the count of voters information
	 * @return the dataConfig election
	 */
	public DCElection withCountOfVotersInformation(BigInteger countOfVotersInformation) {
		this.countOfVotersInformation = countOfVotersInformation;
		return this;
	}

	/**
	 * Gets number of seats.
	 *
	 * @return The numberOfSeats
	 */
	@JsonProperty("numberOfSeats")
	public BigInteger getNumberOfSeats() {
		return numberOfSeats;
	}

	/**
	 * Sets number of seats.
	 *
	 * @param numberOfSeats The numberOfSeats
	 */
	@JsonProperty("numberOfSeats")
	public void setNumberOfSeats(BigInteger numberOfSeats) {
		this.numberOfSeats = numberOfSeats;
	}

	/**
	 * With number of seats dataConfig election.
	 *
	 * @param numberOfSeats the number of seats
	 * @return the rcc contest
	 */
	public DCElection withNumberOfSeats(BigInteger numberOfSeats) {
		this.numberOfSeats = numberOfSeats;
		return this;
	}

	/**
	 * Gets lists.
	 *
	 * @return The lists
	 */
	@JsonProperty("lists")
	public List<DCList> getLists() {
		return lists;
	}

	/**
	 * Sets lists.
	 *
	 * @param lists The lists
	 */
	@JsonProperty("lists")
	public void setLists(List<DCList> lists) {
		this.lists = lists;
	}

	/**
	 * With lists dataConfig election.
	 *
	 * @param lists the lists
	 * @return the dataConfig election
	 */
	public DCElection withLists(List<DCList> lists) {
		this.lists = lists;
		return this;
	}

	/**
	 * @return
	 */
	public List<DCCandidate> getCandidates() {
		return candidates;
	}

	/**
	 * @param candidates
	 */
	public void setCandidates(List<DCCandidate> candidates) {
		this.candidates = candidates;
	}

	/**
	 * With candidates dataConfig election.
	 *
	 * @param candidates the candidates
	 * @return the dataConfig election
	 */
	public DCElection withCandidates(List<DCCandidate> candidates) {
		this.candidates = candidates;
		return this;
	}

	/**
	 * @return the writeIns
	 */
	public List<String> getWriteIns() {
		return writeIns;
	}

	/**
	 * @param writeIns the writeIns to set
	 */
	public void setWriteIns(List<String> writeIns) {
		this.writeIns = writeIns;
	}

	/**
	 * With writeIns dataConfig election.
	 *
	 * @param writeIns the writeIns
	 * @return the dataConfig election
	 */
	public DCElection withWriteIns(List<String> writeIns) {
		this.writeIns = writeIns;
		return this;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder().append(id).append(alias).append(countOfVotersInformation).append(numberOfSeats).append(lists).toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if (!(other instanceof DCElection)) {
			return false;
		}
		DCElection rhs = (DCElection) other;
		return new EqualsBuilder().append(id, rhs.id).append(alias, rhs.alias).append(countOfVotersInformation, rhs.countOfVotersInformation)
				.append(numberOfSeats, rhs.numberOfSeats).append(lists, rhs.lists).isEquals();
	}
}
