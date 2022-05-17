/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionImport;

import java.io.Serializable;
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
@JsonPropertyOrder({ "title", "description", "explanationText", "template", "extraDataTypes", "attributes", "questions" })
public class Texts implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 6460637256216975962L;

	@JsonProperty("title")
	private String title;

	@JsonProperty("description")
	private String description;

	@JsonProperty("explanationText")
	private String explanationText;

	@JsonProperty("template")
	private String template;

	@JsonProperty("extraDataTypes")
	private ExtraDataTypes extraDataTypes;

	@JsonProperty("attributes")
	private List<Attribute> attributes = null;

	@JsonProperty("questions")
	private List<Question> questions = null;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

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
	 * @return The explanationText
	 */
	@JsonProperty("explanationText")
	public String getExplanationText() {
		return explanationText;
	}

	/**
	 * @param explanationText The explanationText
	 */
	@JsonProperty("explanationText")
	public void setExplanationText(String explanationText) {
		this.explanationText = explanationText;
	}

	/**
	 * @return the template
	 */
	@JsonProperty("template")
	public String getTemplate() {
		return template;
	}

	/**
	 * @param template the template to set
	 */
	@JsonProperty("template")
	public void setTemplate(String template) {
		this.template = template;
	}

	/**
	 * @return the extraDataTypes
	 */
	@JsonProperty("extraDataTypes")
	public ExtraDataTypes getExtraDataTypes() {
		return extraDataTypes;
	}

	/**
	 * @param extraDataTypes the extraDataTypes to set
	 */
	@JsonProperty("extraDataTypes")
	public void setExtraDataTypes(ExtraDataTypes extraDataTypes) {
		this.extraDataTypes = extraDataTypes;
	}

	/**
	 * @return the attributes
	 */
	@JsonProperty("attributes")
	public List<Attribute> getAttributes() {
		return attributes;
	}

	/**
	 * @param attributes the attributes to set
	 */
	@JsonProperty("attributes")
	public void setAttributes(List<Attribute> attributes) {
		this.attributes = attributes;
	}

	/**
	 * @return the questions
	 */
	@JsonProperty("questions")
	public List<Question> getQuestions() {
		return questions;
	}

	/**
	 * @param questions the questions to set
	 */
	@JsonProperty("questions")
	public void setQuestions(List<Question> questions) {
		this.questions = questions;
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
