/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.output.tools;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CandidateListResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CandidateResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CountingCircleResultsType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.Delivery;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ElectionResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ListResultsType;

public class UtilsTest {

	/**
	 * This method get the requested counting circle from eCH-0110.
	 *
	 * @param eCH0110
	 * @param ccId
	 * @return
	 */
	public CountingCircleResultsType getCountingCircleFromEch0110(final Delivery eCH0110, final String ccId) {

		CountingCircleResultsType countingCircle = null;

		if (eCH0110 != null && eCH0110.getResultDelivery() != null && eCH0110.getResultDelivery().getCountingCircleResults() != null && !eCH0110
				.getResultDelivery().getCountingCircleResults().isEmpty()) {
			Optional<CountingCircleResultsType> opCC = eCH0110.getResultDelivery().getCountingCircleResults().stream()
					.filter(cc -> cc.getCountingCircle() != null && cc.getCountingCircle().getCountingCircleId() != null && cc.getCountingCircle()
							.getCountingCircleId().equals(ccId)).findFirst();
			if (opCC.isPresent()) {
				countingCircle = opCC.get();
			}
		}

		return countingCircle;
	}

	/**
	 * This method get the requested election from counting circle.
	 *
	 * @param cc
	 * @param electionId
	 * @return
	 */
	public ElectionResultType getElectionResultTypeFromCC(CountingCircleResultsType cc, final String electionId) {

		ElectionResultType election = null;

		if (cc != null && cc.getElectionResults() != null && !cc.getElectionResults().isEmpty()) {
			Optional<ElectionResultType> opElection = cc.getElectionResults().stream()
					.filter(e -> e.getElection() != null && e.getElection().getElectionIdentification() != null && e.getElection()
							.getElectionIdentification().equals(electionId)).findFirst();
			if (opElection.isPresent()) {
				election = opElection.get();
			}
		}

		return election;
	}

	/**
	 * This method returns the given list from election.
	 *
	 * @param election
	 * @param listId
	 * @return
	 */
	public ListResultsType getListResultTypeFromElection(final ElectionResultType election, final String listId) {

		ListResultsType list = null;

		if (election != null && election.getProportionalElection() != null && election.getProportionalElection().getList() != null && !election
				.getProportionalElection().getList().isEmpty()) {
			Optional<ListResultsType> opList = election.getProportionalElection().getList().stream()
					.filter(l -> l.getListInformation() != null && l.getListInformation().getListIdentification() != null && l.getListInformation()
							.getListIdentification().equals(listId)).findFirst();
			if (opList.isPresent()) {
				list = opList.get();
			}
		}

		return list;
	}

	/**
	 * This method returns the given candidate in the election.
	 *
	 * @param election
	 * @param isProportional
	 * @param candId
	 * @return
	 */
	public CandidateResultType getCandidateResultTypeFromElection(final ElectionResultType election, boolean isProportional, final String candId) {

		CandidateResultType candidate = null;

		if (election != null && isProportional && election.getProportionalElection() != null
				&& election.getProportionalElection().getCandidate() != null && !election.getProportionalElection().getCandidate().isEmpty()) {
			Optional<CandidateResultType> opCandidate = election.getProportionalElection().getCandidate().stream()
					.filter(cand -> cand.getCandidateInformation() != null && cand.getCandidateInformation().getCandidateIdentification() != null
							&& cand.getCandidateInformation().getCandidateIdentification().equals(candId)).findFirst();
			if (opCandidate.isPresent()) {
				candidate = opCandidate.get();
			}
		} else if (election != null && !isProportional && election.getMajoralElection() != null
				&& election.getMajoralElection().getCandidate() != null && !election.getMajoralElection().getCandidate().isEmpty()) {
			Optional<CandidateResultType> opCandidate = election.getMajoralElection().getCandidate().stream()
					.filter(cand -> cand.getCandidateInformation() != null && cand.getCandidateInformation().equals(candId)).findFirst();
			if (opCandidate.isPresent()) {
				candidate = opCandidate.get();
			}
		}

		return candidate;
	}

	/**
	 * This method returns the requested candidate list results from candidate
	 *
	 * @param candidate
	 * @param listId
	 * @return
	 */
	public CandidateListResultType getCandidatListResultFromCandidate(final CandidateResultType candidate, final String listId) {

		CandidateListResultType candidateListResult = null;

		if (candidate != null && candidate.getListResults() != null && !candidate.getListResults().isEmpty()) {
			Optional<CandidateListResultType> opCandListResult = candidate.getListResults().stream()
					.filter(candList -> candList.getListIdentification() != null && candList.getListIdentification().equals(listId)).findFirst();
			if (opCandListResult.isPresent()) {
				candidateListResult = opCandListResult.get();
			}
		}

		return candidateListResult;
	}

