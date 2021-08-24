/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.results.counter.tools;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.post.it.evoting.ech.results.counter.constants.CounterConstants;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VariantBallotType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.BallotElectionType;

public class Utils {

	/**
	 * Method to get the number of questions in a variant ballot
	 *
	 * @param variant
	 * @return the total number of questions for the ballot
	 */
	public int getNumberOfQuestionsInVariant(VariantBallotType variant) {

		int numberOfQuestions = 0;

		if (variant != null && variant.getStandardQuestion() != null) {
			numberOfQuestions += variant.getStandardQuestion().size();
		}

		if (variant != null && variant.getTieBreakQuestion() != null) {
			numberOfQuestions += variant.getTieBreakQuestion().size();
		}

		return numberOfQuestions;
	}

	/**
	 * Method to add two maps.
	 *
	 * @param map1
	 * @param map2
	 * @return
	 */
	public Map<String, BigInteger> addTwoMaps(Map<String, BigInteger> map1, Map<String, BigInteger> map2) {

		Map<String, BigInteger> totalMap = new HashMap<>();

		if (map1 == null && map2 != null) {
			totalMap = map2;
		} else if (map1 != null && map2 == null) {
			totalMap = map1;
		} else if (map1 != null && map2 != null) {
			// Searching in first map
			for (Map.Entry<String, BigInteger> entry1 : map1.entrySet()) {
				// When the key exists in both maps
				// then they are added
				if (map2.containsKey(entry1.getKey())) {
					totalMap.put(entry1.getKey(), entry1.getValue().add(map2.get(entry1.getKey())));
				} else {
					// If the key of first map doesn't
					// exist in second map, then the total
					// keeps the value of the first one.
					totalMap.put(entry1.getKey(), entry1.getValue());
				}
			}

			// Searching for keys in second map
			// that they are not in first map.
			for (Map.Entry<String, BigInteger> entry2 : map2.entrySet()) {
				if (!totalMap.containsKey(entry2.getKey())) {
					totalMap.put(entry2.getKey(), entry2.getValue());
				}
			}
		}

		return totalMap;
	}

	/**
	 * Add two big integer.
	 *
	 * @param b1
	 * @param b2
	 * @return
	 */
	public BigInteger addTwoBigIntegers(BigInteger b1, BigInteger b2) {

		if (b1 == null && b2 == null) {
			return null;
		} else if (b1 == null) {
			return b2;
		} else if (b2 == null) {
			return b1;
		} else {
			return b1.add(b2);
		}

	}

	/**
	 * This method returns the configured candidates in list.
	 *
	 * @param eVotingConfig
	 * @param idParty
	 * @return
	 */
	public List<String> getUnchangedCandidatesOfListFromConfig(final ElectionInformationType electionFromConfig, final String idParty) {

		List<String> unchangedCandidates = null;

		if (electionFromConfig != null && electionFromConfig.getList() != null && !electionFromConfig.getList().isEmpty()) {

			unchangedCandidates = new ArrayList<String>();

			// Search in lists
			Optional<ListType> opList = electionFromConfig.getList().stream()
					.filter(l -> l.getListIdentification() != null && l.getListIdentification().equals(idParty)).findFirst();
			if (opList.isPresent()) {
				// Get candidates of list
				unchangedCandidates.addAll(opList.get().getCandidatePosition().stream().map(c -> c.getCandidateListIdentification())
						.collect(Collectors.toList()));
			}
		}

		return unchangedCandidates;
	}

	/**
	 * This method returns true if the voted list is a modified list.
	 *
	 * @param unchangedCandidates
	 * @param chosenCandidateListIdentification
	 * @param chosenWriteIns
	 * @param blankCandidates
	 * @return
	 */
	public boolean isAModifiedList(List<String> unchangedCandidates, List<String> chosenCandidateListIdentification, List<String> chosenWriteIns,
			List<String> blankCandidates) {

		boolean isModified = true;

		if (unchangedCandidates != null && !unchangedCandidates.isEmpty() && chosenCandidateListIdentification != null
				&& !chosenCandidateListIdentification.isEmpty() && (chosenWriteIns == null || chosenWriteIns.isEmpty())) {

			int validSizeOfChosenList = chosenCandidateListIdentification.size();
			// It there is any blank candidate in chosen list, it must be
			// removed
			// to compare it with the original list
			for (String chosenCandidate : chosenCandidateListIdentification) {
				for (String blankCandidate : blankCandidates) {
					if (chosenCandidate.equals(blankCandidate)) {
						validSizeOfChosenList--;
					}
				}
			}
			if (unchangedCandidates.size() == validSizeOfChosenList && chosenCandidateListIdentification.containsAll(unchangedCandidates)) {
				isModified = false;
			}
		}

		return isModified;
	}

