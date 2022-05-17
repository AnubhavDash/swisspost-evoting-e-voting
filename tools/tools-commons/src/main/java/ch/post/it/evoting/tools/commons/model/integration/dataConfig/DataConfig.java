/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig;

import java.io.Serializable;

import javax.annotation.processing.Generated;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * The type data config.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "electionEvent" })
public class DataConfig implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 192554032856829301L;

	@JsonProperty("electionEvent")
	private DCElectionEvent electionEvent;

	/**
	 * No args constructor for use in serialization
	 */
	public DataConfig() {
		//DO nothing
	}

	/**
	 * Instantiates a new data config.
	 *
	 * @param electionEvents the election event
	 */
	public DataConfig(DCElectionEvent electionEvent) {
		this.electionEvent = electionEvent;
	}

	/**
	 * Gets election event.
	 *
	 * @return The      electionEvent
	 */
	@JsonProperty("electionEvent")
	public DCElectionEvent getElectionEvent() {
		return electionEvent;
	}

	/**
	 * Sets election event.
	 *
	 * @param electionEvent The electionEvent
	 */
	@JsonProperty("electionEvent")
	public void setElectionEvent(DCElectionEvent electionEvent) {
		this.electionEvent = electionEvent;
	}

	/**
	 * With election events results counter config.
	 *
	 * @param electionEvent the election event
	 * @return the data config
	 */
	public DataConfig withElectionEvent(DCElectionEvent electionEvent) {
		this.electionEvent = electionEvent;
		return this;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder().append(electionEvent).toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if (!(other instanceof DataConfig)) {
			return false;
		}
		DataConfig rhs = (DataConfig) other;
		return new EqualsBuilder().append(electionEvent, rhs.electionEvent).isEquals();
	}
}