	/**
	 * This method returns the list of writeIns in the election
	 *
	 * @param election
	 * @param isProportional
	 * @return
	 */
	public List<CandidateResultType> getWriteInsList(final ElectionResultType election, final boolean isProportional) {

		List<CandidateResultType> writeInsList = null;

		if (election != null && isProportional && election.getProportionalElection() != null
				&& election.getProportionalElection().getCandidate() != null && !election.getProportionalElection().getCandidate().isEmpty()) {
			writeInsList = election.getProportionalElection().getCandidate().stream()
					.filter(cand -> cand.getCandidateInformation() != null && !cand.getCandidateInformation().isOfficialCandidateYesNo())
					.collect(Collectors.toList());

		} else if (election != null && !isProportional && election.getMajoralElection() != null
				&& election.getMajoralElection().getCandidate() != null && !election.getMajoralElection().getCandidate().isEmpty()) {
			writeInsList = election.getMajoralElection().getCandidate().stream()
					.filter(cand -> cand.getCandidateInformation() != null && !cand.getCandidateInformation().isOfficialCandidateYesNo())
					.collect(Collectors.toList());
		}

		return writeInsList;
	}

	/**
	 * This method returns a given writeIns from writeIns list.
	 *
	 * @param writeInsList
	 * @param writeIns
	 * @return
	 */
	public CandidateResultType getWriteInsFromList(final List<CandidateResultType> writeInsList, final String writeIns) {

		CandidateResultType writeInsCandidate = null;

		if (writeInsList != null && !writeInsList.isEmpty()) {
			for (CandidateResultType wCand : writeInsList) {
				if (wCand.getCandidateInformation() != null && wCand.getCandidateInformation().getFamilyName() != null && !wCand
						.getCandidateInformation().getFamilyName().equals("-") && wCand.getCandidateInformation().getCallName() != null && !wCand
						.getCandidateInformation().getCallName().equals("-")) {
					String appendedCandidate = wCand.getCandidateInformation().getFamilyName() + " " + wCand.getCandidateInformation().getCallName();
					if (appendedCandidate.equals(writeIns)) {
						writeInsCandidate = wCand;
						break;
					}
				} else if (wCand.getCandidateInformation() != null && wCand.getCandidateInformation().getFamilyName() != null && wCand
						.getCandidateInformation().getFamilyName().equals("-") && wCand.getCandidateInformation().getCallName() != null && !wCand
						.getCandidateInformation().getCallName().equals("-") && wCand.getCandidateInformation().getCallName().equals(writeIns)) {
					writeInsCandidate = wCand;
					break;
				} else if (wCand.getCandidateInformation() != null && wCand.getCandidateInformation().getFamilyName() != null && !wCand
						.getCandidateInformation().getFamilyName().equals("-") && wCand.getCandidateInformation().getCallName() != null && wCand
						.getCandidateInformation().getCallName().equals("-") && wCand.getCandidateInformation().getFamilyName().equals(writeIns)) {
					writeInsCandidate = wCand;
					break;
				}
			}
		}

		return writeInsCandidate;
	}

	/**
	 * This method returns the received voting cards from counting circle.
	 *
	 * @param countingCircle
	 * @return
	 */
	public BigInteger getVotingCardsFromElection(final CountingCircleResultsType countingCircle) {

		BigInteger votingCards = BigInteger.ZERO;

		if (countingCircle != null && countingCircle.getVotingCardsInformation() != null
				&& countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal() != null) {
			votingCards = countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal();
		}

		return votingCards;
	}

	/**
	 * Returns the count of voter from given election.
	 *
	 * @param election
	 * @return
	 */
	public BigInteger getCountOfVotersInformation(final ElectionResultType election) {

		BigInteger countOfVotersInfo = BigInteger.ZERO;

		if (election != null && election.getCountOfVotersInformation() != null) {
			countOfVotersInfo = election.getCountOfVotersInformation().getCountOfVotersTotal();
		}

		return countOfVotersInfo;
	}

	/**
	 * Return the Accounted ballots from given election.
	 *
	 * @param election
	 * @return
	 */
	public BigInteger getCountOfAccountedBallots(final ElectionResultType election) {

		BigInteger countOfAccountedBallots = BigInteger.ZERO;

		if (election != null && election.getCountOfAccountedBallots() != null) {
			countOfAccountedBallots = election.getCountOfAccountedBallots().getTotal();
		}

		return countOfAccountedBallots;
	}

	/**
	 * Return the Unaccounted ballots from given election.
	 *
	 * @param election
	 * @return
	 */
	public BigInteger getCountOfUnAccountedBallots(final ElectionResultType election) {

		BigInteger countOfUnaccountedBallots = BigInteger.ZERO;

		if (election != null && election.getCountOfUnaccountedBallots() != null) {
			countOfUnaccountedBallots = election.getCountOfUnaccountedBallots().getTotal();
		}

		return countOfUnaccountedBallots;
	}

