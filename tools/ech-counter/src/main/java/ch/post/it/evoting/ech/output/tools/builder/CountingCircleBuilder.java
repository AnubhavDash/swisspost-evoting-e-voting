/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.output.tools.builder;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.ech.results.counter.model.dto.CCountingCircle;
import ch.post.it.evoting.ech.results.counter.model.dto.CElection;
import ch.post.it.evoting.ech.results.counter.model.dto.CVote;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationObjectType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CountingCircleResultsType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ElectionResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.VoteResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.VotingCardsInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.CountingCircleType;

public class CountingCircleBuilder {

	/**
	 * Build counting circle results type.
	 *
	 * @param countingCircle the counting circle
	 * @param eVotingConfig  the eVotingConfig
	 * @return the counting circle results type
	 */
	public CountingCircleResultsType build(final CCountingCircle countingCircle, final Configuration eVotingConfig) throws ValidationException {

		CountingCircleResultsType ccResult = new CountingCircleResultsType();
		// Set counting circle
		ccResult.setCountingCircle(getCountingCircleInfo(eVotingConfig, countingCircle.getIdCountingCircle()));

		// Set voting cards information
		ccResult.setVotingCardsInformation(getVotingCardsInfo(countingCircle));

		// Set vote result
		if (countingCircle.getVotes() != null && !countingCircle.getVotes().isEmpty()) {
			VoteResultBuilder voteBuilder = new VoteResultBuilder();
			List<VoteResultType> voteList = new ArrayList<VoteResultType>();
			for (CVote vote : countingCircle.getVotes()) {
				VoteResultType voteForCC = voteBuilder.buildVote(eVotingConfig, vote, countingCircle.getIdCountingCircle());
				voteList.add(voteForCC);
			}
			ccResult.setVoteResults(voteList);
		}

		// Set election result
		if (countingCircle.getElections() != null && !countingCircle.getElections().isEmpty()) {
			ElectionResultBuilder electionBuilder = new ElectionResultBuilder();
			List<ElectionResultType> electionList = new ArrayList<ElectionResultType>();
			for (CElection election : countingCircle.getElections()) {
				ElectionResultType electionForCC = electionBuilder.buildElection(election, eVotingConfig, countingCircle.getIdCountingCircle());
				if (electionForCC != null && (electionForCC.getProportionalElection() != null || electionForCC.getMajoralElection() != null)) {
					electionList.add(electionForCC);
				}

			}
			ccResult.setElectionResults(electionList);
		}

		return ccResult;
	}

	/**
	 * Method to create a voting card info from decrypt info
	 *
	 * @return voting card
	 */
	private VotingCardsInformationType getVotingCardsInfo(final CCountingCircle countingCircle) {

		VotingCardsInformationType votingCard = new VotingCardsInformationType();
		votingCard.setCountOfReceivedInvalidVotingCardsTotal(BigInteger.ZERO);

		if (countingCircle != null && countingCircle.getNumberOfVotingCards() != null) {
			votingCard.setCountOfReceivedValidVotingCardsTotal(countingCircle.getNumberOfVotingCards());
		}

		return votingCard;
	}

	/**
	 * Method to create a counting circle from an aggregate results counting circle
	 *
	 * @param eVotingConfig the eVoting config
	 * @param idCC          the id of the counting circle
	 * @return counting circle
	 */
	private CountingCircleType getCountingCircleInfo(final Configuration eVotingConfig, String idCC) {
		CountingCircleType cc = new CountingCircleType();

		// Search counting circle info in configuration object
		if (eVotingConfig != null && eVotingConfig.getAuthorizations() != null && eVotingConfig.getAuthorizations().getAuthorization() != null
				&& !eVotingConfig.getAuthorizations().getAuthorization().isEmpty()) {
			// Loop of authorizations
			for (AuthorizationType auth : eVotingConfig.getAuthorizations().getAuthorization()) {
				if (auth.getAuthorizationObject() != null && !auth.getAuthorizationObject().isEmpty()) {
					// Get objects in each authorization
					for (AuthorizationObjectType authType : auth.getAuthorizationObject()) {
						// Search counting circle with the same id than
						// the given one.
						if (authType.getCountingCircle() != null && authType.getCountingCircle().getId() != null && authType.getCountingCircle()
								.getId().equals(idCC)) {
							cc.setCountingCircleId(authType.getCountingCircle().getId());
							cc.setCountingCircleName(authType.getCountingCircle().getName());
							break;
						}
					}
				}
			}
		}

		return cc;
	}

}
