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
@JsonPropertyOrder({ "id", "defaultTitle", "defaultDescription", "alias", "numberOfVotingCardsToGenerate", "electionEvent", "ballotBox" })
public class VotingCardSet implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -7739950394842012076L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("defaultTitle")
	private String defaultTitle;

	@JsonProperty("defaultDescription")
	private String defaultDescription;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("numberOfVotingCardsToGenerate")
	private int numberOfVotingCardsToGenerate;

	@JsonProperty("electionEvent")
	private ElectionEvent_ electionEvent;

	@JsonProperty("ballotBox")
	private BallotBox_ ballotBox;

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

	public VotingCardSet withId(String id) {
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

	public VotingCardSet withDefaultTitle(String defaultTitle) {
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

	public VotingCardSet withDefaultDescription(String defaultDescription) {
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

	public VotingCardSet withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	/**
	 * @return The numberOfVotingCardsToGenerate
	 */
	@JsonProperty("numberOfVotingCardsToGenerate")
	public int getNumberOfVotingCardsToGenerate() {
		return numberOfVotingCardsToGenerate;
	}

	/**
	 * @param numberOfVotingCardsToGenerate The numberOfVotingCardsToGenerate
	 */
	@JsonProperty("numberOfVotingCardsToGenerate")
	public void setNumberOfVotingCardsToGenerate(int numberOfVotingCardsToGenerate) {
		this.numberOfVotingCardsToGenerate = numberOfVotingCardsToGenerate;
	}

	public VotingCardSet withNumberOfVotingCardsToGenerate(int numberOfVotingCardsToGenerate) {
		this.numberOfVotingCardsToGenerate = numberOfVotingCardsToGenerate;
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

	public VotingCardSet withElectionEvent(ElectionEvent_ electionEvent) {
		this.electionEvent = electionEvent;
		return this;
	}

	/**
	 * @return The ballotBox
	 */
	@JsonProperty("ballotBox")
	public BallotBox_ getBallotBox() {
		return ballotBox;
	}

	/**
	 * @param ballotBox The ballotBox
	 */
	@JsonProperty("ballotBox")
	public void setBallotBox(BallotBox_ ballotBox) {
		this.ballotBox = ballotBox;
	}

	public VotingCardSet withBallotBox(BallotBox_ ballotBox) {
		this.ballotBox = ballotBox;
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

	public VotingCardSet withAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
		return this;
	}

}
