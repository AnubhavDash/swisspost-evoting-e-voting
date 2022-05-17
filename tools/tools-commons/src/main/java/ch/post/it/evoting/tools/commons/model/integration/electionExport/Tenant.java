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
@JsonPropertyOrder({ "tenantId", "tenantDefaultName" })
public class Tenant implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 5688741977078775654L;

	@JsonProperty("tenantId")
	private String tenantId;

	@JsonProperty("tenantDefaultName")
	private String tenantDefaultName;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	/**
	 * @return The tenantId
	 */
	@JsonProperty("tenantId")
	public String getTenantId() {
		return tenantId;
	}

	/**
	 * @param tenantId The tenantId
	 */
	@JsonProperty("tenantId")
	public void setTenantId(String tenantId) {
		this.tenantId = tenantId;
	}

	public Tenant withTenantId(String tenantId) {
		this.tenantId = tenantId;
		return this;
	}

	/**
	 * @return The tenantDefaultName
	 */
	@JsonProperty("tenantDefaultName")
	public String getTenantDefaultName() {
		return tenantDefaultName;
	}

	/**
	 * @param tenantDefaultName The tenantDefaultName
	 */
	@JsonProperty("tenantDefaultName")
	public void setTenantDefaultName(String tenantDefaultName) {
		this.tenantDefaultName = tenantDefaultName;
	}

	public Tenant withTenantDefaultName(String tenantDefaultName) {
		this.tenantDefaultName = tenantDefaultName;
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

	public Tenant withAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
		return this;
	}

}
