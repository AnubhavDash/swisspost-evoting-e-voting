/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.output.tools.builder;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.ech.output.tools.Utils;
import ch.post.it.evoting.ech.results.counter.model.dto.CElection;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidatePositionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionDescriptionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ElectionResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ElectionResultType.MajoralElection;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ElectionResultType.ProportionalElection;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ResultDetailType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.ElectionDescriptionInformationType.ElectionDescriptionInfo;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.ElectionType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.LanguageType;

public class ElectionResultBuilder {

	private Utils utils = new Utils();

	private MajoralElectionBuilder majoralElection = new MajoralElectionBuilder();

	private ProportionalElectionBuilder proportionalElection = new ProportionalElectionBuilder();

	/**
	 * This method creates an election for eCH0110
	 *
	 * @param election
	 * @param eVotingConfig
	 * @param ccId
	 * @return
	 */
	public ElectionResultType buildElection(final CElection election, final Configuration eVotingConfig, final String ccId) {

		ElectionResultType electionResult = null;

		if (election != null && eVotingConfig != null && eVotingConfig.getContest() != null
				&& eVotingConfig.getContest().getElectionInformation() != null && !eVotingConfig.getContest().getElectionInformation().isEmpty()) {

			LogHelper.log(LogAction.BUILD_ECH0110, "Building election " + election.getIdElection(), LogSeverity.INFO);

			// Find the election in config
			ElectionInformationType electionConfig = utils.getElectionFromConfig(eVotingConfig, election.getIdElection());

			if (electionConfig != null) {

				electionResult = new ElectionResultType();

				boolean alliance = hasAlliance(electionConfig);

				// Set election information
				electionResult.setElection(getElectionType(electionConfig));

				// Set total voters
				electionResult.setCountOfVotersInformation(utils.getCountOfVotersInformation(eVotingConfig, ccId));

				// Set majoral or proportional election
				if (electionConfig.getElection().getTypeOfElection() != null && electionConfig.getElection().getTypeOfElection()
						.equals(Constants.TYPE_MAJORAL)) {
					// Set votes for a majoral election
					MajoralElection majoralEl = majoralElection.createMajoralElection(electionConfig, election, alliance);
					if (majoralEl.getCandidate() != null && !majoralEl.getCandidate().isEmpty()) {
						electionResult.setMajoralElection(majoralEl);
					}
				} else if (electionConfig.getElection().getTypeOfElection() != null && electionConfig.getElection().getTypeOfElection()
						.equals(Constants.TYPE_PROPORTIONAL)) {
					// Set votes for a proportional election
					ProportionalElection proportionalEl = proportionalElection.createProportionalElection(electionConfig, election, alliance);
					if (proportionalEl.getCandidate() != null && !proportionalEl.getCandidate().isEmpty() && proportionalEl.getList() != null
							&& !proportionalEl.getList().isEmpty()) {
						electionResult.setProportionalElection(proportionalEl);
					}
				}
				// Set accounted and unaccounted votes
				setCountOfVotesInElection(election, electionResult);
			}
		}

		return electionResult;
	}

	/**
	 * Get election information from configuration.
	 *
	 * @param electionFromConfig
	 * @return
	 */
	private ElectionType getElectionType(final ElectionInformationType electionFromConfig) {

		ElectionType electionType = null;

		if (electionFromConfig != null && electionFromConfig.getElection() != null
				&& electionFromConfig.getElection().getElectionIdentification() != null) {

			electionType = new ElectionType();

			// Set info
			electionType.setElectionIdentification(electionFromConfig.getElection().getElectionIdentification());
			electionType.setNumberOfMandates(electionFromConfig.getElection().getNumberOfMandates());
			electionType.setTypeOfElection(electionFromConfig.getElection().getTypeOfElection());
			electionType.setDomainOfInfluence(electionFromConfig.getElection().getDomainOfInfluence());
			electionType.setElectionDescription(getDescriptionFromConfig(electionFromConfig));
		}

		return electionType;
	}

