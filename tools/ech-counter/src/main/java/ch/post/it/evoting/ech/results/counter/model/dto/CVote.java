/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.results.counter.model.dto;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import ch.post.it.evoting.ech.results.counter.tools.Utils;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.BallotType;

public class CVote implements Serializable {

	private static final long serialVersionUID = 3322225703L;

	private String idVote;

	private Map<String, BigInteger> votesToAnswersById;

	private List<CBallot> ballotResultList = new ArrayList<>();

	/**
	 * @return the idVote
	 */
	public String getIdVote() {
		return idVote;
	}

	/**
	 * @param idVote the idVote to set
	 */
	public void setIdVote(String idVote) {
		this.idVote = idVote;
	}

	/**
	 * @return the votesToAnswersById
	 */
	public Map<String, BigInteger> getVotesToAnswersById() {
		return votesToAnswersById;
	}

	/**
	 * @param votesToAnswersById the votesToAnswersById to set
	 */
	public void setVotesToAnswersById(Map<String, BigInteger> votesToAnswersById) {
		this.votesToAnswersById = votesToAnswersById;
	}

	public List<CBallot> getBallotResultList() {
		return ballotResultList;
	}

	/**
	 * Set ballot result list
	 *
	 * @param ballotResultList
	 */
	public void setBallotResultList(final List<CBallot> ballotResultList) {
		this.ballotResultList = ballotResultList;
	}

	/**
	 * Method to add one invalid blank vote.
	 *
	 * @param ballotId
	 */
	public void addInvalidBlankVote(String ballotId) {
		addInvalidBlank(ballotId, BigInteger.ONE);
	}

	/**
	 * Method to add invalid blank votes to the ballot result
	 *
	 * @param ballotId
	 * @param votesToAdd
	 */
	private void addInvalidBlank(String ballotId, BigInteger votesToAdd) {

		for (CBallot ballot : getBallotResultList()) {
			if (ballot.getId().equals(ballotId)) {
				ballot.setTotalInvalidBlanks(ballot.getTotalInvalidBlanks().add(votesToAdd));
				break;
			}
		}
	}

	/**
	 * Add to this Vote the given one.
	 *
	 * @param vote
	 */
	public void addVote(CVote vote) {

		Utils utils = new Utils();

		if (vote != null) {

			// Add in ballots of vote1, ballots from vote2
			addBallotResults(vote.getBallotResultList());

			Map<String, BigInteger> totalMap = utils.addTwoMaps(getVotesToAnswersById(), vote.getVotesToAnswersById());

			if (totalMap != null) {
				setVotesToAnswersById(totalMap);
			}
		}
	}

	/**
	 * Method to add the given ballotResult to the current one.
	 *
	 * @param ballotResultList
	 */
	public void addBallotResults(List<CBallot> ballotResultList) {

		if (ballotResultList != null && !ballotResultList.isEmpty()) {
			List<String> ballotIds = getBallotResultList().stream().map(b -> b.getId()).collect(Collectors.toList());

			for (CBallot ballotToAdd : ballotResultList) {
				// If ballots exists add the votes to the existing one
				if (ballotIds.contains(ballotToAdd.getId())) {
					addInvalidBlank(ballotToAdd.getId(), ballotToAdd.getTotalInvalidBlanks());
					// If ballot does not exist add to list
				} else {
					getBallotResultList().add(ballotToAdd);
				}
			}
		}

	}

	/**
	 * Method to create the ballot result list from the ballotList
	 *
	 * @param ballotList
	 * @return the list of ballot results
	 */
	public void generateBallotResultList(List<BallotType> ballotList) {

		for (BallotType ballot : ballotList) {

			CBallot cBallot = new CBallot();
			cBallot.setId(ballot.getBallotIdentification());
			cBallot.setTotalInvalidBlanks(BigInteger.ZERO);
			getBallotResultList().add(cBallot);
		}
	}

	/**
	 * This method checks if the vote has not votes.
	 *
	 * @return emptyVote
	 */
	public boolean isEmptyVote() {

		boolean emptyVote = false;

		if (votesToAnswersById == null && ballotResultList.isEmpty()) {
			emptyVote = true;
		}
		return emptyVote;
	}
}
