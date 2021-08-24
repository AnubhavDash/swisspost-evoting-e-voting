/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.results.counter.tools;

import static java.util.Collections.replaceAll;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ch.post.it.evoting.ech.results.counter.constants.CounterConstants;
import ch.post.it.evoting.ech.results.counter.model.dto.CElection;
import ch.post.it.evoting.ech.results.counter.model.dto.WriteInsDTO;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.BallotElectionType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.ElectionType;

public class ElectionCounter {

	private Utils utils = new Utils();

	private CandidateCounter candidateCounter = new CandidateCounter();

	/**
	 * @param electionListFromDecrypt
	 * @param eVotingConfig
	 * @return
	 */
	public List<CElection> getCElections(List<ElectionType> electionListFromDecrypt, Configuration eVotingConfig) {

		LogHelper.log(LogAction.RESULT_COUNTING, "Counting elections", LogSeverity.DEBUG);

		List<CElection> electionList = new ArrayList<>();

		if (electionListFromDecrypt != null && !electionListFromDecrypt.isEmpty()) {

			electionListFromDecrypt.forEach(election -> electionList
					.add(createElection(election, eVotingConfig, isProportional(eVotingConfig, election.getElectionIdentification()))));
		}

		return electionList;
	}

	/**
	 * @param newElections
	 * @param existingElections
	 * @return
	 */
	public List<CElection> addCElections(List<CElection> newElections, List<CElection> existingElections) {

		LogHelper.log(LogAction.RESULT_COUNTING, "Add elections to existing elections", LogSeverity.DEBUG);

		List<CElection> addedElections = existingElections != null ? new ArrayList<>(existingElections) : new ArrayList<>();

		if (newElections != null && !newElections.isEmpty()) {
			for (CElection newElection : newElections) {
				CElection existingElection = getElectionFromId(newElection.getIdElection(), addedElections);

				if (existingElection == null) {
					addedElections.add(newElection);
				} else {
					replaceAll(addedElections, existingElection, addTwoElections(newElection, existingElection));
				}
			}
		}

		return addedElections;
	}

	/**
	 * @param electionFromDecrypt
	 * @param eVotingConfig
	 * @param isProportional
	 * @return
	 */
	private CElection createElection(ElectionType electionFromDecrypt, Configuration eVotingConfig, Boolean isProportional) {

		CElection election = new CElection();

		// Initialize maps for candidates
		Map<String, BigInteger> unchangedCandidates = new HashMap<>();
		Map<String, BigInteger> changedCandidates = new HashMap<>();
		Map<String, BigInteger> candidatesTotal = new HashMap<>();
		List<WriteInsDTO> writeInsCandidates = new ArrayList<>();

		// Initialize maps for lists
		Map<String, BigInteger> changedBallotsLists = new HashMap<>();
		Map<String, BigInteger> candidateVotesLists = new HashMap<>();
		Map<String, BigInteger> additionalVotesLists = new HashMap<>();

		// Initialize variables for election
		Map<String, BigInteger> electionDataMap = new HashMap<String, BigInteger>();

		if (electionFromDecrypt != null && electionFromDecrypt.getElectionIdentification() != null && isProportional != null) {

			// Set id of election
			election.setIdElection(electionFromDecrypt.getElectionIdentification());

			// Get election from config
			ElectionInformationType electionFromConfig = getElectionFromConfigFromId(electionFromDecrypt.getElectionIdentification(), eVotingConfig);
			if (electionFromConfig != null) {

				calculateVotes(electionFromDecrypt, electionFromConfig, isProportional, unchangedCandidates, changedCandidates, candidatesTotal,
						changedBallotsLists, candidateVotesLists, additionalVotesLists, electionDataMap, writeInsCandidates);

				// Set candidates properties
				election.setUnchangedCandidates(unchangedCandidates);
				election.setChangedCandidates(changedCandidates);
				election.setCandidatesTotal(candidatesTotal);
				election.setWriteInsCandidates(writeInsCandidates);
				// Set lists properties
				election.setChangedBallotsLists(changedBallotsLists);
				election.setCandidateVotesLists(candidateVotesLists);
				election.setAdditionalVotesLists(additionalVotesLists);
				// Set election properties
				if (electionDataMap.containsKey(CounterConstants.BLANK_VOTES)) {
					election.setBlankVotes(electionDataMap.get(CounterConstants.BLANK_VOTES));
				}
				if (electionDataMap.containsKey(CounterConstants.ACCOUNTED_VOTES)) {
					election.setAccountedVotes(electionDataMap.get(CounterConstants.ACCOUNTED_VOTES));
				}
				if (electionDataMap.containsKey(CounterConstants.CHANGED_BALLOTS_WITH_PA)) {
					election.setChangedBallotsWithPartyAffiliation(electionDataMap.get(CounterConstants.CHANGED_BALLOTS_WITH_PA));
				}
				if (electionDataMap.containsKey(CounterConstants.CHANGED_BALLOTS_WITHOUT_PA)) {
					election.setChangedBallotsWithoutPartyAffiliation(electionDataMap.get(CounterConstants.CHANGED_BALLOTS_WITHOUT_PA));
				}
				if (electionDataMap.containsKey(CounterConstants.EMPTY_VOTES_IN_CHANGED_BALLOTS_WITHOUT_PA)) {
					election.setEmptyVotesOfChangedBallotsWithoutPartyAffiliation(
							electionDataMap.get(CounterConstants.EMPTY_VOTES_IN_CHANGED_BALLOTS_WITHOUT_PA));
				}
			}

		}

		return election;
	}

