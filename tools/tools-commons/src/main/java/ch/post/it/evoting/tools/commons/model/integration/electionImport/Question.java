
/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionImport;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({ "alias", "max", "min", "writeIn", "choices", "fusions", "accumulation", "blankText" })
public class Question implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 4826672944042523218L;

	@JsonProperty("alias")
	private String alias;
	@JsonProperty("max")
	private String max;
	@JsonProperty("min")
	private String min;
	@JsonProperty("writeIn")
	private String writeIn;
	@JsonProperty("choices")
	private List<String> choices = null;
	@JsonProperty("fusions")
	private List<List<String>> fusions = null;
	@JsonProperty("accumulation")
	private String accumulation;
	@JsonProperty("blankText")
	private String blankText;
	@JsonIgnore
	private final Map<String, Object> additionalProperties = new HashMap<String, Object>();

	@JsonIgnore
	private String blankAlias;
	@JsonIgnore
	private List<String> blankAliasCandidateList;

	/**
	 * @return the alias
	 */
	@JsonProperty("alias")
	public String getAlias() {
		return alias;
	}

	/**
	 * @param alias the alias to set
	 */
	@JsonProperty("alias")
	public void setAlias(final String alias) {
		this.alias = alias;
	}

	@JsonProperty("max")
	public String getMax() {
		return max;
	}

	@JsonProperty("max")
	public void setMax(final String max) {
		this.max = max;
	}

	@JsonProperty("min")
	public String getMin() {
		return min;
	}

	@JsonProperty("min")
	public void setMin(final String min) {
		this.min = min;
	}

	@JsonProperty("accumulation")
	public String getAccumulation() {
		return accumulation;
	}

	@JsonProperty("accumulation")
	public void setAccumulation(final String accumulation) {
		this.accumulation = accumulation;
	}

	@JsonProperty("writeIn")
	public String getWriteIn() {
		return writeIn;
	}

	@JsonProperty("writeIn")
	public void setWriteIn(final String writeIn) {
		this.writeIn = writeIn;
	}

	/**
	 * @return the fusions
	 */
	@JsonProperty("fusions")
	public List<List<String>> getFusions() {
		return fusions;
	}

	/**
	 * @param fusions the fusions to set
	 */
	@JsonProperty("fusions")
	public void setFusions(final List<List<String>> fusions) {
		this.fusions = fusions;
	}

	@JsonProperty("blankText")
	public String getBlankText() {
		return blankText;
	}

	@JsonProperty("blankText")
	public void setBlankText(final String blankText) {
		this.blankText = blankText;
	}

	@JsonProperty("choices")
	public List<String> getChoices() {
		return choices;
	}

	@JsonProperty("choices")
	public void setChoices(final List<String> choices) {
		this.choices = choices;
	}

	@JsonAnyGetter
	public Map<String, Object> getAdditionalProperties() {
		return this.additionalProperties;
	}

	@JsonAnySetter
	public void setAdditionalProperty(final String name, final Object value) {
		this.additionalProperties.put(name, value);
	}

	/**
	 * @return the blankAlias
	 */
	public String getBlankAlias() {
		return blankAlias;
	}

	/**
	 * @param blankAlias the blankAlias to set
	 */
	public void setBlankAlias(final String blankAlias) {
		this.blankAlias = blankAlias;
	}

	/**
	 * @return the blankAliasCandidateList
	 */
	public List<String> getBlankAliasCandidateList() {
		return blankAliasCandidateList;
	}

	/**
	 * @param blankAliasCandidateList the blankAliasCandidateList to set
	 */
	public void setBlankAliasCandidateList(final List<String> blankAliasCandidateList) {
		this.blankAliasCandidateList = blankAliasCandidateList;
	}

}
