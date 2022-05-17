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
@JsonPropertyOrder({ "id", "correctness", "alias", "related" })
public class Attribute implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 1247607933503841750L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("correctness")
	private boolean correctness;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("related")
	private List<String> related = new ArrayList<String>();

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

	public Attribute withId(String id) {
		this.id = id;
		return this;
	}

	/**
	 * @return The correctness
	 */
	@JsonProperty("correctness")
	public boolean isCorrectness() {
		return correctness;
	}

	/**
	 * @param correctness The correctness
	 */
	@JsonProperty("correctness")
	public void setCorrectness(boolean correctness) {
		this.correctness = correctness;
	}

	public Attribute withCorrectness(boolean correctness) {
		this.correctness = correctness;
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

	public Attribute withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	/**
	 * @return the related
	 */
	@JsonProperty("related")
	public List<String> getRelated() {
		return related;
	}

	/**
	 * @param related the related to set
	 */
	@JsonProperty("related")
	public void setRelated(List<String> related) {
		this.related = related;
	}

	@JsonAnyGetter
	public Map<String, Object> getAdditionalProperties() {
		return this.additionalProperties;
	}

	@JsonAnySetter
	public void setAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
	}

	public Attribute withAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
		return this;
	}

}
