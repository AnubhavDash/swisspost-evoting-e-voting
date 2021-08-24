/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ch.post.it.evoting.ech.converter.utils.BuildersUtils;
import ch.post.it.evoting.ech.converter.utils.PropertiesUtils;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationObjectType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoteInformationType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.AttributeProperties;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.EIContest;

/**
 * The type Contests builder.
 */
public class ContestsBuilder {

	// Map for list of contests by DOI
	private Map<String, List<EIContest>> contestsByDoi;

	private String language;

	private Configuration eVotingConfig;

	private Map<AuthorizationType, List<EIContest>> contestsByAuth;

	/**
	 * Instantiates a new Contests builder.
	 *
	 * @param language
	 */
	public ContestsBuilder(String language, Configuration eVotingConfig) {
		this.language = language;
		this.eVotingConfig = eVotingConfig;
		this.contestsByAuth = new HashMap<>();
		this.contestsByDoi = new HashMap<>();
	}

	/**
	 * Gets contests.
	 *
	 * @return the contests
	 * @throws ValidationException the validation exception
	 */
	public List<EIContest> generateContests() throws ValidationException {

		LogHelper.log(LogAction.ELECTION_IMPORT, "Creating contests", LogSeverity.DEBUG);
		List<EIContest> contestList = new ArrayList<>();

		if (geteVotingConfig() == null || geteVotingConfig().getAuthorizations() == null
				|| geteVotingConfig().getAuthorizations().getAuthorization() == null || geteVotingConfig().getAuthorizations().getAuthorization()
				.isEmpty()) {
			throw new ValidationException("Authorization content is empty", ErrorCode.CONTENT_NOT_VALID);
		}

		for (AuthorizationType auth : geteVotingConfig().getAuthorizations().getAuthorization()) {
			if (auth.getAuthorizationObject() == null || auth.getAuthorizationObject().isEmpty()) {
				throw new ValidationException("Authorization content is not vaild", ErrorCode.CONTENT_NOT_VALID);
			}

			List<EIContest> authorizationContestList = new ArrayList<>();
			for (AuthorizationObjectType authObj : auth.getAuthorizationObject()) {
				if (authObj == null || authObj.getDomainOfInfluence() == null || authObj.getDomainOfInfluence().getId() == null || authObj
						.getDomainOfInfluence().getId().isEmpty()) {
					throw new ValidationException("Authorization content is not valid or authorization object is null", ErrorCode.CONTENT_NOT_VALID);
				}

				List<EIContest> contests;
				// if DOI is not in the map, add new list of contest
				if (!getContestsByDoi().containsKey(authObj.getDomainOfInfluence().getId())) {
					// Generate all contest for the DOI
					contests = createContests(authObj.getDomainOfInfluence().getId());
					// Add contests to DOI
					if (contests != null && !contests.isEmpty()) {
						getContestsByDoi().put(authObj.getDomainOfInfluence().getId(), contests);
					} else {
						throw new ValidationException(
								"Domain of influence " + authObj.getDomainOfInfluence().getId() + " has no contest of type vote",
								ErrorCode.CONTENT_NOT_VALID);
					}
					contestList.addAll(contests);
				}
				// Add all contests of the DOI to the authorization contest list
				authorizationContestList.addAll(getContestsByDoi().get(authObj.getDomainOfInfluence().getId()));
			}
			if (!authorizationContestList.isEmpty()) {
				getContestsByAuth().put(auth, authorizationContestList);
			} else {
				throw new ValidationException("Authorization " + auth.getAuthorizationIdentification() + " has no contests",
						ErrorCode.CONTENT_NOT_VALID);
			}
		}
		return contestList;
	}

