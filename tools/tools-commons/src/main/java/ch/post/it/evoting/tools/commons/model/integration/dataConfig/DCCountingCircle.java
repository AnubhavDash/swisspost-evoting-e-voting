/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig;

import java.io.Serializable;
import java.util.List;

import javax.annotation.processing.Generated;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * The type dataConfig counting circle.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "id", "domainOfInfluences" })
public class DCCountingCircle implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 8534574668518042290L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("domainOfInfluence")
	private List<DCDomainOfInfluence> domainOfInfluence;

	/**
	 * No args constructor for use in serialization
	 */
	public DCCountingCircle() {
		//Do nothing
	}

	/**
	 * Instantiates a new dataConfig counting circle.
	 *
	 * @param id                the id
	 * @param domainOfInfluence the doi
	 */
	public DCCountingCircle(String id, List<DCDomainOfInfluence> domainOfInfluence) {
		this.id = id;
		this.domainOfInfluence = domainOfInfluence;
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
	 * With id dataConfig counting circle.
	 *
	 * @param id the id
	 * @return the dataConfig counting circle
	 */
	public DCCountingCircle withId(String id) {
		this.id = id;
		return this;
	}

	/**
	 * @return the domainOfInfluence
	 */
	public List<DCDomainOfInfluence> getDomainOfInfluence() {
		return domainOfInfluence;
	}

	/**
	 * @param domainOfInfluence the domainOfInfluence to set
	 */
	public void setDomainOfInfluence(List<DCDomainOfInfluence> domainOfInfluence) {
		this.domainOfInfluence = domainOfInfluence;
	}

	/**
	 * With doi dataConfig counting circle.
	 *
	 * @param doi the doi
	 * @return the dataConfig counting circle
	 */
	public DCCountingCircle withDomainOfInfluence(List<DCDomainOfInfluence> doi) {
		this.domainOfInfluence = doi;
		return this;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder().append(id).append(domainOfInfluence).toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if (!(other instanceof DCCountingCircle)) {
			return false;
		}
		DCCountingCircle rhs = (DCCountingCircle) other;
		return new EqualsBuilder().append(id, rhs.id).append(domainOfInfluence, rhs.domainOfInfluence).isEquals();
	}

}
