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
@JsonPropertyOrder({ "id", "defaultTitle", "defaultDescription", "alias", "dateFrom", "dateTo", "administrationAuthority" })
public class ElectionEvent implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 2236773688376623453L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("defaultTitle")
	private String defaultTitle;

	@JsonProperty("defaultDescription")
	private String defaultDescription;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("dateFrom")
	private String dateFrom;

	@JsonProperty("dateTo")
	private String dateTo;

	@JsonProperty("administrationAuthority")
	private AdministrationAuthority administrationAuthority;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	/**
	 * @return The id
	 */
	@JsonProperty("id")
	public String getId() {
		return id;
	}

	/**
	 * @param id The id
	 */
	@JsonProperty("id")
	public void setId(String id) {
		this.id = id;
	}

	public ElectionEvent withId(String id) {
		this.id = id;
		return this;
	}

	/**
	 * @return The defaultTitle
	 */
	@JsonProperty("defaultTitle")
	public String getDefaultTitle() {
		return defaultTitle;
	}

	/**
	 * @param defaultTitle The defaultTitle
	 */
	@JsonProperty("defaultTitle")
	public void setDefaultTitle(String defaultTitle) {
		this.defaultTitle = defaultTitle;
	}

	public ElectionEvent withDefaultTitle(String defaultTitle) {
		this.defaultTitle = defaultTitle;
		return this;
	}

	/**
	 * @return The defaultDescription
	 */
	@JsonProperty("defaultDescription")
	public String getDefaultDescription() {
		return defaultDescription;
	}

	/**
	 * @param defaultDescription The defaultDescription
	 */
	@JsonProperty("defaultDescription")
	public void setDefaultDescription(String defaultDescription) {
		this.defaultDescription = defaultDescription;
	}

	public ElectionEvent withDefaultDescription(String defaultDescription) {
		this.defaultDescription = defaultDescription;
		return this;
	}

	/**
	 * @return The alias
	 */
	@JsonProperty("alias")
	public String getAlias() {
		return alias;
	}

	/**
	 * @param alias The alias
	 */
	@JsonProperty("alias")
	public void setAlias(String alias) {
		this.alias = alias;
	}

	public ElectionEvent withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	/**
	 * @return The dateFrom
	 */
	@JsonProperty("dateFrom")
	public String getDateFrom() {
		return dateFrom;
	}

	/**
	 * @param dateFrom The dateFrom
	 */
	@JsonProperty("dateFrom")
	public void setDateFrom(String dateFrom) {
		this.dateFrom = dateFrom;
	}

	public ElectionEvent withDateFrom(String dateFrom) {
		this.dateFrom = dateFrom;
		return this;
	}

	/**
	 * @return The dateTo
	 */
	@JsonProperty("dateTo")
	public String getDateTo() {
		return dateTo;
	}

	/**
	 * @param dateTo The dateTo
	 */
	@JsonProperty("dateTo")
	public void setDateTo(String dateTo) {
		this.dateTo = dateTo;
	}

	public ElectionEvent withDateTo(String dateTo) {
		this.dateTo = dateTo;
		return this;
	}

	/**
	 * @return The administrationAuthority
	 */
	@JsonProperty("administrationAuthority")
	public AdministrationAuthority getAdministrationAuthority() {
		return administrationAuthority;
	}

	/**
	 * @param administrationAuthority The administrationAuthority
	 */
	@JsonProperty("administrationAuthority")
	public void setAdministrationAuthority(AdministrationAuthority administrationAuthority) {
		this.administrationAuthority = administrationAuthority;
	}

	public ElectionEvent withAdministrationAuthority(AdministrationAuthority administrationAuthority) {
		this.administrationAuthority = administrationAuthority;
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

	public ElectionEvent withAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
		return this;
	}

}