	/**
	 * Create a list of contests for given doi.
	 *
	 * @param doi
	 * @return the list of contests
	 * @throws ValidationException
	 */
	private List<EIContest> createContests(String doi) throws ValidationException {

		List<EIContest> contestList = null;

		if (doi != null) {
			LogHelper.log(LogAction.ELECTION_IMPORT, "Creating contests for domain of influence " + doi, LogSeverity.DEBUG);

			contestList = new ArrayList<>();

			// Get all voteInformation with the given doi
			List<VoteInformationType> votes = getVotesByDoi(doi);
			if (votes != null && !votes.isEmpty()) {
				VoteBuilder voteBuilder = new VoteBuilder(getLanguage());
				// Generate a EIContest for each voteInformation
				for (VoteInformationType vote : votes) {
					EIContest contest = voteBuilder.createContest(vote);
					contestList.add(contest);
				}
			}

			// Get all electionInformation with the given doi
			List<ElectionInformationType> elections = getElectionsByDoi(doi);
			if (elections != null && !elections.isEmpty()) {
				ElectionBuilder electionBuilder = new ElectionBuilder(getLanguage());
				for (ElectionInformationType election : elections) {

					// Get attributes properties for election
					PropertiesUtils properties = new PropertiesUtils();
					AttributeProperties attributeProperties = properties
							.read(eVotingConfig, election.getElection().getElectionIdentification(), BuildersUtils.getLanguageSet());

					EIContest contest = electionBuilder.createContest(election, attributeProperties);
					contestList.add(contest);
				}
			}
		}
		return contestList;
	}

	/**
	 * Get a list of votes for the given doi. If the votes are not found, then
	 * it returns a null value.
	 *
	 * @param doi
	 * @return the list of votes
	 */
	private List<VoteInformationType> getVotesByDoi(String doi) {

		List<VoteInformationType> votesResult = null;

		if (geteVotingConfig() != null && geteVotingConfig().getContest() != null && geteVotingConfig().getContest().getVoteInformation() != null
				&& !geteVotingConfig().getContest().getVoteInformation().isEmpty()) {

			votesResult = new ArrayList<>();

			for (VoteInformationType vote : geteVotingConfig().getContest().getVoteInformation()) {
				// If there is a vote with the give doi
				if (vote != null && vote.getVote() != null && vote.getVote().getDomainOfInfluence() != null && vote.getVote().getDomainOfInfluence()
						.equals(doi)) {
					votesResult.add(vote);
				}
			}
		}

		return votesResult;
	}

	/**
	 * Get a election list for the given doi. If elections are not found, then
	 * it return a null value.
	 *
	 * @param doi
	 * @return the list of elections
	 */
	private List<ElectionInformationType> getElectionsByDoi(String doi) {

		List<ElectionInformationType> electionsResult = null;

		if (geteVotingConfig() != null && geteVotingConfig().getContest() != null && geteVotingConfig().getContest().getElectionInformation() != null
				&& !geteVotingConfig().getContest().getElectionInformation().isEmpty()) {

			electionsResult = new ArrayList<>();

			for (ElectionInformationType election : geteVotingConfig().getContest().getElectionInformation()) {
				if (election != null && election.getElection() != null && election.getElection().getDomainOfInfluence() != null && election
						.getElection().getDomainOfInfluence().equals(doi)) {
					electionsResult.add(election);
				}
			}
		}

		return electionsResult;
	}

	/**
	 * Gets language
	 *
	 * @return the language
	 */
	public String getLanguage() {
		return language;
	}

	/**
	 * Sets language
	 *
	 * @param language
	 */
	public void setLanguage(String language) {
		this.language = language;
	}

	/**
	 * Gets the map of contests by Authorization
	 *
	 * @return
	 */
	public Map<AuthorizationType, List<EIContest>> getContestsByAuth() {
		return contestsByAuth;
	}

	/**
	 * Sets the map of contests by Authorization
	 *
	 * @param contestsByAuth
	 */
	public void setContestsByAuth(Map<AuthorizationType, List<EIContest>> contestsByAuth) {
		this.contestsByAuth = contestsByAuth;
	}

	/**
	 * Get the evoting configuration
	 *
	 * @return
	 */
	public Configuration geteVotingConfig() {
		return eVotingConfig;
	}

	public Map<String, List<EIContest>> getContestsByDoi() {
		return contestsByDoi;
	}

	public void setContestsByDoi(final Map<String, List<EIContest>> contestsByDoi) {
		this.contestsByDoi = contestsByDoi;
	}
}
