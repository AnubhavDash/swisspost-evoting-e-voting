/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionExport;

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
@JsonPropertyOrder({ "id", "defaultTitle", "defaultDescription", "alias", "minimumThreshold", "administrationBoard" })
public class AdministrationAuthority_ implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -300091215751477664L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("defaultTitle")
	private String defaultTitle;

	@JsonProperty("defaultDescription")
	private String defaultDescription;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("minimumThreshold")
	private String minimumThreshold;

	@JsonProperty("administrationBoard")
	private List<String> administrationBoard = new ArrayList<String>();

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

	public AdministrationAuthority_ withId(String id) {
		this.id = id;
		return this;
	}

	/**
	 * @return The defaultTitle
	 */
	@JsonProperty("defaultTitle")
	public String getDefaultTitle() {
		return defaultTitle;
	}

	/**
	 * @param defaultTitle The defaultTitle
	 */
	@JsonProperty("defaultTitle")
	public void setDefaultTitle(String defaultTitle) {
		this.defaultTitle = defaultTitle;
	}

	public AdministrationAuthority_ withDefaultTitle(String defaultTitle) {
		this.defaultTitle = defaultTitle;
		return this;
	}

	/**
	 * @return The defaultDescription
	 */
	@JsonProperty("defaultDescription")
	public String getDefaultDescription() {
		return defaultDescription;
	}

	/**
	 * @param defaultDescription The defaultDescription
	 */
	@JsonProperty("defaultDescription")
	public void setDefaultDescription(String defaultDescription) {
		this.defaultDescription = defaultDescription;
	}

	public AdministrationAuthority_ withDefaultDescription(String defaultDescription) {
		this.defaultDescription = defaultDescription;
		return this;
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

	public AdministrationAuthority_ withAlias(String alias) {
		this.alias = alias;
		return this;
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

	public AdministrationAuthority_ withMinimumThreshold(String minimumThreshold) {
		this.minimumThreshold = minimumThreshold;
		return this;
	}

	/**
	 * @return The administrationBoard
	 */
	@JsonProperty("administrationBoard")
	public List<String> getAdministrationBoard() {
		return administrationBoard;
	}

	/**
	 * @param administrationBoard The administrationBoard
	 */
	@JsonProperty("administrationBoard")
	public void setAdministrationBoard(List<String> administrationBoard) {
		this.administrationBoard = administrationBoard;
	}

	public AdministrationAuthority_ withAdministrationBoard(List<String> administrationBoard) {
		this.administrationBoard = administrationBoard;
		return this;
	}

	@JsonAnyGetter
	public Map<String, Object> getAdditionalProperties() {
		return this.additionalProperties;
	}

	@JsonAnySetter
	public void setAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
	}

	public AdministrationAuthority_ withAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
		return this;
	}

}