	/**
	 * This method returns true if the given ballot is the blank list with blank candidates.
	 *
	 * @param eVotingConfig
	 * @param electionId
	 * @param ballot
	 * @return
	 */
	public boolean isTheBlankListWithBlankCandidate(final ElectionInformationType electionFromConfig, BallotElectionType ballot) {

		boolean isABlankVote = false;

		// Search blank list
		ListType blankList = null;
		if (electionFromConfig != null && electionFromConfig.getList() != null && !electionFromConfig.getList().isEmpty()) {
			Optional<ListType> opBlankList = electionFromConfig.getList().stream().filter(l -> l.isListEmpty()).findFirst();
			if (opBlankList.isPresent()) {
				blankList = opBlankList.get();
			}
		}

		if (ballot.getChosenListIdentification() != null && !blankList.getListIdentification().equals(ballot.getChosenListIdentification())) {
			isABlankVote = false;
		} else if (blankList != null && ballot != null && ballot.getChosenCandidateListIdentification() != null && !ballot
				.getChosenCandidateListIdentification().isEmpty()) {
			// Search blank candidates
			List<String> blankCandidates = blankList.getCandidatePosition().stream().map(c -> c.getCandidateListIdentification())
					.collect(Collectors.toList());
			if (!blankCandidates.isEmpty() && blankCandidates.size() == ballot.getChosenCandidateListIdentification().size() && ballot
					.getChosenCandidateListIdentification().containsAll(blankCandidates)) {
				isABlankVote = true;
			}

		}

		return isABlankVote;
	}

	/**
	 * It returns true if the given list is a blank list. It returns false when the given list is not a blank list.
	 *
	 * @param electionFromConfig
	 * @param ballot
	 * @return
	 */
	public boolean isABlankList(final ElectionInformationType electionFromConfig, final BallotElectionType ballot) {

		boolean blankList = false;

		if (electionFromConfig != null && ballot != null && ballot.getChosenListIdentification() != null) {

			// Search blank list
			Optional<ListType> opBlankList = electionFromConfig.getList().stream().filter(l -> l.isListEmpty()).findFirst();

			if (opBlankList.isPresent() && opBlankList.get().getListIdentification() != null && opBlankList.get().getListIdentification()
					.equals(ballot.getChosenListIdentification())) {
				blankList = true;
			}
		}

		return blankList;
	}

	/**
	 * Get blank candidates of given election.
	 *
	 * @param electionFromConfig
	 * @return
	 */
	public List<String> getBlankCandidates(final ElectionInformationType electionFromConfig) {

		List<String> blankCandidates = new ArrayList<>();

		if (electionFromConfig != null) {
			// Search blank list
			Optional<ListType> opBlankList = electionFromConfig.getList().stream().filter(l -> l.isListEmpty()).findFirst();

			if (opBlankList.isPresent() && opBlankList.get().getCandidatePosition() != null && !opBlankList.get().getCandidatePosition().isEmpty()) {
				opBlankList.get().getCandidatePosition()
						.forEach(blankCandidate -> blankCandidates.add(blankCandidate.getCandidateListIdentification()));
			}
		}

		return blankCandidates;
	}

	/**
	 * This method updates the map, adding one vote to given key.
	 *
	 * @param mapToModify
	 * @param key
	 */
	public void updateMap(Map<String, BigInteger> mapToModify, String key) {

		if (mapToModify != null) {
			if (mapToModify.containsKey(key)) {
				mapToModify.put(key, mapToModify.get(key).add(BigInteger.ONE));
			} else {
				mapToModify.put(key, BigInteger.ONE);
			}
		}
	}

	/**
	 * This method returns the identification of writeIns
	 *
	 * @param lastWriteIn
	 * @return
	 */
	public String getWriteInsIdentification(final int lastWriteIn) {

		String writeInsId = CounterConstants.WRITE_INS_IDENTIFICATION;

		writeInsId += String.format(CounterConstants.WRITE_INS_FORMAT, lastWriteIn + 1);

		return writeInsId;
	}
}
