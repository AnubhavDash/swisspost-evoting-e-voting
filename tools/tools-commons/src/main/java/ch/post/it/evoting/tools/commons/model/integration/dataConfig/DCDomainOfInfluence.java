/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig;

import java.io.Serializable;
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
 * The type dataConfig ballot box.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "id", "votes", "election" })
public class DCDomainOfInfluence implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 2753735123006891092L;

	@JsonProperty("id")
	private String id;

	private List<DCVote> votes = new ArrayList<>();

	private List<DCElection> elections = new ArrayList<>();

	/**
	 * No args constructor for use in serialization
	 */
	public DCDomainOfInfluence() {
		//DO nothing
	}

	/**
	 * Instantiates a new dataConfig ballot box.
	 *
	 * @param id the id
	 */
	public DCDomainOfInfluence(String id, List<DCVote> votes, List<DCElection> elections) {
		this.id = id;
		this.votes = votes;
		this.elections = elections;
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
	 * With id rcc ballot box.
	 *
	 * @param id the id
	 * @return the rcc ballot box
	 */
	public DCDomainOfInfluence withId(String id) {
		this.id = id;
		return this;
	}

	/**
	 * @return
	 */
	public List<DCVote> getVotes() {
		return votes;
	}

	/**
	 * @param votes
	 */
	public void setVotes(List<DCVote> votes) {
		this.votes = votes;
	}

	/**
	 * @param votes
	 */
	public void addVote(DCVote vote) {
		this.votes.add(vote);
	}

	/**
	 * @param votes
	 */
	public void addElection(DCElection contest) {
		this.elections.add(contest);
	}

	/**
	 * With votes dataConfig ballot box.
	 *
	 * @param votes the votes
	 * @return the rcc ballot box
	 */
	public DCDomainOfInfluence withVotes(List<DCVote> votes) {
		this.votes = votes;
		return this;
	}

	/**
	 * @return
	 */
	public List<DCElection> getElections() {
		return elections;
	}

	/**
	 * @param elections
	 */
	public void setElections(List<DCElection> elections) {
		this.elections = elections;
	}

	/**
	 * With elections dataConfig ballot box.
	 *
	 * @param elections the elections
	 * @return the dataConfig ballot box
	 */
	public DCDomainOfInfluence withElections(List<DCElection> elections) {
		this.elections = elections;
		return this;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder().append(id).append(votes).append(elections).toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if (!(other instanceof DCDomainOfInfluence)) {
			return false;
		}
		DCDomainOfInfluence rhs = (DCDomainOfInfluence) other;
		return new EqualsBuilder().append(id, rhs.id).append(votes, rhs.votes).append(elections, rhs.elections).isEquals();
	}
}
