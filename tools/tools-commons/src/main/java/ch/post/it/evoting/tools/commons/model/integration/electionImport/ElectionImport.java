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
@JsonPropertyOrder({ "electionEvents" })
public class ElectionImport implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 499855251274794793L;

	@JsonProperty("electionEvents")
	private List<ElectionEvent> electionEvents = new ArrayList<ElectionEvent>();

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	/**
	 * @return The electionEvents
	 */
	@JsonProperty("electionEvents")
	public List<ElectionEvent> getElectionEvents() {
		return electionEvents;
	}

	/**
	 * @param electionEvents The electionEvents
	 */
	@JsonProperty("electionEvents")
	public void setElectionEvents(List<ElectionEvent> electionEvents) {
		this.electionEvents = electionEvents;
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
