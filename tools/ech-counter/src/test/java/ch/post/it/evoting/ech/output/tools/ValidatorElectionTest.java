/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.output.tools;

import java.math.BigInteger;

import org.junit.Assert;

import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CandidateListResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CandidateResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CountingCircleResultsType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ElectionResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ListResultsType;

public class ValidatorElectionTest {

	private UtilsTest utils = new UtilsTest();

	/**
	 * Validate valid voting cards.
	 *
	 * @param cc
	 * @param ccId
	 * @param electionId
	 * @param expectedVotingCard
	 * @param expectedVoterInfo
	 */
	public void validateVotingCards(final CountingCircleResultsType cc, final BigInteger expectedVotingCard) {

		// test received voting card
		BigInteger votingCards = utils.getVotingCardsFromElection(cc);
		Assert.assertEquals(expectedVotingCard, votingCards);

	}

	/**
	 * Validate generic fields of election
	 *
	 * @param election
	 * @param expectedAccountedBallot
	 * @param expectedUnaccountedBallot
	 */
	public void validateElection(final ElectionResultType election, final BigInteger expectedVoterInfo, final BigInteger expectedAccountedBallot,
			final BigInteger expectedUnaccountedBallot) {

		// test voters in cc
		BigInteger voterInformation = utils.getCountOfVotersInformation(election);
		Assert.assertEquals(expectedVoterInfo, voterInformation);
		// test accounted ballot
		BigInteger accountedBallot = utils.getCountOfAccountedBallots(election);
		Assert.assertEquals(expectedAccountedBallot, accountedBallot);
		// test unaccounted ballot
		BigInteger unAccountedBallot = utils.getCountOfUnAccountedBallots(election);
		Assert.assertEquals(expectedUnaccountedBallot, unAccountedBallot);
	}

	/**
	 * Validate generic fields of proportional election.
	 *
	 * @param election
	 * @param expectedChangedPartyAffiliation
	 * @param expectedChangedWithoutPartyAffiliation
	 * @param expectedEmptyVotesFromWithoutPA
	 */
	public void validateProportional(final ElectionResultType election, final BigInteger expectedChangedPartyAffiliation,
			final BigInteger expectedChangedWithoutPartyAffiliation, final BigInteger expectedEmptyVotesFromWithoutPA) {

		// test changed ballots with party affiliation
		BigInteger changedPartyAffiliation = utils.getChangedBallotsWithPartyAffiliation(election);
		Assert.assertEquals(expectedChangedPartyAffiliation, changedPartyAffiliation);

		// test changed ballots without party affiliation
		BigInteger changedWithoutPartyAffiliation = utils.getChangedBallotsWithoutPartyAffiliation(election);
		Assert.assertEquals(expectedChangedWithoutPartyAffiliation, changedWithoutPartyAffiliation);

		// test empty votes from ballots without party affiliation
		BigInteger emptyVotesFromWithoutPA = utils.getEmptyVotesInBallotsWithoutPartyAffiliation(election);
		Assert.assertEquals(expectedEmptyVotesFromWithoutPA, emptyVotesFromWithoutPA);
	}

	/**
	 * Validate fields for given list.
	 *
	 * @param list
	 * @param expectedChangedBallots
	 * @param expectedCandidateVotes
	 * @param expectedAdditionalVotes
	 */
	public void validateListOfProportional(final ListResultsType list, final BigInteger expectedChangedBallots,
			final BigInteger expectedCandidateVotes, final BigInteger expectedAdditionalVotes) {

		// test changed ballots for list
		BigInteger changedBallots = utils.getChangedBallotsForList(list);
		Assert.assertEquals(expectedChangedBallots, changedBallots);

		// test votes to candidate
		BigInteger candidateVotes = utils.getCountOfCandidateForList(list);
		Assert.assertEquals(expectedCandidateVotes, candidateVotes);

		// test additional votes
		BigInteger additionalVotes = utils.getCountOfAdditionalVotesForList(list);
		Assert.assertEquals(expectedAdditionalVotes, additionalVotes);
	}

	/**
	 * This method validate fields for given candidate and ballots from given list.
	 *
	 * @param candidate
	 * @param listId
	 * @param expectedUnchangedVotes
	 * @param expectedChangedVotes
	 * @param expectedTotalVotes
	 */
	public void validateCandidateWithBallotsFromList(final CandidateResultType candidate, final String listId,
			final BigInteger expectedUnchangedVotes, final BigInteger expectedChangedVotes, final BigInteger expectedTotalVotes) {

		if (listId != null) {
			CandidateListResultType candidateList = utils.getCandidatListResultFromCandidate(candidate, listId);

			// test unchanged votes to candidate from ballots to given list
			BigInteger unchangedVotes = utils.getVotesFromUnchangedBallots(candidateList);
			Assert.assertEquals(expectedUnchangedVotes, unchangedVotes);

			// test changed votes to candidate from ballots to given list
			BigInteger changedVotes = utils.getVotesFromChangedBallots(candidateList);
			Assert.assertEquals(expectedChangedVotes, changedVotes);

			// test total of votes to candidate
			BigInteger totalVotes = utils.getTotalVotesOfCandidate(candidate);
			Assert.assertEquals(expectedTotalVotes, totalVotes);
		}
	}

	/**
	 * This method validates the fields of a given writeIns candidate.
	 *
	 * @param candWriteIns
	 * @param expectedFamilyName
	 * @param expectedCallName
	 * @param expectedVotes
	 * @param listOfOVotes
	 */
	public void validateCandidateWriteIns(final CandidateResultType candWriteIns, final String expectedFamilyName, final String expectedCallName,
			final BigInteger expectedVotes, final String listOfOVotes) {

		if (candWriteIns != null && candWriteIns.getCandidateInformation() != null) {
			// Check familyName and callName
			Assert.assertNotNull(candWriteIns.getCandidateInformation().getFamilyName());
			Assert.assertNotNull(candWriteIns.getCandidateInformation().getCallName());
			Assert.assertEquals(expectedFamilyName, candWriteIns.getCandidateInformation().getFamilyName());
			Assert.assertEquals(expectedCallName, candWriteIns.getCandidateInformation().getCallName());
			// Check officialCandidateYesNo
			Assert.assertEquals(false, candWriteIns.getCandidateInformation().isOfficialCandidateYesNo());
			// Check votes of writeInse
			CandidateListResultType candidateList = utils.getCandidatListResultFromCandidate(candWriteIns, listOfOVotes);
			BigInteger writeInsVotes = utils.getVotesFromChangedBallots(candidateList);
			Assert.assertEquals(expectedVotes, writeInsVotes);
		}
	}

}
