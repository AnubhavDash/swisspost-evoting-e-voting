/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.output.tools.builder;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.ech.output.tools.Utils;
import ch.post.it.evoting.ech.results.counter.model.dto.CElection;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CandidateResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ElectionResultType.ProportionalElection;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ListResultsType;

public class ProportionalElectionBuilder {

	private Utils utils = new Utils();

	private CandidateResultBuilder candidateBuilder = new CandidateResultBuilder();

	private ListResultBuilder listBuilder = new ListResultBuilder();

	/**
	 * Create a proportional election.
	 *
	 * @param eVotingConfig
	 * @param election
	 * @return
	 */
	public ProportionalElection createProportionalElection(final ElectionInformationType electionConfig, final CElection election,
			final boolean alliance) {

		LogHelper.log(LogAction.BUILD_ECH0110, "Building proportional election", LogSeverity.INFO);

		ProportionalElection proportionalElection = new ProportionalElection();

		if (electionConfig != null && election != null) {

			List<CandidateResultType> candidateList = new ArrayList<>();
			List<ListResultsType> partyList = new ArrayList<>();

			if (electionConfig.getCandidate() != null && !electionConfig.getCandidate().isEmpty() && electionConfig.getList() != null
					&& !electionConfig.getList().isEmpty()) {
				// Create the list of candidates with the result
				electionConfig.getCandidate().forEach(cand -> {
					CandidateResultType candidateResult = candidateBuilder.createCandidate(electionConfig, cand, election, alliance);
					if (candidateResult != null) {
						candidateList.add(candidateResult);
					}
				});

				// Create list of candidates with writeIns
				if (election.getWriteInsCandidates() != null && !election.getWriteInsCandidates().isEmpty()) {
					candidateList.addAll(candidateBuilder.createCandidateWriteIns(election));
				}
				proportionalElection.setCandidate(candidateList);

				// Create list of parties with the result
				electionConfig.getList().forEach(list -> {
					ListResultsType partyResult = null;
					if (!list.isListEmpty()) {
						partyResult = listBuilder.createParty(list, election);
					}
					if (partyResult != null) {
						partyList.add(partyResult);
					}
				});
				proportionalElection.setList(partyList);

				setCountingFieldsForElection(proportionalElection, election);
			}
		}

		return proportionalElection;
	}

	/**
	 * This method set in given proportional election, the changed ballots with party affiliation, changed ballots without party affiliation and empty
	 * votes from changed ballots without party affiliation.
	 *
	 * @param proportionalElection
	 * @param election
	 */
	private void setCountingFieldsForElection(ProportionalElection proportionalElection, final CElection election) {

		if (election != null) {
			// Set changed ballots with party affiliation
			if (election.getChangedBallotsWithPartyAffiliation() != null) {
				proportionalElection
						.setCountOfChangedBallotsWithPartyAffiliation(utils.getResultDetail(election.getChangedBallotsWithPartyAffiliation()));
			} else {
				proportionalElection.setCountOfChangedBallotsWithPartyAffiliation(utils.getResultDetail(BigInteger.ZERO));
			}

			// Set changed ballots without party affiliation
			if (election.getChangedBallotsWithoutPartyAffiliation() != null) {
				proportionalElection
						.setCountOfChangedBallotsWithoutPartyAffiliation(utils.getResultDetail(election.getChangedBallotsWithoutPartyAffiliation()));
			} else {
				proportionalElection.setCountOfChangedBallotsWithoutPartyAffiliation(utils.getResultDetail(BigInteger.ZERO));
			}

			// Set empty votes from changed ballots without party affiliation
			if (election.getEmptyVotesOfChangedBallotsWithoutPartyAffiliation() != null) {
				proportionalElection.setCountOfEmptyVotesOfChangedBallotsWithoutPartyAffiliation(
						utils.getResultDetail(election.getEmptyVotesOfChangedBallotsWithoutPartyAffiliation()));
			} else {
				proportionalElection.setCountOfEmptyVotesOfChangedBallotsWithoutPartyAffiliation(utils.getResultDetail(BigInteger.ZERO));
			}
		}
	}

}
