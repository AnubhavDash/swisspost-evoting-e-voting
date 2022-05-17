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
@JsonPropertyOrder({ "questionText", "implicitBlankText", "answers" })
public class Question_ implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 8659631274507190690L;

	@JsonProperty("questionText")
	private String questionText;

	@JsonProperty("implicitBlankText")
	private String implicitBlankText;

	@JsonProperty("answers")
	private List<Answer_> answers;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	/**
	 * @return The questionText
	 */
	@JsonProperty("questionText")
	public String getQuestionText() {
		return questionText;
	}

	/**
	 * @param questionText The questionText
	 */
	@JsonProperty("questionText")
	public void setQuestionText(String questionText) {
		this.questionText = questionText;
	}

	/**
	 * @return The implicitBlankText
	 */
	@JsonProperty("implicitBlankText")
	public String getImplicitBlankText() {
		return implicitBlankText;
	}

	/**
	 * @param implicitBlankText The implicitBlankText
	 */
	@JsonProperty("implicitBlankText")
	public void setImplicitBlankText(String implicitBlankText) {
		this.implicitBlankText = implicitBlankText;
	}

	/**
	 * @return The answers
	 */
	@JsonProperty("answers")
	public List<Answer_> getAnswers() {
		return answers;
	}

	/**
	 * @param answers The answers
	 */
	@JsonProperty("answers")
	public void setAnswers(List<Answer_> answers) {
		this.answers = answers;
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