	/**
	 * This method returns the count of changed ballots with party affiliation from a proportional election.
	 *
	 * @param election
	 * @return
	 */
	public BigInteger getChangedBallotsWithPartyAffiliation(ElectionResultType election) {

		BigInteger changedBallotWithPA = BigInteger.ZERO;

		if (election != null && election.getProportionalElection() != null
				&& election.getProportionalElection().getCountOfChangedBallotsWithPartyAffiliation() != null) {
			changedBallotWithPA = election.getProportionalElection().getCountOfChangedBallotsWithPartyAffiliation().getTotal();
		}

		return changedBallotWithPA;
	}

	/**
	 * This method returns the count of changed ballots without party affiliation from a proportional election.
	 *
	 * @param election
	 * @return
	 */
	public BigInteger getChangedBallotsWithoutPartyAffiliation(ElectionResultType election) {

		BigInteger changedBallotWithoutPA = BigInteger.ZERO;

		if (election != null && election.getProportionalElection() != null
				&& election.getProportionalElection().getCountOfChangedBallotsWithoutPartyAffiliation() != null) {
			changedBallotWithoutPA = election.getProportionalElection().getCountOfChangedBallotsWithoutPartyAffiliation().getTotal();
		}

		return changedBallotWithoutPA;
	}

	/**
	 * This method returns the count of empty votes in ballots without party affiliation in a proportional election.
	 *
	 * @param election
	 * @return
	 */
	public BigInteger getEmptyVotesInBallotsWithoutPartyAffiliation(ElectionResultType election) {

		BigInteger emptyVotesBallotsWithoutPA = BigInteger.ZERO;

		if (election != null && election.getProportionalElection() != null
				&& election.getProportionalElection().getCountOfChangedBallotsWithoutPartyAffiliation() != null) {
			emptyVotesBallotsWithoutPA = election.getProportionalElection().getCountOfChangedBallotsWithoutPartyAffiliation().getTotal();
		}

		return emptyVotesBallotsWithoutPA;
	}

	/**
	 * This method returns the number of changed ballots for list.
	 *
	 * @return
	 */
	public BigInteger getChangedBallotsForList(ListResultsType list) {

		BigInteger changedBallots = BigInteger.ZERO;

		if (list != null && list.getCountOfChangedBallots() != null) {
			changedBallots = list.getCountOfChangedBallots().getTotal();
		}

		return changedBallots;
	}

	/**
	 * This method returns the number of votes to its candidates.
	 *
	 * @return
	 */
	public BigInteger getCountOfCandidateForList(ListResultsType list) {

		BigInteger candidateVotes = BigInteger.ZERO;

		if (list != null && list.getCountOfCandidateVotes() != null) {
			candidateVotes = list.getCountOfCandidateVotes().getTotal();
		}

		return candidateVotes;
	}

	/**
	 * This method returns the number of votes to blank candidates in ballots to list.
	 *
	 * @param list
	 * @return
	 */
	public BigInteger getCountOfAdditionalVotesForList(ListResultsType list) {

		BigInteger additionalVotes = BigInteger.ZERO;

		if (list != null && list.getCountOfAdditionalVotes() != null) {
			additionalVotes = list.getCountOfAdditionalVotes().getTotal();
		}

		return additionalVotes;
	}

	/**
	 * Returns the votes from unchanges ballots.
	 *
	 * @param candidateList
	 * @return
	 */
	public BigInteger getVotesFromUnchangedBallots(final CandidateListResultType candidateList) {

		BigInteger votesFromUnchangedballots = BigInteger.ZERO;

		if (candidateList != null && candidateList.getCountOfvotesFromUnchangedBallots() != null) {
			votesFromUnchangedballots = candidateList.getCountOfvotesFromUnchangedBallots().getTotal();
		}

		return votesFromUnchangedballots;
	}

	/**
	 * Returns the votes from changed ballots.
	 *
	 * @param candidateList
	 * @return
	 */
	public BigInteger getVotesFromChangedBallots(final CandidateListResultType candidateList) {

		BigInteger votesFromChangedballots = BigInteger.ZERO;

		if (candidateList != null && candidateList.getCountOfvotesFromChangedBallots() != null) {
			votesFromChangedballots = candidateList.getCountOfvotesFromChangedBallots().getTotal();
		}

		return votesFromChangedballots;
	}

	/**
	 * It returns the total of votes for given candidate.
	 *
	 * @param candidate
	 * @return
	 */
	public BigInteger getTotalVotesOfCandidate(CandidateResultType candidate) {

		BigInteger totalVotesOfCandidate = BigInteger.ZERO;

		if (candidate != null && candidate.getCountOfVotesTotal() != null) {
			totalVotesOfCandidate = candidate.getCountOfVotesTotal();
		}

		return totalVotesOfCandidate;
	}

}
