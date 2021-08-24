/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.results.counter.tools;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ch.post.it.evoting.ech.results.counter.constants.CounterConstants;
import ch.post.it.evoting.ech.results.counter.model.dto.WriteInsDTO;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidatePositionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.BallotElectionType;

public class CandidateCounter {

	private Utils utils = new Utils();

	/**
	 * Update the given maps for candidate votes.
	 *
	 * @param ballotFromDecrypt
	 * @param modifiedList
	 * @param electionFromConfig
	 * @param unchangedCandidates
	 * @param changedCandidates
	 * @param candidatesTotal
	 */
	public void updateMapForCandidateVotes(final BallotElectionType ballotFromDecrypt, final ElectionInformationType electionFromConfig,
			final boolean modifiedList, final Boolean isProportional, final boolean isBlankList, Map<String, BigInteger> unchangedCandidates,
			Map<String, BigInteger> changedCandidates, Map<String, BigInteger> candidatesTotal, Map<String, BigInteger> candidateVotesLists,
			Map<String, BigInteger> additionalVotesLists, Map<String, BigInteger> electionDataMap, List<WriteInsDTO> writeInsCandidates) {

		if (ballotFromDecrypt != null && ballotFromDecrypt.getChosenCandidateListIdentification() != null
				&& ballotFromDecrypt.getChosenListIdentification() != null && isProportional != null) {

			ballotFromDecrypt.getChosenCandidateListIdentification().forEach(c -> {

				boolean isBlankCandidate = isABlankCandidate(electionFromConfig, c);

				if (!isBlankCandidate) {
					// If the ballot is modified
					if (modifiedList) {
						String key = c + CounterConstants.SEPARATOR_CHANGED_CANDIDATES + ballotFromDecrypt.getChosenListIdentification();
						utils.updateMap(changedCandidates, key);
						// If the ballot is not modified
					} else {
						utils.updateMap(unchangedCandidates, c);
					}

					// Count number of chosen candidates in list
					if (isProportional) {
						String key = getListIdentificationFromCandidate(electionFromConfig, c);
						utils.updateMap(candidateVotesLists, key);
					}

					// Set totals of candidates
					utils.updateMap(candidatesTotal, c);
				} else {
					// Count number of blank candidates to list
					if (isProportional && !isBlankList) {
						utils.updateMap(additionalVotesLists, ballotFromDecrypt.getChosenListIdentification());
					} else if (isProportional && isBlankList) {
						// Count number of blank candidates to blank list
						utils.updateMap(electionDataMap, CounterConstants.EMPTY_VOTES_IN_CHANGED_BALLOTS_WITHOUT_PA);
					}
				}
			});

			if (ballotFromDecrypt.getChosenWriteInsCandidateValue() != null && !ballotFromDecrypt.getChosenWriteInsCandidateValue().isEmpty()) {

				ballotFromDecrypt.getChosenWriteInsCandidateValue().forEach(writeIns -> {

					// Update map of writeIns
					updateWriteInsMap(writeInsCandidates, writeIns, ballotFromDecrypt.getChosenListIdentification());

				});
			}

		}
	}

	/**
	 * Update map for candidates when Only Candidates happens.
	 *
	 * @param ballotFromDecrypt
	 * @param candidatesTotal
	 * @param writeInsCandidates
	 */
	public void updateMapForCandidateVotes(final BallotElectionType ballotFromDecrypt, Map<String, BigInteger> candidatesTotal,
			List<WriteInsDTO> writeInsCandidates) {

		if (ballotFromDecrypt != null && ballotFromDecrypt.getChosenListIdentification() == null
				&& ballotFromDecrypt.getChosenCandidateIdentification() != null && !ballotFromDecrypt.getChosenCandidateIdentification().isEmpty()) {

			// Modify map
			ballotFromDecrypt.getChosenCandidateIdentification().forEach(c -> utils.updateMap(candidatesTotal, c));
		}
		// Write Ins
		if (ballotFromDecrypt != null && ballotFromDecrypt.getChosenWriteInsCandidateValue() != null && !ballotFromDecrypt
				.getChosenWriteInsCandidateValue().isEmpty()) {
			ballotFromDecrypt.getChosenWriteInsCandidateValue().forEach(writeIns -> {
				// Update map of writeIns
				updateWriteInsMap(writeInsCandidates, writeIns, ballotFromDecrypt.getChosenListIdentification());
			});
		}
	}

	/**
	 * This method returns true if given candidate is a blank candidate.
	 *
	 * @param electionFromConfig
	 * @param candidateListIdentification
	 * @return
	 */
	private boolean isABlankCandidate(final ElectionInformationType electionFromConfig, final String candidateListIdentification) {

		boolean isABlankCandidate = false;

		if (electionFromConfig != null && candidateListIdentification != null) {

			// Search blank list
			Optional<ListType> opBlankList = electionFromConfig.getList().stream().filter(l -> l.isListEmpty()).findFirst();
			if (opBlankList.isPresent()) {

				// Search blank candidate
				Optional<CandidatePositionType> opBlankCandidate = opBlankList.get().getCandidatePosition().stream()
						.filter(c -> c.getCandidateListIdentification() != null && c.getCandidateListIdentification()
								.equals(candidateListIdentification)).findFirst();
				if (opBlankCandidate.isPresent()) {
					isABlankCandidate = true;
				}
			}
		}

		return isABlankCandidate;
	}

	/**
	 * Put the new writeIns in the map.
	 *
	 * @param writeInsList
	 * @param writeIns
	 * @param listIdentification
	 */
	private void updateWriteInsMap(List<WriteInsDTO> writeInsList, String writeIns, String listIdentification) {

		if (writeIns != null && writeInsList != null) {
			WriteInsDTO candWriteIns = new WriteInsDTO();

			int lastId = writeInsList.size();
			String idToWriteIns = utils.getWriteInsIdentification(lastId);
			candWriteIns.setWriteInsId(idToWriteIns);
			candWriteIns.setWriteInsValue(writeIns);
			if (listIdentification != null) {
				candWriteIns.setListIdentification(listIdentification);
			}
			writeInsList.add(candWriteIns);
		}
	}

	/**
	 * This method returns the list identification of given candidate.
	 *
	 * @param electionInformation
	 * @param candidateListIdentification
	 * @return
	 */
	private String getListIdentificationFromCandidate(final ElectionInformationType electionInformation, final String candidateListIdentification) {

		String listIdentification = null;

		if (electionInformation != null && electionInformation.getList() != null && !electionInformation.getList().isEmpty()) {
			for (ListType list : electionInformation.getList()) {
				if (list.getCandidatePosition() != null && !list.getCandidatePosition().isEmpty()) {
					Optional<CandidatePositionType> opCand = list.getCandidatePosition().stream()
							.filter(c -> c.getCandidateListIdentification() != null && c.getCandidateListIdentification()
									.equals(candidateListIdentification)).findFirst();
					if (opCand.isPresent()) {
						listIdentification = list.getListIdentification();
					}
				}
			}
		}
		return listIdentification;
	}

}
