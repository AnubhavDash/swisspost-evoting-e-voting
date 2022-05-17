/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.annotation.processing.Generated;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * The type dataConfig election event.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "id", "alias", "ballotBoxes" })
public class DCElectionEvent implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -6095925532574007031L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("ballotBoxes")
	private List<DCBallotBox> ballotBoxes = new ArrayList<>();

	/**
	 * No args constructor for use in serialization
	 */
	public DCElectionEvent() {
		//Do nothing
	}

	/**
	 * Instantiates a new dataConfig election event.
	 *
	 * @param id          the id
	 * @param alias       the alias
	 * @param ballotBoxes the ballot boxes
	 */
	public DCElectionEvent(String id, String alias, List<DCBallotBox> ballotBoxes) {
		this.id = id;
		this.alias = alias;
		this.ballotBoxes = ballotBoxes;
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
	 * With id dataConfig election event.
	 *
	 * @param id the id
	 * @return the dataConfig election event
	 */
	public DCElectionEvent withId(String id) {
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
	 * With alias dataConfig election event.
	 *
	 * @param alias the alias
	 * @return the dataConfig election event
	 */
	public DCElectionEvent withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	/**
	 * Gets ballot boxes.
	 *
	 * @return The      ballotBoxes
	 */
	@JsonProperty("ballotBoxes")
	public List<DCBallotBox> getBallotBoxes() {
		return ballotBoxes;
	}

	/**
	 * Sets ballot boxes.
	 *
	 * @param ballotBoxes The ballotBoxes
	 */
	@JsonProperty("ballotBoxes")
	public void setBallotBoxes(List<DCBallotBox> ballotBoxes) {
		this.ballotBoxes = ballotBoxes;
	}

	/**
	 * With ballot boxes dataConfig election event.
	 *
	 * @param ballotBoxes the ballot boxes
	 * @return the dataConfig election event
	 */
	public DCElectionEvent withBallotBoxes(List<DCBallotBox> ballotBoxes) {
		this.ballotBoxes = ballotBoxes;
		return this;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder().append(id).append(alias).append(ballotBoxes).toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if (!(other instanceof DCElectionEvent)) {
			return false;
		}
		DCElectionEvent rhs = (DCElectionEvent) other;
		return new EqualsBuilder().append(id, rhs.id).append(alias, rhs.alias).append(ballotBoxes, rhs.ballotBoxes).isEquals();
	}

	/**
	 * Get the DCBallotBox with alias ballotBoxAlias
	 *
	 * @param ballotBoxAlias the ballot box alias
	 * @return DCBallotBox ballot box by alias
	 */
	public DCBallotBox getBallotBoxByAlias(String ballotBoxAlias) {

		return getBallotBoxes().stream().filter(bb -> bb.getAlias().equals(ballotBoxAlias)).findFirst().get();
	}

	/**
	 * Get ballot box by id optional.
	 *
	 * @param targetId the target id
	 * @return the optional
	 */
	public Optional<DCBallotBox> getBallotBoxById(String targetId) {
		return this.ballotBoxes.stream().filter(bb -> bb.getId().equals(targetId)).findFirst();
	}
}
