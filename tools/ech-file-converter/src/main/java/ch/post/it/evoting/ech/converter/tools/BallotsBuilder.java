/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Ballot;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Contest;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.EIContest;

/**
 * The type Ballots builder.
 */
public class BallotsBuilder extends GenericBuilder {

	private Map<String, String> idBallotByAuth;

	/**
	 * Returns a list of ballots.
	 *
	 * @param authorizations
	 * @param idContestsByAuth
	 * @return the list of ballots
	 * @throws ValidationException
	 */
	public List<Ballot> getBallotLlist(List<AuthorizationType> authorizations, Map<AuthorizationType, List<EIContest>> idContestsByAuth)
			throws ValidationException {

		LogHelper.log(LogAction.ELECTION_IMPORT, "Creating ballot", LogSeverity.DEBUG);

		List<Ballot> ballotList = new ArrayList<>();

		if (authorizations == null || authorizations.isEmpty()) {
			throw new ValidationException("Authorization content is not vaild, creating ballots", ErrorCode.CONTENT_NOT_VALID);
		}

		if (idContestsByAuth == null || idContestsByAuth.isEmpty()) {
			throw new ValidationException("There is not any contest, creating ballots", ErrorCode.CONTENT_NOT_VALID);
		}

		int indexOfBallot = 1;
		for (AuthorizationType auth : authorizations) {
			AuthorizationType key = getKeyFromMap(idContestsByAuth, auth.getAuthorizationIdentification());
			Ballot ballot = createBallot(indexOfBallot, idContestsByAuth.get(key));
			ballotList.add(ballot);

			if (idBallotByAuth == null) {
				idBallotByAuth = new HashMap<>();
			}
			idBallotByAuth.put(auth.getAuthorizationIdentification(), ballot.getEntityId());

			indexOfBallot++;
		}

		return ballotList;
	}

	/**
	 * Method to create a Ballot with its contests
	 *
	 * @param indexOfBallot
	 * @param contestList
	 * @return the ballot
	 * @throws ValidationException
	 */
	private Ballot createBallot(int indexOfBallot, List<EIContest> contestList) throws ValidationException {

		Ballot ballot;

		String ballotAlias = ConverterConstants.BALLOT_PRE + "_" + indexOfBallot;
		String ballotName = getNameForBallot(contestList);
		ballot = setBallotProperties(ballotAlias, ballotName, contestList);

		return ballot;
	}

	/**
	 * Method to return a ballot with its properties filled
	 *
	 * @param ballotAlias   - alias for the ballot
	 * @param ballotName    - id for the ballot
	 * @param idContestList - list of contests
	 * @return the ballot
	 */
	private Ballot setBallotProperties(String ballotAlias, String ballotName, List<EIContest> idContestList) {
		Ballot ballot = new Ballot();
		ballot.setEntityId(limitChars(ballotAlias, ConverterConstants.LIMIT_ALIAS));
		ballot.setAlias(limitChars(ballotAlias, ConverterConstants.LIMIT_ALIAS));
		ballot.setTitle(limitChars(ballotName, ConverterConstants.LIMIT_TITLE));
		ballot.setDescription(limitChars(ballotName, ConverterConstants.LIMIT_DESCRIPTION));
		List<Contest> contests = new ArrayList<>();
		for (EIContest contestId : idContestList) {
			Contest contest = new Contest();
			contest.setEntityId(contestId.getEntityId());
			contests.add(contest);
		}

		ballot.setContests(contests);

		return ballot;
	}

	/**
	 * This method returns a map of contest by authorization
	 *
	 * @param idContestsByAuth
	 * @param idAuth
	 * @return the map
	 */
	private AuthorizationType getKeyFromMap(Map<AuthorizationType, List<EIContest>> idContestsByAuth, String idAuth) {

		AuthorizationType key = null;

		if (idContestsByAuth != null && !idContestsByAuth.isEmpty()) {
			for (AuthorizationType k : idContestsByAuth.keySet()) {
				if (k != null && k.getAuthorizationIdentification().equals(idAuth)) {
					key = k;
					break;
				}
			}
		}

		return key;
	}

	/**
	 * Method to get the id for the ballot from a list of contests
	 *
	 * @param contests - list of contests
	 * @return ballot id
	 */
	private String getNameForBallot(final List<EIContest> contests) {

		String name = ConverterConstants.BALLOT_PRE;
		int count = 0;

		for (EIContest contest : contests) {
			name = count == 0 ? name + "_" : name;
			count = count + 1;
			name = name.concat(contest.getAlias());
			if (count < contests.size()) {
				name = name.concat("_");
			}
		}
		return name;
	}

	/**
	 * Get the map of ids by authorization
	 *
	 * @return
	 */
	public Map<String, String> getIdBallotByAuth() {
		return idBallotByAuth;
	}

}
