/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.processing.Generated;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * The type dc ballot box.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Generated("org.jsonschema2pojo")
@JsonPropertyOrder({ "id", "alias", "authId", "vcsId", "vcsAlias", "votingCardsGenerated", "countingCircles" })
public class DCBallotBox implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -6102399233159946949L;

	@JsonProperty("id")
	private String id;

	@JsonProperty("alias")
	private String alias;

	@JsonProperty("authId")
	private String authId;

	@JsonProperty("vcsAlias")
	private String vcsAlias;

	@JsonProperty("vcsId")
	private String vcsId;

	@JsonProperty("votingCardsGenerated")
	private BigInteger votingCardsGenerated;

	@JsonProperty("countingCircles")
	private List<DCCountingCircle> countingCircles = new ArrayList<>();

	/**
	 * No args constructor for use in serialization
	 */
	public DCBallotBox() {
		//DO nothing
	}

	/**
	 * Instantiates a new dc ballot box.
	 *
	 * @param id              the id
	 * @param alias           the alias
	 * @param ballotId        the ballot id
	 * @param ballotAlias     the ballot alias
	 * @param countingCircles the counting circles
	 */
	public DCBallotBox(String id, String alias, String authId, String vcsAlias, String vcsId, List<DCCountingCircle> countingCircles) {
		this.id = id;
		this.alias = alias;
		this.authId = authId;
		this.vcsAlias = vcsAlias;
		this.vcsId = vcsId;
		this.countingCircles = countingCircles;
	}

	/**
	 * Gets id.
	 *
	 * @return The      id
	 */
	@JsonProperty("id")
	public String getId() {
		return id;
	}

	/**
	 * Sets id.
	 *
	 * @param id The id
	 */
	@JsonProperty("id")
	public void setId(String id) {
		this.id = id;
	}

	/**
	 * With id dc ballot box.
	 *
	 * @param id the id
	 * @return the dc ballot box
	 */
	public DCBallotBox withId(String id) {
		this.id = id;
		return this;
	}

	/**
	 * Gets alias.
	 *
	 * @return The      alias
	 */
	@JsonProperty("alias")
	public String getAlias() {
		return alias;
	}

	/**
	 * Sets alias.
	 *
	 * @param alias The alias
	 */
	@JsonProperty("alias")
	public void setAlias(String alias) {
		this.alias = alias;
	}

	/**
	 * With alias dc ballot box.
	 *
	 * @param alias the alias
	 * @return the dc ballot box
	 */
	public DCBallotBox withAlias(String alias) {
		this.alias = alias;
		return this;
	}

	/**
	 * @return the authId
	 */
	public String getAuthId() {
		return authId;
	}

	/**
	 * @param authId the authId to set
	 */
	public void setAuthId(String authId) {
		this.authId = authId;
	}

	/**
	 * With authId dc ballot box.
	 *
	 * @param authId the authId
	 * @return the dc ballot box
	 */
	public DCBallotBox withAuthId(String authId) {
		this.authId = authId;
		return this;
	}

	/**
	 * @return
	 */
	public String getVcsAlias() {
		return vcsAlias;
	}

	/**
	 * @param vcsAlias
	 */
	public void setVcsAlias(String vcsAlias) {
		this.vcsAlias = vcsAlias;
	}

	/**
	 * With vcsAlias dc ballot box.
	 *
	 * @param vcsAlias the vcsAlias
	 * @return the dc ballot box
	 */
	public DCBallotBox withVcsAlias(String vcsAlias) {
		this.vcsAlias = vcsAlias;
		return this;
	}

	/**
	 * @return
	 */
	public String getVcsId() {
		return vcsId;
	}

	/**
	 * @param vcsId
	 */
	public void setVcsId(String vcsId) {
		this.vcsId = vcsId;
	}

	/**
	 * With vcsId dc ballot box.
	 *
	 * @param vcsId the vcsId
	 * @return the dc ballot box
	 */
	public DCBallotBox withVcsId(String vcsId) {
		this.vcsId = vcsId;
		return this;
	}

	/**
	 * @return
	 */
	public BigInteger getVotingCardsGenerated() {
		return votingCardsGenerated;
	}

	/**
	 * @param votingCardsGenerated
	 */
	public void setVotingCardsGenerated(BigInteger votingCardsGenerated) {
		this.votingCardsGenerated = votingCardsGenerated;
	}

	/**
	 * With votingCardsGenerated dc ballot box.
	 *
	 * @param votingCardsGenerated the votingCardsGenerated
	 * @return the dc ballot box
	 */
	public DCBallotBox withVotingCardsGenerated(BigInteger votingCardsGenerated) {
		this.votingCardsGenerated = votingCardsGenerated;
		return this;
	}

	/**
	 * Gets counting circles.
	 *
	 * @return The      countingCircles
	 */
	@JsonProperty("countingCircles")
	public List<DCCountingCircle> getCountingCircles() {
		return countingCircles;
	}

	/**
	 * Sets counting circles.
	 *
	 * @param countingCircles The countingCircles
	 */
	@JsonProperty("countingCircles")
	public void setCountingCircles(List<DCCountingCircle> countingCircles) {
		this.countingCircles = countingCircles;
	}

	/**
	 * With counting circles dc ballot box.
	 *
	 * @param countingCircles the counting circles
	 * @return the dc ballot box
	 */
	public DCBallotBox withCountingCircles(List<DCCountingCircle> countingCircles) {
		this.countingCircles = countingCircles;
		return this;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder().append(id).append(alias).append(countingCircles).toHashCode();
	}

	@Override
	public boolean equals(Object other) {
		if (other == this) {
			return true;
		}
		if (!(other instanceof DCBallotBox)) {
			return false;
		}
		DCBallotBox rhs = (DCBallotBox) other;
		return new EqualsBuilder().append(id, rhs.id).append(alias, rhs.alias).append(countingCircles, rhs.countingCircles).isEquals();
	}

	/**
	 * Find contest by list prime number optional.
	 *
	 * @param primeNumber the prime number
	 * @return the optional

	 @JsonIgnore public Optional<DCElection> findContestByListPrimeNumber(BigInteger primeNumber) {
	 return this.countingCircles.stream().flatMap(cc -> cc.getContests().stream())
	 .filter(c -> c.getLists() != null).filter(contest -> {
	 Optional<DCList> list = contest.getLists().stream()
	 .filter(l -> l.getPrimeNumber() != null && l.getPrimeNumber().equals(primeNumber))
	 .findFirst();
	 return list.isPresent();
	 }).findFirst();
	 }
	 */

	/**
	 * Find list by prime number optional.
	 *
	 * @param primeNumber the prime number
	 * @return the optional

	 @JsonIgnore public Optional<DCList> findListByPrimeNumber(BigInteger primeNumber) {

	 return this.countingCircles.stream().flatMap(cc -> cc.getContests().stream())
	 .filter(c -> c.getLists() != null).flatMap(c -> c.getLists().stream())
	 .filter(l -> l.getPrimeNumber() != null && l.getPrimeNumber().equals(primeNumber))
	 .findFirst();

	 } */

	/**
	 * Find list by candidate prime number optional.
	 *
	 * @param primeNumber the prime number
	 * @return the optional

	 @JsonIgnore public Optional<DCList> findListByCandidatePrimeNumber(BigInteger primeNumber) {
	 return this.countingCircles.stream().flatMap(cc -> cc.getContests().stream())
	 .filter(c -> c.getLists() != null).flatMap(c -> c.getLists().stream())
	 .filter(l -> l.getCandidateByPrimeNumber(primeNumber).isPresent()).findFirst();
	 }  */

	/**
	 * Find contest referendum by option prime number dc contest.
	 *
	 * @param primeNumber the prime number
	 * @return the dc contest

	 @JsonIgnore public DCElection findContestReferendumByOptionPrimeNumber(BigInteger primeNumber) {

	 for (DCCountingCircle cc : this.countingCircles) {
	 for (DCElection contest : cc.getContests()) {
	 for (DCQuestion question : contest.getQuestions()) {
	 for (RCCOption option : question.getOptions()) {
	 if (option.getPrimeNumber().equals(primeNumber)) {
	 return contest;
	 }
	 }
	 }
	 }
	 }

	 return null;
	 } */

}
