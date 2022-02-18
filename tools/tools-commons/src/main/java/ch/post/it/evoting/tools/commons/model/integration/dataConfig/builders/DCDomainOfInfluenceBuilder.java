/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCDomainOfInfluence;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCElection;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCVote;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Contest;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.BallotBoxCCWrapper;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.EIContest;

/**
 * The DCDomainOfInfluenceBuilder type
 */
public class DCDomainOfInfluenceBuilder {

	private final DCElectionBuilder electionBuilder = new DCElectionBuilder();

	private final DCVoteBuilder voteBuilder = new DCVoteBuilder();

	/**
	 * Build doi.
	 *
	 * @param ballotBoxCCWrapper the ballot box cc wrapper
	 * @return the list
	 */
	public DCDomainOfInfluence buildDomainOfInfluence(final BallotBoxCCWrapper ballotBoxCCWrapper) {

		final DCDomainOfInfluence doi = new DCDomainOfInfluence();
		doi.setId(ballotBoxCCWrapper.getDomainOfInfluenceId());

		// For each contest, add contest to doi
		for (final EIContest contest : ballotBoxCCWrapper.getContestsList()) {
			if (contest.getTemplate().equals(Constants.VOTATION)) {
				doi.addVote(voteBuilder.buildVote(contest));
			} else if (contest.getTemplate().equals(Constants.LIST_AND_CANDIDATES)) {
				doi.addElection(electionBuilder.buildElection(contest));

			}
		}

		return doi;
	}

	/**
	 * Update doi list
	 *
	 * @param targetDOIList
	 * @param electionExportContests
	 * @return
	 */
	public List<DCDomainOfInfluence> updateDoiList(final List<DCDomainOfInfluence> targetDOIList, final List<Contest> electionExportContests) {

		return targetDOIList.stream().map(target -> updateDoi(target, electionExportContests)).collect(Collectors.toList());
	}

	/**
	 * Update doi.
	 *
	 * @param targetDOI              the target contests
	 * @param electionExportContests the election export contests
	 * @return the doi
	 */
	private DCDomainOfInfluence updateDoi(final DCDomainOfInfluence targetDOI, final List<Contest> electionExportContests) {

		final List<DCElection> elections = new ArrayList<>();
		final List<DCVote> votes = new ArrayList<>();

		// Update all votes
		for (final DCVote vote : targetDOI.getVotes()) {
			votes.add(voteBuilder.updateVote(vote, electionExportContests));
		}

		// Update all elections
		for (final DCElection election : targetDOI.getElections()) {
			elections.add(electionBuilder.updateContest(election, electionExportContests));
		}

		return targetDOI.withElections(elections).withVotes(votes).withId(targetDOI.getId());
	}
}
