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
@JsonPropertyOrder({ "id", "defaultTitle", "defaultDescription", "alias", "electionEvent", "contests" })
public class Ballot implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 3195812335543657258L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("defaultTitle")
	private String defaultTitle;

	@JsonProperty("defaultDescription")
	private String defaultDescription;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("electionEvent")
	private ElectionEvent_ electionEvent;

	@JsonProperty("contests")
	private List<Contest> contests = new ArrayList<Contest>();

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

	public Ballot withId(String id) {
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

	public Ballot withDefaultTitle(String defaultTitle) {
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

	public Ballot withDefaultDescription(String defaultDescription) {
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

	public Ballot withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	/**
	 * @return The electionEvent
	 */
	@JsonProperty("electionEvent")
	public ElectionEvent_ getElectionEvent() {
		return electionEvent;
	}

	/**
	 * @param electionEvent The electionEvent
	 */
	@JsonProperty("electionEvent")
	public void setElectionEvent(ElectionEvent_ electionEvent) {
		this.electionEvent = electionEvent;
	}

	public Ballot withElectionEvent(ElectionEvent_ electionEvent) {
		this.electionEvent = electionEvent;
		return this;
	}

	/**
	 * @return The contests
	 */
	@JsonProperty("contests")
	public List<Contest> getContests() {
		return contests;
	}

	/**
	 * @param contests The contests
	 */
	@JsonProperty("contests")
	public void setContests(List<Contest> contests) {
		this.contests = contests;
	}

	public Ballot withContests(List<Contest> contests) {
		this.contests = contests;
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

	public Ballot withAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
		return this;
	}

}