	/**
	 * Calculate all needed votes for ech0110.
	 *
	 * @param electionFromDecrypt
	 * @param electionFromConfig
	 * @param isProportional
	 * @param unchangedCandidates
	 * @param changedCandidates
	 * @param candidatesTotal
	 * @param changedBallotsLists
	 * @param candidateVotesLists
	 * @param additionalVotesLists
	 * @param blankVotes
	 * @param accountedVotes
	 * @param changedBallotsWithPartyAffiliation
	 * @param changedBallotsWithoutPartyAffiliation
	 * @param emptyVotesOfChangedBallotsWithoutPartyAffiliation
	 */
	private void calculateVotes(final ElectionType electionFromDecrypt, final ElectionInformationType electionFromConfig,
			final Boolean isProportional, Map<String, BigInteger> unchangedCandidates, Map<String, BigInteger> changedCandidates,
			Map<String, BigInteger> candidatesTotal, Map<String, BigInteger> changedBallotsLists, Map<String, BigInteger> candidateVotesLists,
			Map<String, BigInteger> additionalVotesLists, Map<String, BigInteger> electionDataMap, List<WriteInsDTO> writeInsCandidates) {

		if (electionFromConfig != null && electionFromDecrypt.getBallot() != null && !electionFromDecrypt.getBallot().isEmpty()) {

			List<String> blankList = utils.getBlankCandidates(electionFromConfig);

			// Search in ballots
			for (BallotElectionType ballot : electionFromDecrypt.getBallot()) {

				boolean isBlankVote = utils.isTheBlankListWithBlankCandidate(electionFromConfig, ballot);

				// Check if it is a blank vote
				if (isBlankVote) {
					utils.updateMap(electionDataMap, CounterConstants.BLANK_VOTES);
				} else {
					utils.updateMap(electionDataMap, CounterConstants.ACCOUNTED_VOTES);

					if (ballot.getChosenListIdentification() != null) {
						// Lists & candidates

						// Get the original list from config
						List<String> unchangedList = utils
								.getUnchangedCandidatesOfListFromConfig(electionFromConfig, ballot.getChosenListIdentification());

						// Check if the voted ballot is a modified list
						boolean modifiedList = utils.isAModifiedList(unchangedList, ballot.getChosenCandidateListIdentification(),
								ballot.getChosenWriteInsCandidateValue(), blankList);

						// Check if is a blank list
						boolean isBlankList = utils.isABlankList(electionFromConfig, ballot);

						// Update map for candidate votes
						candidateCounter.updateMapForCandidateVotes(ballot, electionFromConfig, modifiedList, isProportional, isBlankList,
								unchangedCandidates, changedCandidates, candidatesTotal, candidateVotesLists, additionalVotesLists, electionDataMap,
								writeInsCandidates);

						if (isProportional) {

							if (modifiedList) {
								utils.updateMap(changedBallotsLists, ballot.getChosenListIdentification());
								if (!isBlankList) {
									utils.updateMap(electionDataMap, CounterConstants.CHANGED_BALLOTS_WITH_PA);
								}
							}
							if (isBlankList) {
								utils.updateMap(electionDataMap, CounterConstants.CHANGED_BALLOTS_WITHOUT_PA);
							}
						}
					} else {
						// Only candidates
						// Update map for candidate votes
						candidateCounter.updateMapForCandidateVotes(ballot, candidatesTotal, writeInsCandidates);
					}
				}
			}
		}

	}

	/**
	 * This methods returns true if the given election is proportional, it returns false if the election is majority or it returns null if it is not
	 * proportional or majority.
	 *
	 * @param eVotingConfig
	 * @param electionId
	 * @return
	 */
	private Boolean isProportional(final Configuration eVotingConfig, final String electionId) {

		Boolean isProportional = null;

		if (eVotingConfig != null && eVotingConfig.getContest() != null && eVotingConfig.getContest().getElectionInformation() != null
				&& !eVotingConfig.getContest().getElectionInformation().isEmpty()) {
			// Search given election
			Optional<ElectionInformationType> opElection = eVotingConfig.getContest().getElectionInformation().stream()
					.filter(e -> e.getElection() != null && e.getElection().getElectionIdentification() != null && e.getElection()
							.getElectionIdentification().equals(electionId)).findFirst();
			if (opElection.isPresent() && opElection.get().getElection().getTypeOfElection().equals(Constants.TYPE_PROPORTIONAL)) {
				isProportional = true;
			} else if (opElection.isPresent() && opElection.get().getElection().getTypeOfElection().equals(Constants.TYPE_MAJORAL)) {
				isProportional = false;
			}
		}

		return isProportional;
	}

