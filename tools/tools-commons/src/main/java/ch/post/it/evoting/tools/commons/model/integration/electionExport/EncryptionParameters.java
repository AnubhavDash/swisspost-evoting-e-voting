/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionExport;

import java.io.Serializable;
import java.util.HashMap;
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
@JsonPropertyOrder({ "p", "q", "g" })
public class EncryptionParameters implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 3291099643439658737L;

	@JsonProperty("p")
	private String p;

	@JsonProperty("q")
	private String q;

	@JsonProperty("g")
	private String g;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	/**
	 * @return The p
	 */
	@JsonProperty("p")
	public String getP() {
		return p;
	}

	/**
	 * @param p The p
	 */
	@JsonProperty("p")
	public void setP(String p) {
		this.p = p;
	}

	public EncryptionParameters withP(String p) {
		this.p = p;
		return this;
	}

	/**
	 * @return The q
	 */
	@JsonProperty("q")
	public String getQ() {
		return q;
	}

	/**
	 * @param q The q
	 */
	@JsonProperty("q")
	public void setQ(String q) {
		this.q = q;
	}

	public EncryptionParameters withQ(String q) {
		this.q = q;
		return this;
	}

	/**
	 * @return The g
	 */
	@JsonProperty("g")
	public String getG() {
		return g;
	}

	/**
	 * @param g The g
	 */
	@JsonProperty("g")
	public void setG(String g) {
		this.g = g;
	}

	public EncryptionParameters withG(String g) {
		this.g = g;
		return this;
	}

	@JsonAnyGetter
	public Map<String, Object> getAdditionalProperties() {
		return this.additionalProperties;
	}

	@JsonAnySetter
	public void setAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
	}

	public EncryptionParameters withAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
		return this;
	}

}
