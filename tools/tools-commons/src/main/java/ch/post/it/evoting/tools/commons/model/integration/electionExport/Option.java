/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionExport;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.processing.Generated;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "id", "defaultText", "alias", "representation", "attribute" })
public class Option implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -218960116578976775L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("representation")
	private String representation;

	@JsonProperty("attribute")
	private String attribute;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	/**
	 * @return The id
	 */
	@JsonProperty("id")
	public String getId() {
		return id;
	}

	/**
	 * @param id The id
	 */
	@JsonProperty("id")
	public void setId(String id) {
		this.id = id;
	}

	/**
	 * @return The alias
	 */
	@JsonProperty("alias")
	public String getAlias() {
		return alias;
	}

	/**
	 * @param alias The alias
	 */
	@JsonProperty("alias")
	public void setAlias(String alias) {
		this.alias = alias;
	}

	/**
	 * @return The representation
	 */
	@JsonProperty("representation")
	public String getRepresentation() {
		return representation;
	}

	/**
	 * @param representation The representation
	 */
	@JsonProperty("representation")
	public void setRepresentation(String representation) {
		this.representation = representation;
	}

	/**
	 * @return the attribute
	 */
	@JsonProperty("attribute")
	public String getAttribute() {
		return attribute;
	}

	/**
	 * @param attribute the attribute to set
	 */
	@JsonProperty("attribute")
	public void setAttribute(String attribute) {
		this.attribute = attribute;
	}

	@JsonAnyGetter
	public Map<String, Object> getAdditionalProperties() {
		return this.additionalProperties;
	}

	@JsonAnySetter
	public void setAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
	}

}
