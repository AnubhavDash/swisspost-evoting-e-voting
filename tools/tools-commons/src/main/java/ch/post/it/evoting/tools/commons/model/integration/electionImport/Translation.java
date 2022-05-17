/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionImport;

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
@JsonPropertyOrder({ "entityId", "locale", "texts" })
public class Translation implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -2102322464222344298L;

	@JsonProperty("entityId")
	private String entityId;

	@JsonProperty("locale")
	private String locale;

	@JsonProperty("texts")
	private Texts texts;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	/**
	 * @return The entityId
	 */
	@JsonProperty("entityId")
	public String getEntityId() {
		return entityId;
	}

	/**
	 * @param entityId The entityId
	 */
	@JsonProperty("entityId")
	public void setEntityId(String entityId) {
		this.entityId = entityId;
	}

	/**
	 * @return The locale
	 */
	@JsonProperty("locale")
	public String getLocale() {
		return locale;
	}

	/**
	 * @param locale The locale
	 */
	@JsonProperty("locale")
	public void setLocale(String locale) {
		this.locale = locale;
	}

	/**
	 * @return The texts
	 */
	@JsonProperty("texts")
	public Texts getTexts() {
		return texts;
	}

	/**
	 * @param texts The texts
	 */
	@JsonProperty("texts")
	public void setTexts(Texts texts) {
		this.texts = texts;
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
