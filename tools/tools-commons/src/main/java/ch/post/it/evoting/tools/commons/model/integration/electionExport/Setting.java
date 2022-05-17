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
@JsonPropertyOrder({ "electionEvent", "encryptionParameters", "certificatesValidityPeriod", "challengeLength", "challengeResponseExpirationTime",
		"authTokenExpirationTime", "numberVotesPerVotingCard", "numberVotesPerAuthToken", "maximumNumberOfAttempts" })
public class Setting implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -4501995774800938394L;

	@JsonProperty("electionEvent")
	private ElectionEvent_ electionEvent;

	@JsonProperty("encryptionParameters")
	private EncryptionParameters encryptionParameters;

	@JsonProperty("certificatesValidityPeriod")
	private int certificatesValidityPeriod;

	@JsonProperty("challengeLength")
	private int challengeLength;

	@JsonProperty("challengeResponseExpirationTime")
	private int challengeResponseExpirationTime;

	@JsonProperty("authTokenExpirationTime")
	private int authTokenExpirationTime;

	@JsonProperty("numberVotesPerVotingCard")
	private int numberVotesPerVotingCard;

	@JsonProperty("numberVotesPerAuthToken")
	private int numberVotesPerAuthToken;

	@JsonProperty("maximumNumberOfAttempts")
	private int maximumNumberOfAttempts;

	@JsonIgnore
	private Map<String, Object> additionalProperties = new HashMap<String, Object>();

	/**
	 * @return The electionEvent
	 */
	@JsonProperty("electionEvent")
	public ElectionEvent_ getElectionEvent() {
		return electionEvent;
	}

	/**
	 * @param electionEvent The electionEvent
	 */
	@JsonProperty("electionEvent")
	public void setElectionEvent(ElectionEvent_ electionEvent) {
		this.electionEvent = electionEvent;
	}

	public Setting withElectionEvent(ElectionEvent_ electionEvent) {
		this.electionEvent = electionEvent;
		return this;
	}

	/**
	 * @return The encryptionParameters
	 */
	@JsonProperty("encryptionParameters")
	public EncryptionParameters getEncryptionParameters() {
		return encryptionParameters;
	}

	/**
	 * @param encryptionParameters The encryptionParameters
	 */
	@JsonProperty("encryptionParameters")
	public void setEncryptionParameters(EncryptionParameters encryptionParameters) {
		this.encryptionParameters = encryptionParameters;
	}

	public Setting withEncryptionParameters(EncryptionParameters encryptionParameters) {
		this.encryptionParameters = encryptionParameters;
		return this;
	}

	/**
	 * @return The certificatesValidityPeriod
	 */
	@JsonProperty("certificatesValidityPeriod")
	public int getCertificatesValidityPeriod() {
		return certificatesValidityPeriod;
	}

	/**
	 * @param certificatesValidityPeriod The certificatesValidityPeriod
	 */
	@JsonProperty("certificatesValidityPeriod")
	public void setCertificatesValidityPeriod(int certificatesValidityPeriod) {
		this.certificatesValidityPeriod = certificatesValidityPeriod;
	}

	public Setting withCertificatesValidityPeriod(int certificatesValidityPeriod) {
		this.certificatesValidityPeriod = certificatesValidityPeriod;
		return this;
	}

	/**
	 * @return The challengeLength
	 */
	@JsonProperty("challengeLength")
	public int getChallengeLength() {
		return challengeLength;
	}

	/**
	 * @param challengeLength The challengeLength
	 */
	@JsonProperty("challengeLength")
	public void setChallengeLength(int challengeLength) {
		this.challengeLength = challengeLength;
	}

	public Setting withChallengeLength(int challengeLength) {
		this.challengeLength = challengeLength;
		return this;
	}

	/**
	 * @return The challengeResponseExpirationTime
	 */
	@JsonProperty("challengeResponseExpirationTime")
	public int getChallengeResponseExpirationTime() {
		return challengeResponseExpirationTime;
	}

	/**
	 * @param challengeResponseExpirationTime The challengeResponseExpirationTime
	 */
	@JsonProperty("challengeResponseExpirationTime")
	public void setChallengeResponseExpirationTime(int challengeResponseExpirationTime) {
		this.challengeResponseExpirationTime = challengeResponseExpirationTime;
	}

	public Setting withChallengeResponseExpirationTime(int challengeResponseExpirationTime) {
		this.challengeResponseExpirationTime = challengeResponseExpirationTime;
		return this;
	}

	/**
	 * @return The authTokenExpirationTime
	 */
	@JsonProperty("authTokenExpirationTime")
	public int getAuthTokenExpirationTime() {
		return authTokenExpirationTime;
	}

	/**
	 * @param authTokenExpirationTime The authTokenExpirationTime
	 */
	@JsonProperty("authTokenExpirationTime")
	public void setAuthTokenExpirationTime(int authTokenExpirationTime) {
		this.authTokenExpirationTime = authTokenExpirationTime;
	}

	public Setting withAuthTokenExpirationTime(int authTokenExpirationTime) {
		this.authTokenExpirationTime = authTokenExpirationTime;
		return this;
	}

	/**
	 * @return The numberVotesPerVotingCard
	 */
	@JsonProperty("numberVotesPerVotingCard")
	public int getNumberVotesPerVotingCard() {
		return numberVotesPerVotingCard;
	}

	/**
	 * @param numberVotesPerVotingCard The numberVotesPerVotingCard
	 */
	@JsonProperty("numberVotesPerVotingCard")
	public void setNumberVotesPerVotingCard(int numberVotesPerVotingCard) {
		this.numberVotesPerVotingCard = numberVotesPerVotingCard;
	}

	public Setting withNumberVotesPerVotingCard(int numberVotesPerVotingCard) {
		this.numberVotesPerVotingCard = numberVotesPerVotingCard;
		return this;
	}

	/**
	 * @return The numberVotesPerAuthToken
	 */
	@JsonProperty("numberVotesPerAuthToken")
	public int getNumberVotesPerAuthToken() {
		return numberVotesPerAuthToken;
	}

	/**
	 * @param numberVotesPerAuthToken The numberVotesPerAuthToken
	 */
	@JsonProperty("numberVotesPerAuthToken")
	public void setNumberVotesPerAuthToken(int numberVotesPerAuthToken) {
		this.numberVotesPerAuthToken = numberVotesPerAuthToken;
	}

	public Setting withNumberVotesPerAuthToken(int numberVotesPerAuthToken) {
		this.numberVotesPerAuthToken = numberVotesPerAuthToken;
		return this;
	}

	/**
	 * @return The maximumNumberOfAttempts
	 */
	@JsonProperty("maximumNumberOfAttempts")
	public int getMaximumNumberOfAttempts() {
		return maximumNumberOfAttempts;
	}

	/**
	 * @param maximumNumberOfAttempts The maximumNumberOfAttempts
	 */
	@JsonProperty("maximumNumberOfAttempts")
	public void setMaximumNumberOfAttempts(int maximumNumberOfAttempts) {
		this.maximumNumberOfAttempts = maximumNumberOfAttempts;
	}

	public Setting withMaximumNumberOfAttempts(int maximumNumberOfAttempts) {
		this.maximumNumberOfAttempts = maximumNumberOfAttempts;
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

	public Setting withAdditionalProperty(String name, Object value) {
		this.additionalProperties.put(name, value);
		return this;
	}

}
