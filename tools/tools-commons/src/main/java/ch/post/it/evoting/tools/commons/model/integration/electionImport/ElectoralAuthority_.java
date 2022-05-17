/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionImport;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
@JsonPropertyOrder({ "entityId", "alias", "title", "description", "minimumThreshold", "electoralBoard" })
public class ElectoralAuthority_ implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 6950404404961907482L;

	@JsonProperty("entityId")
	private String entityId;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("title")
	private String title;

	@JsonProperty("description")
	private String description;

	@JsonProperty("minimumThreshold")
	private String minimumThreshold;

	@JsonProperty("electoralBoard")
	private List<String> electoralBoard = new ArrayList<String>();

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	/**
	 * @return The entityId
	 */
	@JsonProperty("entityId")
	public String getEntityId() {
		return entityId;
	}

	/**
	 * @param entityId The entityId
	 */
	@JsonProperty("entityId")
	public void setEntityId(String entityId) {
		this.entityId = entityId;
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
	 * @return The title
	 */
	@JsonProperty("title")
	public String getTitle() {
		return title;
	}

	/**
	 * @param title The title
	 */
	@JsonProperty("title")
	public void setTitle(String title) {
		this.title = title;
	}

	/**
	 * @return The description
	 */
	@JsonProperty("description")
	public String getDescription() {
		return description;
	}

	/**
	 * @param description The description
	 */
	@JsonProperty("description")
	public void setDescription(String description) {
		this.description = description;
	}

	/**
	 * @return The minimumThreshold
	 */
	@JsonProperty("minimumThreshold")
	public String getMinimumThreshold() {
		return minimumThreshold;
	}

	/**
	 * @param minimumThreshold The minimumThreshold
	 */
	@JsonProperty("minimumThreshold")
	public void setMinimumThreshold(String minimumThreshold) {
		this.minimumThreshold = minimumThreshold;
	}

	/**
	 * @return The electoralBoard
	 */
	@JsonProperty("electoralBoard")
	public List<String> getElectoralBoard() {
		return electoralBoard;
	}

	/**
	 * @param electoralBoard The electoralBoard
	 */
	@JsonProperty("electoralBoard")
	public void setElectoralBoard(List<String> electoralBoard) {
		this.electoralBoard = electoralBoard;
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
