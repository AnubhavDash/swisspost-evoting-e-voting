/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionExport;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.annotation.processing.Generated;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "resourceType", "tenant", "electionEvents", "settings", "ballots", "ballotBoxes", "votingCardSets", "electoralAuthorities",
		"administrationAuthorities", "translations" })
public class ElectionExport implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -1593174534295941819L;

	@JsonProperty("resourceType")
	private String resourceType;

	@JsonProperty("tenant")
	private Tenant tenant;

	@JsonProperty("electionEvents")
	private List<ElectionEvent> electionEvents = new ArrayList<ElectionEvent>();

	@JsonProperty("settings")
	private List<Setting> settings = new ArrayList<Setting>();

	@JsonProperty("ballots")
	private List<Ballot> ballots = new ArrayList<Ballot>();

	@JsonProperty("ballotBoxes")
	private List<BallotBox> ballotBoxes = new ArrayList<BallotBox>();

	@JsonProperty("votingCardSets")
	private List<VotingCardSet> votingCardSets = new ArrayList<VotingCardSet>();

	@JsonProperty("electoralAuthorities")
	private List<ElectoralAuthority_> electoralAuthorities = new ArrayList<ElectoralAuthority_>();

	@JsonProperty("administrationAuthorities")
	private List<AdministrationAuthority_> administrationAuthorities = new ArrayList<AdministrationAuthority_>();

	@JsonProperty("translations")
	private List<Object> translations = new ArrayList<Object>();

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	/**
	 * @return The resourceType
	 */
	@JsonProperty("resourceType")
	public String getResourceType() {
		return resourceType;
	}

	/**
	 * @param resourceType The resourceType
	 */
	@JsonProperty("resourceType")
	public void setResourceType(String resourceType) {
		this.resourceType = resourceType;
	}

	public ElectionExport withResourceType(String resourceType) {
		this.resourceType = resourceType;
		return this;
	}

	/**
	 * @return The tenant
	 */
	@JsonProperty("tenant")
	public Tenant getTenant() {
		return tenant;
	}

	/**
	 * @param tenant The tenant
	 */
	@JsonProperty("tenant")
	public void setTenant(Tenant tenant) {
		this.tenant = tenant;
	}

	public ElectionExport withTenant(Tenant tenant) {
		this.tenant = tenant;
		return this;
	}

	/**
	 * @return The electionEvents
	 */
	@JsonProperty("electionEvents")
	public List<ElectionEvent> getElectionEvents() {
		return electionEvents;
	}

	/**
	 * @param electionEvents The electionEvents
	 */
	@JsonProperty("electionEvents")
	public void setElectionEvents(List<ElectionEvent> electionEvents) {
		this.electionEvents = electionEvents;
	}

	public ElectionExport withElectionEvents(List<ElectionEvent> electionEvents) {
		this.electionEvents = electionEvents;
		return this;
	}

	/**
	 * @return The settings
	 */
	@JsonProperty("settings")
	public List<Setting> getSettings() {
		return settings;
	}

	/**
	 * @param settings The settings
	 */
	@JsonProperty("settings")
	public void setSettings(List<Setting> settings) {
		this.settings = settings;
	}

	public ElectionExport withSettings(List<Setting> settings) {
		this.settings = settings;
		return this;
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

	public ElectionExport withBallots(List<Ballot> ballots) {
		this.ballots = ballots;
		return this;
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

	public ElectionExport withBallotBoxes(List<BallotBox> ballotBoxes) {
		this.ballotBoxes = ballotBoxes;
		return this;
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

	public ElectionExport withVotingCardSets(List<VotingCardSet> votingCardSets) {
		this.votingCardSets = votingCardSets;
		return this;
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

	public ElectionExport withElectoralAuthorities(List<ElectoralAuthority_> electoralAuthorities) {
		this.electoralAuthorities = electoralAuthorities;
		return this;
	}

	/**
	 * @return The administrationAuthorities
	 */
	@JsonProperty("administrationAuthorities")
	public List<AdministrationAuthority_> getAdministrationAuthorities() {
		return administrationAuthorities;
	}

	/**
	 * @param administrationAuthorities The administrationAuthorities
	 */
	@JsonProperty("administrationAuthorities")
	public void setAdministrationAuthorities(List<AdministrationAuthority_> administrationAuthorities) {
		this.administrationAuthorities = administrationAuthorities;
	}

	public ElectionExport withAdministrationAuthorities(List<AdministrationAuthority_> administrationAuthorities) {
		this.administrationAuthorities = administrationAuthorities;
		return this;
	}

	/**
	 * @return The translations
	 */
	@JsonProperty("translations")
	public List<Object> getTranslations() {
		return translations;
	}

	/**
	 * @param translations The translations
	 */
	@JsonProperty("translations")
	public void setTranslations(List<Object> translations) {
		this.translations = translations;
	}

	public ElectionExport withTranslations(List<Object> translations) {
		this.translations = translations;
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

	public ElectionExport withAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
		return this;
	}

	@JsonIgnore
	public List<BallotBox> filterBallotBoxesByElectionEventId(String electionEventId) {
		return this.ballotBoxes.stream().filter(bb -> bb.getElectionEvent().getId().equals(electionEventId)).collect(Collectors.toList());
	}

	@JsonIgnore
	public List<Ballot> filterBallotsByElectionEventId(String electionEventId) {
		return this.ballots.stream().filter(b -> b.getElectionEvent().getId().equals(electionEventId)).collect(Collectors.toList());
	}

	@JsonIgnore
	public List<VotingCardSet> getVotingCardSets(String eeId) {
		List<VotingCardSet> vcsList = new ArrayList<>();
		for (VotingCardSet votingCardSet : votingCardSets) {
			if (votingCardSet.getElectionEvent().getId().equals(eeId)) {
				vcsList.add(votingCardSet);
			}
		}

		return vcsList;
	}
}
