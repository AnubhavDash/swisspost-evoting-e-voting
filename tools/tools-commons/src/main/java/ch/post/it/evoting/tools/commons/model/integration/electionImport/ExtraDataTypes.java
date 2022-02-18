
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
@JsonPropertyOrder({ "questionType", "answerType", "listType", "candidateType" })
public class ExtraDataTypes implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -7354673198229561613L;

	@JsonProperty("questionType")
	private List<Type1> questionType = null;
	@JsonProperty("answerType")
	private List<Type1> answerType = null;
	@JsonProperty("listType")
	private List<Type1> listType = null;
	@JsonProperty("candidateType")
	private List<Type1> candidateType = null;
	@JsonIgnore
	private final Map<String, Object> additionalProperties = new HashMap<>();

	@JsonProperty("questionType")
	public List<Type1> getQuestionType() {
		return questionType;
	}

	@JsonProperty("questionType")
	public void setQuestionType(final List<Type1> question) {
		this.questionType = question;
	}

	@JsonProperty("answerType")
	public List<Type1> getAnswerType() {
		return answerType;
	}

	@JsonProperty("answerType")
	public void setAnswerType(final List<Type1> answer) {
		this.answerType = answer;
	}

	@JsonProperty("listType")
	public List<Type1> getListType() {
		return listType;
	}

	@JsonProperty("listType")
	public void setListType(final List<Type1> listType) {
		this.listType = listType;
	}

	@JsonProperty("candidateType")
	public List<Type1> getCandidateType() {
		return candidateType;
	}

	@JsonProperty("candidateType")
	public void setCandidateType(final List<Type1> candidateType) {
		this.candidateType = candidateType;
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
