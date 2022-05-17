/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionImport;

import java.io.Serializable;
import java.util.ArrayList;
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
@JsonPropertyOrder({ "alias", "title", "description", "dateFrom", "dateTo", "gracePeriod", "timeZone", "ballots", "contests", "ballotBoxes",
		"votingCardSets", "electoralAuthorities", "translations" })
public class ElectionEvent implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 7599980274955461479L;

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

	@JsonProperty("ballots")
	private List<Ballot> ballots = new ArrayList<Ballot>();

	@JsonProperty("contests")
	private List<EIContest> contests = new ArrayList<EIContest>();

	@JsonProperty("ballotBoxes")
	private List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();

	@JsonProperty("votingCardSets")
	private List<VotingCardSet> votingCardSets = new ArrayList<VotingCardSet>();

	@JsonProperty("electoralAuthorities")
	private List<ElectoralAuthority_> electoralAuthorities = new ArrayList<ElectoralAuthority_>();

	@JsonProperty("translations")
	private List<Translation> translations = new ArrayList<Translation>();

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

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
	 * @return The ballots
	 */
	@JsonProperty("ballots")
	public List<Ballot> getBallots() {
		return ballots;
	}

	/**
	 * @param ballots The ballots
	 */
	@JsonProperty("ballots")
	public void setBallots(List<Ballot> ballots) {
		this.ballots = ballots;
	}

	/**
	 * @return The contests
	 */
	@JsonProperty("contests")
	public List<EIContest> getContests() {
		return contests;
	}

	/**
	 * @param contests The contests
	 */
	@JsonProperty("contests")
	public void setContests(List<EIContest> contests) {
		this.contests = contests;
	}

	/**
	 * @return The ballotBoxes
	 */
	@JsonProperty("ballotBoxes")
	public List<BallotBox> getBallotBoxes() {
		return ballotBoxes;
	}

	/**
	 * @param ballotBoxes The ballotBoxes
	 */
	@JsonProperty("ballotBoxes")
	public void setBallotBoxes(List<BallotBox> ballotBoxes) {
		this.ballotBoxes = ballotBoxes;
	}

	/**
	 * @return The votingCardSets
	 */
	@JsonProperty("votingCardSets")
	public List<VotingCardSet> getVotingCardSets() {
		return votingCardSets;
	}

	/**
	 * @param votingCardSets The votingCardSets
	 */
	@JsonProperty("votingCardSets")
	public void setVotingCardSets(List<VotingCardSet> votingCardSets) {
		this.votingCardSets = votingCardSets;
	}

	/**
	 * @return The electoralAuthorities
	 */
	@JsonProperty("electoralAuthorities")
	public List<ElectoralAuthority_> getElectoralAuthorities() {
		return electoralAuthorities;
	}

	/**
	 * @param electoralAuthorities The electoralAuthorities
	 */
	@JsonProperty("electoralAuthorities")
	public void setElectoralAuthorities(List<ElectoralAuthority_> electoralAuthorities) {
		this.electoralAuthorities = electoralAuthorities;
	}

	/**
	 * @return The translations
	 */
	@JsonProperty("translations")
	public List<Translation> getTranslations() {
		return translations;
	}

	/**
	 * @param translations The translations
	 */
	@JsonProperty("translations")
	public void setTranslations(List<Translation> translations) {
		this.translations = translations;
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
