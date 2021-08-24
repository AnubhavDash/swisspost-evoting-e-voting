
/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionImport;

import java.io.Serializable;
import java.math.BigInteger;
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
@JsonPropertyOrder({ "alias", "extraDataType", "extraDataValues", "children" })
public class Attribute implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -7489827776921167634L;

	@JsonProperty("alias")
	private String alias;
	@JsonProperty("extraDataType")
	private String extraDataType;
	@JsonProperty("extraDataValues")
	private List<ExtraDataValues> extraDataValues = null;
	@JsonProperty("children")
	private List<Attribute> children = null;
	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<>();
	@JsonIgnore
	private String questionReferenced;
	@JsonIgnore
	private BigInteger answerType;
	@JsonIgnore
	private String blankText;
	@JsonIgnore
	private String candidateId;

	@JsonProperty("alias")
	public String getAlias() {
		return alias;
	}

	@JsonProperty("alias")
	public void setAlias(String alias) {
		this.alias = alias;
	}

	@JsonProperty("extraDataType")
	public String getExtraDataType() {
		return extraDataType;
	}

	@JsonProperty("extraDataType")
	public void setExtraDataType(String extraDataType) {
		this.extraDataType = extraDataType;
	}

	@JsonProperty("extraDataValues")
	public List<ExtraDataValues> getExtraDataValues() {
		return extraDataValues;
	}

	@JsonProperty("extraDataValues")
	public void setExtraDataValues(List<ExtraDataValues> extraDataValues) {
		this.extraDataValues = extraDataValues;
	}

	@JsonProperty("children")
	public List<Attribute> getChildren() {
		return children;
	}

	@JsonProperty("children")
	public void setChildren(List<Attribute> children) {
		this.children = children;
	}

	@JsonAnyGetter
	public Map<String, Object> getAdditionalProperties() {
		return this.additionalProperties;
	}

	@JsonAnySetter
	public void setAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
	}

	public String getQuestionReferenced() {
		return questionReferenced;
	}

	public void setQuestionReferenced(String questionReferenced) {
		this.questionReferenced = questionReferenced;
	}

	public BigInteger getAnswerType() {
		return answerType;
	}

	public void setAnswerType(BigInteger answerType) {
		this.answerType = answerType;
	}

	/**
	 * @return the candidateId
	 */
	public String getCandidateId() {
		return candidateId;
	}

	/**
	 * @param candidateId the candidateId to set
	 */
	public void setCandidateId(String candidateId) {
		this.candidateId = candidateId;
	}

}
