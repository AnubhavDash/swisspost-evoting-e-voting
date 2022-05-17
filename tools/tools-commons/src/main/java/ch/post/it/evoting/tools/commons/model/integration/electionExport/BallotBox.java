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
@JsonPropertyOrder({ "id", "defaultTitle", "defaultDescription", "alias", "dateFrom", "dateTo", "electionEvent", "ballot", "electoralAuthority" })
public class BallotBox implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -2469024062161622806L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("defaultTitle")
	private String defaultTitle;

	@JsonProperty("defaultDescription")
	private String defaultDescription;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("dateFrom")
	private String dateFrom;

	@JsonProperty("dateTo")
	private String dateTo;

	@JsonProperty("electionEvent")
	private ElectionEvent_ electionEvent;

	@JsonProperty("ballot")
	private Ballot_ ballot;

	@JsonProperty("electoralAuthority")
	private ElectoralAuthority electoralAuthority;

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

	public BallotBox withId(String id) {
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

	public BallotBox withDefaultTitle(String defaultTitle) {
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

	public BallotBox withDefaultDescription(String defaultDescription) {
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

	public BallotBox withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	/**
	 * @return The dateFrom
	 */
	@JsonProperty("dateFrom")
	public String getDateFrom() {
		return dateFrom;
	}

	/**
	 * @param dateFrom The dateFrom
	 */
	@JsonProperty("dateFrom")
	public void setDateFrom(String dateFrom) {
		this.dateFrom = dateFrom;
	}

	public BallotBox withDateFrom(String dateFrom) {
		this.dateFrom = dateFrom;
		return this;
	}

	/**
	 * @return The dateTo
	 */
	@JsonProperty("dateTo")
	public String getDateTo() {
		return dateTo;
	}

	/**
	 * @param dateTo The dateTo
	 */
	@JsonProperty("dateTo")
	public void setDateTo(String dateTo) {
		this.dateTo = dateTo;
	}

	public BallotBox withDateTo(String dateTo) {
		this.dateTo = dateTo;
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

	public BallotBox withElectionEvent(ElectionEvent_ electionEvent) {
		this.electionEvent = electionEvent;
		return this;
	}

	/**
	 * @return The ballot
	 */
	@JsonProperty("ballot")
	public Ballot_ getBallot() {
		return ballot;
	}

	/**
	 * @param ballot The ballot
	 */
	@JsonProperty("ballot")
	public void setBallot(Ballot_ ballot) {
		this.ballot = ballot;
	}

	public BallotBox withBallot(Ballot_ ballot) {
		this.ballot = ballot;
		return this;
	}

	/**
	 * @return The electoralAuthority
	 */
	@JsonProperty("electoralAuthority")
	public ElectoralAuthority getElectoralAuthority() {
		return electoralAuthority;
	}

	/**
	 * @param electoralAuthority The electoralAuthority
	 */
	@JsonProperty("electoralAuthority")
	public void setElectoralAuthority(ElectoralAuthority electoralAuthority) {
		this.electoralAuthority = electoralAuthority;
	}

	public BallotBox withElectoralAuthority(ElectoralAuthority electoralAuthority) {
		this.electoralAuthority = electoralAuthority;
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

	public BallotBox withAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
		return this;
	}

}
