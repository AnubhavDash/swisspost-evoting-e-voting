/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionExport;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.annotation.processing.Generated;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "id", "defaultTitle", "defaultDescription", "alias", "electionEvent", "template", "fullBlank", "options", "attributes",
		"questions" })
public class Contest implements Serializable {

	private static final long serialVersionUID = 1774454593178614754L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("defaultTitle")
	private String defaultTitle;

	@JsonProperty("defaultDescription")
	private String defaultDescription;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("electionEvent")
	private ElectionEvent_ electionEvent;

	@JsonProperty("template")
	private String template;

	@JsonProperty("fullBlank")
	private String fullBlank;

	@JsonProperty("options")
	private List<Option> options = new ArrayList<Option>();

	@JsonProperty("attributes")
	private List<Attribute> attributes = new ArrayList<Attribute>();

	@JsonProperty("questions")
	private List<Question> questions = new ArrayList<Question>();

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	@JsonProperty("id")
	public String getId() {
		return id;
	}

	@JsonProperty("id")
	public void setId(String id) {
		this.id = id;
	}

	public Contest withId(String id) {
		this.id = id;
		return this;
	}

	@JsonProperty("defaultTitle")
	public String getDefaultTitle() {
		return defaultTitle;
	}

	@JsonProperty("defaultTitle")
	public void setDefaultTitle(String defaultTitle) {
		this.defaultTitle = defaultTitle;
	}

	public Contest withDefaultTitle(String defaultTitle) {
		this.defaultTitle = defaultTitle;
		return this;
	}

	@JsonProperty("defaultDescription")
	public String getDefaultDescription() {
		return defaultDescription;
	}

	@JsonProperty("defaultDescription")
	public void setDefaultDescription(String defaultDescription) {
		this.defaultDescription = defaultDescription;
	}

	public Contest withDefaultDescription(String defaultDescription) {
		this.defaultDescription = defaultDescription;
		return this;
	}

	@JsonProperty("alias")
	public String getAlias() {
		return alias;
	}

	@JsonProperty("alias")
	public void setAlias(String alias) {
		this.alias = alias;
	}

	public Contest withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	@JsonProperty("electionEvent")
	public ElectionEvent_ getElectionEvent() {
		return electionEvent;
	}

	@JsonProperty("electionEvent")
	public void setElectionEvent(ElectionEvent_ electionEvent) {
		this.electionEvent = electionEvent;
	}

	public Contest withElectionEvent(ElectionEvent_ electionEvent) {
		this.electionEvent = electionEvent;
		return this;
	}

	@JsonProperty("template")
	public String getTemplate() {
		return template;
	}

	@JsonProperty("template")
	public void setTemplate(String template) {
		this.template = template;
	}

	public Contest withTemplate(String template) {
		this.template = template;
		return this;
	}

	@JsonProperty("fullBlank")
	public String getFullBlank() {
		return fullBlank;
	}

	@JsonProperty("fullBlank")
	public void setFullBlank(String fullBlank) {
		this.fullBlank = fullBlank;
	}

	public Contest withFullBlank(String fullBlank) {
		this.fullBlank = fullBlank;
		return this;
	}

	@JsonProperty("options")
	public List<Option> getOptions() {
		return options;
	}

	@JsonProperty("options")
	public void setOptions(List<Option> options) {
		this.options = options;
	}

	public Contest withOptions(List<Option> options) {
		this.options = options;
		return this;
	}

	@JsonProperty("attributes")
	public List<Attribute> getAttributes() {
		return attributes;
	}

	@JsonProperty("attributes")
	public void setAttributes(List<Attribute> attributes) {
		this.attributes = attributes;
	}

	public Contest withAttributes(List<Attribute> attributes) {
		this.attributes = attributes;
		return this;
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

	public Contest withAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
		return this;
	}

	public void preExtractAliases() {

		this.options.forEach(op -> {
			if (op.getAlias() == null) {
				op.setAlias(extractOptionAlias(op));
			}
		});

	}

	private String extractOptionAlias(Option op) {

		String alias = attributes.stream().filter(opAtt -> op.getAttribute().contains(opAtt.getId())).findFirst().get().getAlias();

		return alias;
	}

	public Optional<Attribute> getAttributeById(String targetId) {
		return this.attributes.stream().filter(oa -> oa.getId().equals(targetId)).findFirst();
	}

}
