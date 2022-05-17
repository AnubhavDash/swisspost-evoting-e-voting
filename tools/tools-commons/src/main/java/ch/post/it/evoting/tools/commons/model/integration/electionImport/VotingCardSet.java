/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionImport;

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
@JsonPropertyOrder({ "entityId", "alias", "title", "description", "numberOfVotingCardsToGenerate", "ballotBox" })
public class VotingCardSet implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -3898488980416768177L;

	@JsonProperty("entityId")
	private String entityId;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("title")
	private String title;

	@JsonProperty("description")
	private String description;

	@JsonProperty("numberOfVotingCardsToGenerate")
	private int numberOfVotingCardsToGenerate;

	@JsonProperty("ballotBox")
	private BallotBox_ ballotBox;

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

	@JsonAnyGetter
	public Map<String, Object> getAdditionalProperties() {
		return this.additionalProperties;
	}

	@JsonAnySetter
	public void setAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
	}

}
