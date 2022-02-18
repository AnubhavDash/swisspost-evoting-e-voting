/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.output.tools;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationObjectType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoterType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CountOfVotersInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ResultDetailType;

public class Utils {

	/**
	 * Get count of voters information
	 *
	 * @param eVotingConfig
	 * @param ccId
	 * @return
	 */
	public CountOfVotersInformationType getCountOfVotersInformation(final Configuration eVotingConfig, final String ccId) {

		CountOfVotersInformationType countOfVOtersInformation = new CountOfVotersInformationType();
		BigInteger countOfVoters = BigInteger.ZERO;

		if (eVotingConfig != null && eVotingConfig.getAuthorizations() != null && eVotingConfig.getAuthorizations().getAuthorization() != null
				&& !eVotingConfig.getAuthorizations().getAuthorization().isEmpty()) {
			// Search in authorizations
			for (AuthorizationType auth : eVotingConfig.getAuthorizations().getAuthorization()) {
				if (auth.getAuthorizationObject() != null && !auth.getAuthorizationObject().isEmpty()) {
					// Search counting circle
					Optional<AuthorizationObjectType> optional = auth.getAuthorizationObject().stream()
							.filter(o -> o.getCountingCircle() != null && o.getCountingCircle().getId() != null && o.getCountingCircle().getId()
									.equals(ccId)).findFirst();
					if (optional.isPresent()) {
						List<VoterType> votersInCC = getVotersInCC(eVotingConfig, auth.getAuthorizationIdentification());
						countOfVoters = countOfVoters.add(BigInteger.valueOf(votersInCC.size()));
					}
				}
			}

			countOfVOtersInformation.setCountOfVotersTotal(countOfVoters);
		}

		return countOfVOtersInformation;
	}

	/**
	 * Get list of voters for counting circle
	 *
	 * @param eVotingConfig
	 * @param authId
	 * @return
	 */
	private List<VoterType> getVotersInCC(final Configuration eVotingConfig, final String authId) {

		List<VoterType> votersInCC = new ArrayList<VoterType>();

		if (eVotingConfig != null && eVotingConfig.getRegister() != null && eVotingConfig.getRegister().getVoter() != null && !eVotingConfig
				.getRegister().getVoter().isEmpty()) {
			votersInCC = eVotingConfig.getRegister().getVoter().stream().filter(v -> v.getAuthorization().equals(authId))
					.collect(Collectors.toList());
		}

		return votersInCC;
	}

	/**
	 * Search the given election in the configuration.
	 *
	 * @param eVotingConfig
	 * @param electionId
	 * @return
	 */
	public ElectionInformationType getElectionFromConfig(final Configuration eVotingConfig, final String electionId) {

		ElectionInformationType electionFromConfig = null;

		if (eVotingConfig != null && eVotingConfig.getContest() != null && eVotingConfig.getContest().getElectionInformation() != null
				&& !eVotingConfig.getContest().getElectionInformation().isEmpty() && electionId != null) {
			Optional<ElectionInformationType> opElectionConfig = eVotingConfig.getContest().getElectionInformation().stream()
					.filter(e -> e.getElection() != null && e.getElection().getElectionIdentification() != null && e.getElection()
							.getElectionIdentification().equals(electionId)).findFirst();
			if (opElectionConfig.isPresent()) {
				electionFromConfig = opElectionConfig.get();
			}
		}

		return electionFromConfig;
	}

	/**
	 * This method returns the Result Detail Type of the given BigInteger.
	 *
	 * @param val
	 * @return
	 */
	public ResultDetailType getResultDetail(BigInteger val) {

		ResultDetailType resultDetail = new ResultDetailType();

		if (val != null) {
			resultDetail.setTotal(val);
		} else {
			resultDetail.setTotal(BigInteger.ZERO);
		}

		return resultDetail;
	}

}
