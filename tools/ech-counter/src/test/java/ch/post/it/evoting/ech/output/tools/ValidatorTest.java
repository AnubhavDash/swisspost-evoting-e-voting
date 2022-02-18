/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.output.tools;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

import org.junit.Assert;

import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CandidateResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CountingCircleResultsType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.Delivery;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ElectionResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ListResultsType;

public class ValidatorTest {

	private ValidatorElectionTest validatorElectionTest = new ValidatorElectionTest();

	private UtilsTest utils = new UtilsTest();

	public void validateCountingCircle(final Delivery eCH0110, final String ccId, final String electionId, final String listId,
			final String candidateId, final Map<String, BigInteger> dataMap) {

		// Get elements from eCH-0110
		CountingCircleResultsType cc = utils.getCountingCircleFromEch0110(eCH0110, ccId);
		ElectionResultType election = utils.getElectionResultTypeFromCC(cc, electionId);
		ListResultsType list = utils.getListResultTypeFromElection(election, listId);
		CandidateResultType candidate = utils.getCandidateResultTypeFromElection(election, true, candidateId);
		// validate counting circle fields
		// validate voting card
		validatorElectionTest.validateVotingCards(cc, dataMap.get(ConstantsTest.VOTING_CARDS));
		// validate election fields
		// validate voter information, accounted ballot
		// and unaccounted ballot
		validatorElectionTest.validateElection(election, dataMap.get(ConstantsTest.VOTERS_INFO), dataMap.get(ConstantsTest.ACCOUNTED_BALLOTS),
				dataMap.get(ConstantsTest.UNACCOUNTED_BALLOTS));
		// validate proportional fields
		// changedBallotWithPartyAffiliation,
		// changedBallotWithoutPartyAffiliation
		// and emptyVotesFromBallotsWithoutPartyAffiliation
		validatorElectionTest.validateProportional(election, dataMap.get(ConstantsTest.CHANGED_BALLOTS_WITH_PA),
				dataMap.get(ConstantsTest.CHANGED_BALLOTS_WITHOUT_PA), dataMap.get(ConstantsTest.EMPTY_VOTES_FROM_BALLOTS_WITHOUT_PA));
		// validate list fields
		// changed ballots, candidate votes and additional votes
		validatorElectionTest.validateListOfProportional(list, dataMap.get(ConstantsTest.CHANGED_BALLOTS_FOR_LIST),
				dataMap.get(ConstantsTest.VOTES_FOR_LIST_CANDIDATES), dataMap.get(ConstantsTest.ADDITIONAL_VOTES));
		// validate candidate fields
		// unchanged votes, changed votes, total votes
		validatorElectionTest.validateCandidateWithBallotsFromList(candidate, listId, dataMap.get(ConstantsTest.CANDIDATE_UNCHANGED_VOTES),
				dataMap.get(ConstantsTest.CANDIDATE_CHANGED_VOTES), dataMap.get(ConstantsTest.CANDIDATE_TOTAL_VOTES));
	}

	/**
	 * This method validate a writeIns of a given counting circle and election.
	 *
	 * @param eCH0110
	 * @param ccId
	 * @param electionId
	 * @param isProportional
	 * @param writeIns
	 * @param expectedFamilyName
	 * @param expectedCallName
	 * @param expectedVotes
	 * @param listOfOVotes
	 */
	public void validateWriteIns(final Delivery eCH0110, final String ccId, final String electionId, final boolean isProportional,
			final String writeIns, final String expectedFamilyName, final String expectedCallName, final BigInteger expectedVotes,
			final String listOfOVotes) {

		// Get elements from eCH-0110
		CountingCircleResultsType cc = utils.getCountingCircleFromEch0110(eCH0110, ccId);
		ElectionResultType election = utils.getElectionResultTypeFromCC(cc, electionId);
		// Get writeIns
		List<CandidateResultType> writeInsList = utils.getWriteInsList(election, isProportional);
		if (writeInsList != null) {
			CandidateResultType candWriteIns = utils.getWriteInsFromList(writeInsList, writeIns);
			Assert.assertNotNull(candWriteIns);
			// Validate writeIns
			validatorElectionTest.validateCandidateWriteIns(candWriteIns, expectedFamilyName, expectedCallName, expectedVotes, listOfOVotes);
		}
	}

}