	/**
	 * This method returns the found election in the given list that has the same idElection. If it is not found the mothod returns null.
	 *
	 * @param idElection
	 * @param elections
	 * @return
	 */
	private CElection getElectionFromId(String idElection, List<CElection> elections) {
		if (elections != null && !elections.isEmpty() && idElection != null) {
			return elections.stream().filter(election -> election.getIdElection().equals(idElection)).findFirst().orElse(null);
		}
		return null;
	}

	/**
	 * This method returns the found election in the configuration object with the given identification.
	 *
	 * @param electionId
	 * @param eVotingConfig
	 * @return
	 */
	private ElectionInformationType getElectionFromConfigFromId(final String electionId, final Configuration eVotingConfig) {

		ElectionInformationType electionFromConfig = null;

		if (eVotingConfig != null && eVotingConfig.getContest() != null && eVotingConfig.getContest().getElectionInformation() != null
				&& !eVotingConfig.getContest().getElectionInformation().isEmpty()) {

			// Search given election
			Optional<ElectionInformationType> opElection = eVotingConfig.getContest().getElectionInformation().stream()
					.filter(e -> e.getElection() != null && e.getElection().getElectionIdentification() != null && e.getElection()
							.getElectionIdentification().equals(electionId)).findFirst();
			if (opElection.isPresent()) {
				electionFromConfig = opElection.get();
			}
		}

		return electionFromConfig;
	}

	/**
	 * Add two given elections.
	 *
	 * @param election1
	 * @param election2
	 * @return
	 */
	private CElection addTwoElections(CElection election1, CElection election2) {

		CElection totalElection = null;

		if (election1 != null && election2 != null) {
			totalElection = new CElection();
			totalElection.setIdElection(election1.getIdElection());

			// Add candidate maps
			Map<String, BigInteger> totalUnchangedMap = utils.addTwoMaps(election1.getUnchangedCandidates(), election2.getUnchangedCandidates());

			Map<String, BigInteger> totalChangedMap = utils.addTwoMaps(election1.getChangedCandidates(), election2.getChangedCandidates());

			Map<String, BigInteger> totalCandidatesMap = utils.addTwoMaps(election1.getCandidatesTotal(), election2.getCandidatesTotal());

			List<WriteInsDTO> totalWriteInsList = election1.getWriteInsCandidates();
			totalWriteInsList.addAll(election2.getWriteInsCandidates());

			// Add list maps
			Map<String, BigInteger> totalChangedBallots = utils.addTwoMaps(election1.getChangedBallotsLists(), election2.getChangedBallotsLists());

			Map<String, BigInteger> totalCandidateVotesList = utils
					.addTwoMaps(election1.getCandidateVotesLists(), election2.getCandidateVotesLists());

			Map<String, BigInteger> totalAdditionalVotes = utils.addTwoMaps(election1.getAdditionalVotesLists(), election2.getAdditionalVotesLists());

			// Add votes of data election
			BigInteger blankVotes = utils.addTwoBigIntegers(election1.getBlankVotes(), election2.getBlankVotes());
			BigInteger accountedVotes = utils.addTwoBigIntegers(election1.getAccountedVotes(), election2.getAccountedVotes());
			BigInteger changedBallotsWithPartyAffiliation = utils
					.addTwoBigIntegers(election1.getChangedBallotsWithPartyAffiliation(), election2.getChangedBallotsWithPartyAffiliation());
			BigInteger changedBallotsWithoutPartyAffiliation = utils
					.addTwoBigIntegers(election1.getChangedBallotsWithoutPartyAffiliation(), election2.getChangedBallotsWithoutPartyAffiliation());
			BigInteger emptyVotesOfChangedBallotsWithoutPartyAffiliation = utils
					.addTwoBigIntegers(election1.getEmptyVotesOfChangedBallotsWithoutPartyAffiliation(),
							election2.getEmptyVotesOfChangedBallotsWithoutPartyAffiliation());

			// Set info for elections
			totalElection.setBlankVotes(blankVotes);
			totalElection.setAccountedVotes(accountedVotes);
			totalElection.setChangedBallotsWithPartyAffiliation(changedBallotsWithPartyAffiliation);
			totalElection.setChangedBallotsWithoutPartyAffiliation(changedBallotsWithoutPartyAffiliation);
			totalElection.setEmptyVotesOfChangedBallotsWithoutPartyAffiliation(emptyVotesOfChangedBallotsWithoutPartyAffiliation);

			// Set maps for candidates
			totalElection.setCandidatesTotal(totalCandidatesMap);
			totalElection.setChangedCandidates(totalChangedMap);
			totalElection.setUnchangedCandidates(totalUnchangedMap);
			totalElection.setWriteInsCandidates(totalWriteInsList);

			// Set maps for lists
			totalElection.setChangedBallotsLists(totalChangedBallots);
			totalElection.setCandidateVotesLists(totalCandidateVotesList);
			totalElection.setAdditionalVotesLists(totalAdditionalVotes);
		}

		return totalElection;
	}

}
