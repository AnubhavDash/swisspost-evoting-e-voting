/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.output.tools.builder;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.ech.results.counter.model.dto.CElection;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CandidateResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ElectionResultType.MajoralElection;

public class MajoralElectionBuilder {

	private CandidateResultBuilder candidateBuilder = new CandidateResultBuilder();

	/**
	 * This method creates a majoral election.
	 *
	 * @param eVotingConfig
	 * @param election
	 * @return
	 */
	public MajoralElection createMajoralElection(final ElectionInformationType electionConfig, final CElection election, final boolean alliance) {

		LogHelper.log(LogAction.BUILD_ECH0110, "Building majoral election", LogSeverity.INFO);

		MajoralElection majoralElection = null;

		if (election != null && electionConfig != null) {
			majoralElection = new MajoralElection();

			List<CandidateResultType> candidateList = new ArrayList<CandidateResultType>();

			if (electionConfig.getCandidate() != null && !electionConfig.getCandidate().isEmpty()) {
				// Create the list of candidates with the result
				electionConfig.getCandidate()
						.forEach(cand -> candidateList.add(candidateBuilder.createCandidate(electionConfig, cand, election, alliance)));
				// Create list of candidates with writeIns
				if (election.getWriteInsCandidates() != null && !election.getWriteInsCandidates().isEmpty()) {
					candidateList.addAll(candidateBuilder.createCandidateWriteIns(election));
				}
				majoralElection.setCandidate(candidateList);
			}

		}

		return majoralElection;
	}
}