	/**
	 * Get description from configuration.
	 *
	 * @param electionFromConfig
	 * @return
	 */
	private ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.ElectionDescriptionInformationType getDescriptionFromConfig(
			final ElectionInformationType electionFromConfig) {

		ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.ElectionDescriptionInformationType electionDescription = new ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.ElectionDescriptionInformationType();

		if (electionFromConfig != null && electionFromConfig.getElection() != null
				&& electionFromConfig.getElection().getElectionDescription() != null
				&& electionFromConfig.getElection().getElectionDescription().getElectionDescriptionInfo() != null && !electionFromConfig.getElection()
				.getElectionDescription().getElectionDescriptionInfo().isEmpty()) {

			List<ElectionDescriptionInfo> descList = new ArrayList<ElectionDescriptionInfo>();

			for (ElectionDescriptionInformationType.ElectionDescriptionInfo descFromConfig : electionFromConfig.getElection().getElectionDescription()
					.getElectionDescriptionInfo()) {

				ElectionDescriptionInfo descriptionInfo = new ElectionDescriptionInfo();
				// Description
				descriptionInfo.setElectionDescription(descFromConfig.getElectionDescription());
				// Short description
				if (descFromConfig.getElectionDescriptionShort() != null) {
					descriptionInfo.setElectionDescriptionShort(descFromConfig.getElectionDescriptionShort());
				}
				// Language
				LanguageType language = LanguageType.fromValue(descFromConfig.getLanguage().value());
				descriptionInfo.setLanguage(language);
				// Add to list
				descList.add(descriptionInfo);

			}
			electionDescription.setElectionDescriptionInfo(descList);
		}

		return electionDescription;
	}

	/**
	 * Set to electionResult the count of total accounted and unaccounted votes.
	 *
	 * @param election
	 * @param electionResult
	 */
	private void setCountOfVotesInElection(final CElection election, ElectionResultType electionResult) {

		if (election != null && electionResult != null) {
			// Unaccounted invalid always ZERO, according to US
			ResultDetailType unaccountedInvalidVotes = new ResultDetailType();
			BigInteger unaccountedInvalid = BigInteger.ZERO;
			unaccountedInvalidVotes.setTotal(unaccountedInvalid);
			electionResult.setCountOfUnaccountedInvalidBallots(unaccountedInvalidVotes);

			// Unaccounted blanks
			ResultDetailType unaccountedBlankVotes = new ResultDetailType();
			BigInteger unaccountedBlank = election.getBlankVotes() != null ? election.getBlankVotes() : BigInteger.ZERO;
			unaccountedBlankVotes.setTotal(unaccountedBlank);
			electionResult.setCountOfUnaccountedBlankBallots(unaccountedBlankVotes);

			// Unaccounted total
			ResultDetailType unaccountedTotalVotes = new ResultDetailType();
			BigInteger unaccountedTotal = unaccountedInvalid.add(unaccountedBlank);
			unaccountedTotalVotes.setTotal(unaccountedTotal);
			electionResult.setCountOfUnaccountedBallots(unaccountedTotalVotes);

			// Accounted total
			ResultDetailType accountedTotalVotes = new ResultDetailType();
			BigInteger accountedTotal = election.getAccountedVotes() != null ? election.getAccountedVotes() : BigInteger.ZERO;
			accountedTotalVotes.setTotal(accountedTotal);
			electionResult.setCountOfAccountedBallots(accountedTotalVotes);

			// Received votes
			ResultDetailType receivedVotes = new ResultDetailType();
			BigInteger received = unaccountedTotal.add(accountedTotal);
			receivedVotes.setTotal(received);
			electionResult.setCountOfReceivedBallotsTotal(receivedVotes);
		}
	}

	/**
	 * This method returns true if the election has alliance.
	 *
	 * @param electionConfig
	 * @return
	 */
	private boolean hasAlliance(final ElectionInformationType electionConfig) {

		boolean hasAlliance = false;

		if (electionConfig != null && electionConfig.getElection() != null
				&& electionConfig.getElection().getCandidateAccumulation().compareTo(BigInteger.ONE) == 0 && electionConfig.getList() != null
				&& !electionConfig.getList().isEmpty() && electionConfig.getCandidate() != null && !electionConfig.getCandidate().isEmpty()) {

			// Search in lists
			for (ListType list : electionConfig.getList()) {
				List<CandidatePositionType> candidatesWithSameId = new ArrayList<>();

				// Search repeated candidates in other lists
				if (list.getCandidatePosition() != null && !list.getCandidatePosition().isEmpty()) {
					list.getCandidatePosition().forEach(candOfList -> {

						electionConfig.getList().forEach(anotherList -> {
							if (anotherList.getListIdentification() != null && list.getListIdentification() != null && !anotherList
									.getListIdentification().equals(list.getListIdentification()) && anotherList.getCandidatePosition() != null) {
								anotherList.getCandidatePosition().forEach(candFromOhterList -> {
									if (candFromOhterList.getCandidateIdentification() != null && candOfList.getCandidateIdentification() != null
											&& candFromOhterList.getCandidateIdentification().equals(candOfList.getCandidateIdentification())) {
										candidatesWithSameId.add(candOfList);
									}
								});
							}
						});
					});
				}

				if (!candidatesWithSameId.isEmpty() && candidatesWithSameId.size() > 1) {
					hasAlliance = true;
				}
			}
		}

		return hasAlliance;
	}

}
