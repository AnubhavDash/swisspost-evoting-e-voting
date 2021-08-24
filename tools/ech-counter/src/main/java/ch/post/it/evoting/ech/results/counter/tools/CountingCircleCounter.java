/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.results.counter.tools;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.lang3.SerializationUtils;

import ch.post.it.evoting.ech.results.counter.model.dto.CCountingCircle;
import ch.post.it.evoting.ech.results.counter.model.dto.CElection;
import ch.post.it.evoting.ech.results.counter.model.dto.CVote;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.integration.sdf.BallotBoxType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.CountingCircleType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.Results;

public class CountingCircleCounter {

	VoteCounter voteCounter = new VoteCounter();

	ElectionCounter electionCounter = new ElectionCounter();

	/**
	 * Get the list of counting circles.
	 *
	 * @param eVotingDecrypt
	 * @return
	 */
	public List<CCountingCircle> getCountingCircleList(Configuration eVotingConfig, Results eVotingDecrypt) {

		LogHelper.log(LogAction.RESULT_COUNTING, "Starting to count counting circles", LogSeverity.DEBUG);

		List<CCountingCircle> countingCircles = new ArrayList<CCountingCircle>();
		// Search in ballot boxes of decrypt file
		for (BallotBoxType bb : eVotingDecrypt.getBallotsBox()) {
			if (bb.getBallotBoxIdentification() != null && bb.getCountingCircle() != null && !bb.getCountingCircle().isEmpty()) {
				// Search in counting circles of decrypt file
				for (CountingCircleType cc : bb.getCountingCircle()) {

					CCountingCircle countingCircle = createCountingCircle(cc, eVotingConfig);

					// Check if counting circle exists or not
					if (countingCircle != null && !countingCircles.isEmpty()) {
						CCountingCircle existingCC = getCountingCircleInList(countingCircle.getIdCountingCircle(), countingCircles);
						// If it exists, then it is added to the existing
						if (existingCC != null) {
							countingCircle = addCountingCircles(countingCircle, existingCC);
							addAnExistingCountingCircle(countingCircles, countingCircle);
						} else {
							countingCircles.add(countingCircle);
						}

					} else if (countingCircle != null && countingCircles.isEmpty()) {
						countingCircles.add(countingCircle);
					}

				}
			}
		}

		return countingCircles;
	}

	/**
	 * It returns the counting circle from the list with the given identifier or a null if it isn't in the list.
	 *
	 * @param idCountingCircle
	 * @param countingCircles
	 * @return
	 */
	private CCountingCircle getCountingCircleInList(String idCountingCircle, List<CCountingCircle> countingCircles) {

		CCountingCircle ccInList = null;

		if (countingCircles != null && !countingCircles.isEmpty()) {
			for (CCountingCircle cc : countingCircles) {
				if (cc.getIdCountingCircle().equals(idCountingCircle)) {
					ccInList = cc;
					break;
				}
			}
		}

		return ccInList;
	}

	/**
	 * Create a counting circle
	 *
	 * @param ccFromDecrypt
	 * @return
	 */
	private CCountingCircle createCountingCircle(CountingCircleType ccFromDecrypt, Configuration eVotingConfig) {

		LogHelper.log(LogAction.RESULT_COUNTING, "Starting to create counting circle", LogSeverity.DEBUG);

		CCountingCircle countingCircleResult = new CCountingCircle();

		countingCircleResult.setIdCountingCircle(ccFromDecrypt.getCountingCircleIdentification());

		VotingCardsCounter vcCounter = new VotingCardsCounter();
		countingCircleResult.setNumberOfVotingCards(vcCounter.getNumberOfVotingCards(ccFromDecrypt, eVotingConfig));

		if (ccFromDecrypt.getDomainOfInfluence() != null && !ccFromDecrypt.getDomainOfInfluence().isEmpty()) {

			List<CVote> votes = new ArrayList<>();
			List<CElection> elections = new ArrayList<>();

			ccFromDecrypt.getDomainOfInfluence().forEach(doi -> {
				// Create votes
				if (doi.getVote() != null && !doi.getVote().isEmpty()) {
					votes.addAll(voteCounter.getCVotes(doi.getVote(), eVotingConfig));
				}
				// Create elections
				if (doi.getElection() != null && !doi.getElection().isEmpty()) {
					elections.addAll(electionCounter.getCElections(doi.getElection(), eVotingConfig));
				}
			});

			countingCircleResult.setVotes(votes);
			countingCircleResult.setElections(elections);
		}

		return countingCircleResult;
	}

	/**
	 * Get the total of add the new counting circle to the existing one.
	 *
	 * @param newCC
	 * @param existingCC
	 * @return
	 */
	private CCountingCircle addCountingCircles(CCountingCircle newCC, CCountingCircle existingCC) {

		CCountingCircle addedCC = existingCC != null ? SerializationUtils.clone(existingCC) : new CCountingCircle();

		if (newCC != null) {
			// Set id of cc
			addedCC.setIdCountingCircle(newCC.getIdCountingCircle());
			// Set added votes
			if (newCC.getVotes() != null && !newCC.getVotes().isEmpty()) {
				addedCC.setVotes(voteCounter.addVotes(newCC.getVotes(), existingCC.getVotes()));
			}
			// Set added elections
			if (newCC.getElections() != null && !newCC.getElections().isEmpty()) {
				addedCC.setElections(electionCounter.addCElections(newCC.getElections(), existingCC.getElections()));
			}

			addedCC.setNumberOfVotingCards(newCC.getNumberOfVotingCards().add(existingCC.getNumberOfVotingCards()));
		}

		return addedCC;
	}

	/**
	 * Add an existing counting circle to list.
	 *
	 * @param ccList
	 * @param cc
	 */
	private void addAnExistingCountingCircle(List<CCountingCircle> ccList, CCountingCircle cc) {

		// Remove the previous counting circle and add the new one
		if (ccList != null && !ccList.isEmpty() && cc != null && cc.getIdCountingCircle() != null) {
			Iterator<CCountingCircle> it = ccList.iterator();
			while (it.hasNext()) {
				CCountingCircle item = it.next();
				if (item.getIdCountingCircle().equals(cc.getIdCountingCircle())) {
					it.remove();
				}
			}
			ccList.add(cc);
		}
	}

}
