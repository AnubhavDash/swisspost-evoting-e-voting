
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
@JsonPropertyOrder({ "entityId", "title", "alias", "description", "explanationText", "template", "fullBlank", "extraDataTypes", "attributes",
		"questions" })
public class EIContest implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -3113454122940560680L;

	@JsonProperty("entityId")
	private String entityId;
	@JsonProperty("title")
	private String title;
	@JsonProperty("alias")
	private String alias;
	@JsonProperty("description")
	private String description;
	@JsonProperty("explanationText")
	private String explanationText;
	@JsonProperty("template")
	private String template;
	@JsonProperty("fullBlank")
	private String fullBlank;
	@JsonProperty("extraDataTypes")
	private ExtraDataTypes extraDataTypes;
	@JsonProperty("attributes")
	private List<Attribute> attributes = null;
	@JsonProperty("questions")
	private List<Question> questions = null;
	@JsonIgnore
	private final Map<String, Object> additionalProperties = new HashMap<String, Object>();

	@JsonProperty("entityId")
	public String getEntityId() {
		return entityId;
	}

	@JsonProperty("entityId")
	public void setEntityId(final String entityId) {
		this.entityId = entityId;
	}

	@JsonProperty("title")
	public String getTitle() {
		return title;
	}

	@JsonProperty("title")
	public void setTitle(final String title) {
		this.title = title;
	}

	@JsonProperty("alias")
	public String getAlias() {
		return alias;
	}

	@JsonProperty("alias")
	public void setAlias(final String alias) {
		this.alias = alias;
	}

	@JsonProperty("description")
	public String getDescription() {
		return description;
	}

	@JsonProperty("description")
	public void setDescription(final String description) {
		this.description = description;
	}

	@JsonProperty("explanationText")
	public String getExplanationText() {
		return explanationText;
	}

	@JsonProperty("explanationText")
	public void setExplanationText(final String explanationText) {
		this.explanationText = explanationText;
	}

	@JsonProperty("template")
	public String getTemplate() {
		return template;
	}

	@JsonProperty("template")
	public void setTemplate(final String template) {
		this.template = template;
	}

	@JsonProperty("fullBlank")
	public String getFullBlank() {
		return fullBlank;
	}

	@JsonProperty("fullBlank")
	public void setFullBlank(final String fullBlank) {
		this.fullBlank = fullBlank;
	}

	@JsonProperty("extraDataTypes")
	public ExtraDataTypes getExtraDataTypes() {
		return extraDataTypes;
	}

	@JsonProperty("extraDataTypes")
	public void setExtraDataTypes(final ExtraDataTypes extraDataTypes) {
		this.extraDataTypes = extraDataTypes;
	}

	@JsonProperty("attributes")
	public List<Attribute> getAttributes() {
		return attributes;
	}

	@JsonProperty("attributes")
	public void setAttributes(final List<Attribute> attributes) {
		this.attributes = attributes;
	}

	@JsonProperty("questions")
	public List<Question> getQuestions() {
		return questions;
	}

	@JsonProperty("questions")
	public void setQuestions(final List<Question> questions) {
		this.questions = questions;
	}

	@JsonAnyGetter
	public Map<String, Object> getAdditionalProperties() {
		return this.additionalProperties;
	}

	@JsonAnySetter
	public void setAdditionalProperty(final String name, final Object value) {
		this.additionalProperties.put(name, value);
	}

}
