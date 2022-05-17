/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionExport;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.processing.Generated;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "id", "max", "min", "accumulation", "writeIn", "fusions", "blankAttribute", "writeInAttribute", "attribute" })
public class Question implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 6953361627982536695L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("max")
	private String max;

	@JsonProperty("min")
	private String min;

	@JsonProperty("accumulation")
	private String accumulation;

	@JsonProperty("writeIn")
	private String writeIn;

	@JsonProperty("fusions")
	private List<List<String>> fusions = new ArrayList<List<String>>();

	@JsonProperty("blankAttribute")
	private String blankAttribute;

	@JsonProperty("writeInAttribute")
	private String writeInAttribute;

	@JsonProperty("attribute")
	private String attribute;

	/**
	 * @return the id
	 */
	@JsonProperty("id")
	public String getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	@JsonProperty("id")
	public void setId(String id) {
		this.id = id;
	}

	/**
	 * @return the max
	 */
	@JsonProperty("max")
	public String getMax() {
		return max;
	}

	/**
	 * @param max the max to set
	 */
	@JsonProperty("max")
	public void setMax(String max) {
		this.max = max;
	}

	/**
	 * @return the min
	 */
	@JsonProperty("min")
	public String getMin() {
		return min;
	}

	/**
	 * @param min the min to set
	 */
	@JsonProperty("min")
	public void setMin(String min) {
		this.min = min;
	}

	/**
	 * @return the accumulation
	 */
	@JsonProperty("accumulation")
	public String getAccumulation() {
		return accumulation;
	}

	/**
	 * @param accumulation the accumulation to set
	 */
	@JsonProperty("accumulation")
	public void setAccumulation(String accumulation) {
		this.accumulation = accumulation;
	}

	/**
	 * @return the writeIn
	 */
	@JsonProperty("writeIn")
	public String getWriteIn() {
		return writeIn;
	}

	/**
	 * @param writeIn the writeIn to set
	 */
	@JsonProperty("writeIn")
	public void setWriteIn(String writeIn) {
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
	public void setFusions(List<List<String>> fusions) {
		this.fusions = fusions;
	}

	/**
	 * @return the blankAttribute
	 */
	@JsonProperty("blankAttribute")
	public String getBlankAttribute() {
		return blankAttribute;
	}

	/**
	 * @param blankAttribute the blankAttribute to set
	 */
	@JsonProperty("blankAttribute")
	public void setBlankAttribute(String blankAttribute) {
		this.blankAttribute = blankAttribute;
	}

	/**
	 * @return the writeInAttribute
	 */
	@JsonProperty("writeInAttribute")
	public String getWriteInAttribute() {
		return writeInAttribute;
	}

	/**
	 * @param writeInAttribute the writeInAttribute to set
	 */
	@JsonProperty("writeInAttribute")
	public void setWriteInAttribute(String writeInAttribute) {
		this.writeInAttribute = writeInAttribute;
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

}
