/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionImport;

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
@JsonPropertyOrder({ "entityId", "alias", "title", "description", "dateFrom", "dateTo", "gracePeriod", "timeZone", "ballot", "electoralAuthority",
		"test" })
public class BallotBox implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 3037700986565801163L;

	@JsonProperty("entityId")
	private String entityId;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("title")
	private String title;

	@JsonProperty("description")
	private String description;

	@JsonProperty("dateFrom")
	private String dateFrom;

	@JsonProperty("dateTo")
	private String dateTo;

	@JsonProperty("timeZone")
	private String timeZone;

	@JsonProperty("gracePeriod")
	private int gracePeriod;

	@JsonProperty("ballot")
	private Ballot_ ballot;

	@JsonProperty("electoralAuthority")
	private ElectoralAuthority electoralAuthority;

	@JsonProperty("test")
	private boolean test;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	private List<BallotBoxCCWrapper> countingCirclesList = new ArrayList<>();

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

	/**
	 * @return The title
	 */
	@JsonProperty("title")
	public String getTitle() {
		return title;
	}

	/**
	 * @param title The title
	 */
	@JsonProperty("title")
	public void setTitle(String title) {
		this.title = title;
	}

	/**
	 * @return The description
	 */
	@JsonProperty("description")
	public String getDescription() {
		return description;
	}

	/**
	 * @param description The description
	 */
	@JsonProperty("description")
	public void setDescription(String description) {
		this.description = description;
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

	/**
	 * @return The timeZone
	 */
	@JsonProperty("timeZone")
	public String getTimeZone() {
		return timeZone;
	}

	/**
	 * @param timeZone The timeZone
	 */
	@JsonProperty("timeZone")
	public void setTimeZone(String timeZone) {
		this.timeZone = timeZone;
	}

	/**
	 * @return The gracePeriod
	 */
	@JsonProperty("gracePeriod")
	public int getGracePeriod() {
		return gracePeriod;
	}

	/**
	 * @param gracePeriod The gracePeriod
	 */
	@JsonProperty("gracePeriod")
	public void setGracePeriod(int gracePeriod) {
		this.gracePeriod = gracePeriod;
	}

	/**
	 * @return The ballot
	 */
	@JsonProperty("ballot")
	public Ballot_ getBallot() {
		return ballot;
	}

	/**
	 * @param ballot The ballot
	 */
	@JsonProperty("ballot")
	public void setBallot(Ballot_ ballot) {
		this.ballot = ballot;
	}

	/**
	 * @return The electoralAuthority
	 */
	@JsonProperty("electoralAuthority")
	public ElectoralAuthority getElectoralAuthority() {
		return electoralAuthority;
	}

	/**
	 * @param electoralAuthority The electoralAuthority
	 */
	@JsonProperty("electoralAuthority")
	public void setElectoralAuthority(ElectoralAuthority electoralAuthority) {
		this.electoralAuthority = electoralAuthority;
	}

	/**
	 * @return the test
	 */
	@JsonProperty("test")
	public boolean isTest() {
		return test;
	}

	/**
	 * @param test the test to set
	 */
	@JsonProperty("test")
	public void setTest(boolean test) {
		this.test = test;
	}

	@JsonAnyGetter
	public Map<String, Object> getAdditionalProperties() {
		return this.additionalProperties;
	}

	@JsonAnySetter
	public void setAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
	}

	@JsonIgnore
	public List<BallotBoxCCWrapper> getCountingCirclesList() {
		return countingCirclesList;
	}

	@JsonIgnore
	public void setCountingCirclesList(List<BallotBoxCCWrapper> countingCirclesList) {
		this.countingCirclesList = countingCirclesList;
	}

	@JsonIgnore
	public void addToCountingCirclesList(BallotBoxCCWrapper countingCircle) {

		if (countingCircle == null || countingCircle.getContestsList() == null) {
			return;
		}

		Optional<BallotBoxCCWrapper> opBallotBoxCCWrapper = this.countingCirclesList.stream()
				.filter(cc -> cc.getCountingCircleId().equals(countingCircle.getCountingCircleId())).findFirst();
		if (opBallotBoxCCWrapper.isPresent()) {
			opBallotBoxCCWrapper.get().insertContests(countingCircle.getContestsList());
			this.countingCirclesList.add(countingCircle);
		}
	}
}
