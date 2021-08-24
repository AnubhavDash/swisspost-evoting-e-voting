
/*
 * (c) Copyright 2021 Swiss Post Ltd.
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
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	@JsonProperty("entityId")
	public String getEntityId() {
		return entityId;
	}

	@JsonProperty("entityId")
	public void setEntityId(String entityId) {
		this.entityId = entityId;
	}

	@JsonProperty("title")
	public String getTitle() {
		return title;
	}

	@JsonProperty("title")
	public void setTitle(String title) {
		this.title = title;
	}

	@JsonProperty("alias")
	public String getAlias() {
		return alias;
	}

	@JsonProperty("alias")
	public void setAlias(String alias) {
		this.alias = alias;
	}

	@JsonProperty("description")
	public String getDescription() {
		return description;
	}

	@JsonProperty("description")
	public void setDescription(String description) {
		this.description = description;
	}

	@JsonProperty("explanationText")
	public String getExplanationText() {
		return explanationText;
	}

	@JsonProperty("explanationText")
	public void setExplanationText(String explanationText) {
		this.explanationText = explanationText;
	}

	@JsonProperty("template")
	public String getTemplate() {
		return template;
	}

	@JsonProperty("template")
	public void setTemplate(String template) {
		this.template = template;
	}

	@JsonProperty("fullBlank")
	public String getFullBlank() {
		return fullBlank;
	}

	@JsonProperty("fullBlank")
	public void setFullBlank(String fullBlank) {
		this.fullBlank = fullBlank;
	}

	@JsonProperty("extraDataTypes")
	public ExtraDataTypes getExtraDataTypes() {
		return extraDataTypes;
	}

	@JsonProperty("extraDataTypes")
	public void setExtraDataTypes(ExtraDataTypes extraDataTypes) {
		this.extraDataTypes = extraDataTypes;
	}

	@JsonProperty("attributes")
	public List<Attribute> getAttributes() {
		return attributes;
	}

	@JsonProperty("attributes")
	public void setAttributes(List<Attribute> attributes) {
		this.attributes = attributes;
	}

	@JsonProperty("questions")
	public List<Question> getQuestions() {
		return questions;
	}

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
