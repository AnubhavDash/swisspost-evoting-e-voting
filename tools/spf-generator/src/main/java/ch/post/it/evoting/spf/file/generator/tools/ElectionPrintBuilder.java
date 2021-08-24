/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.spf.file.generator.tools;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import ch.post.it.evoting.spf.file.generator.model.CandidateListType;
import ch.post.it.evoting.spf.file.generator.model.CandidateType;
import ch.post.it.evoting.spf.file.generator.model.ElectionType;
import ch.post.it.evoting.spf.file.generator.model.ListType;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCCandidate;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCCandidatePosition;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCCountingCircle;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCDomainOfInfluence;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCElection;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCList;

public class ElectionPrintBuilder {

	private static Map<String, String> primeNumbersByIdList = new HashMap<>();

	private static Map<String, List<BigInteger>> primeNumbersByIdCandidate = new HashMap<>();

	/**
	 * This method creates a list of elections.
	 *
	 * @param countingCircles
	 * @return
	 * @throws ValidationException
	 */
	public static List<ElectionType> createElectionList(List<DCCountingCircle> countingCircles) throws ValidationException {

		if (countingCircles == null || countingCircles.isEmpty()) {
			throw new ValidationException("Counting circles are empty for dataConfig", ErrorCode.CONTENT_NOT_VALID);
		}

		List<ElectionType> electionList = new ArrayList<>();

		// Reset maps of prime numbers in each creation of election list
		primeNumbersByIdList = new HashMap<>();
		primeNumbersByIdCandidate = new HashMap<>();

		for (DCCountingCircle dcc : countingCircles) {
			if (dcc.getDomainOfInfluence() != null && !dcc.getDomainOfInfluence().isEmpty()) {
				for (DCDomainOfInfluence doi : dcc.getDomainOfInfluence()) {
					if (doi.getElections() != null && !doi.getElections().isEmpty()) {
						for (DCElection dcEle : doi.getElections()) {
							LogHelper.log(LogAction.SPF, "Creating election " + dcEle.getAlias(), LogSeverity.DEBUG);

							ElectionType election = new ElectionType();
							election.setElectionIdentification(dcEle.getAlias());
							if (dcEle.getCandidates() != null && !dcEle.getCandidates().isEmpty()) {
								election.setCandidate(createOnlyCandidateList(dcEle.getCandidates()));
							} else {
								election.setList(creationPartyList(dcEle.getLists()));
							}

							electionList.add(election);
							if (dcEle.getWriteIns() != null && !dcEle.getWriteIns().isEmpty()) {
								// Set in choice code prime number
								// Then update method will be set choice codes
								election.setWriteInsChoiceCode(dcEle.getWriteIns());
							}
						}
					}
				}
			}
		}

		return electionList;
	}

	/**
	 * Method to get a list of elections with choice codes.
	 *
	 * @param electionList
	 * @param printingChoiceCodeMap
	 * @param primeNumbersByIdList
	 * @param primeNumbersByIdCandidate
	 * @return List<ElectionType>
	 */
	public static List<ElectionType> updateElectionListWithChoiceCodes(List<ElectionType> electionList, Map<String, String> printingChoiceCodeMap,
			Map<String, String> primeNumbersByIdList, Map<String, List<BigInteger>> primeNumbersByIdCandidate) {

		List<ElectionType> electionListCopy = null;

		if (electionList != null && !electionList.isEmpty()) {
			electionListCopy = new ArrayList<>(electionList.size());

			for (ElectionType election : electionList) {
				if (election != null) {
					ElectionType copy = updateElectionWithChoiceCode(election, printingChoiceCodeMap, primeNumbersByIdList,
							primeNumbersByIdCandidate);

					if (election.getWriteInsChoiceCode() != null && !election.getWriteInsChoiceCode().isEmpty()) {

						List<String> choiceCodeWritins = election.getWriteInsChoiceCode().stream()
								.map(writinPrimeNumber -> printingChoiceCodeMap.get(writinPrimeNumber)).collect(Collectors.toList());

						if (!choiceCodeWritins.contains(null)) {
							copy.setWriteInsChoiceCode(choiceCodeWritins);
						}
					}
					electionListCopy.add(copy);
				}
			}
		}

		return electionListCopy;
	}

	/**
	 * This method creates a list of parties.
	 *
	 * @param dcLists
	 * @return List<ListType>
	 * @throws ValidationException
	 */
	private static List<ListType> creationPartyList(List<DCList> dcLists) throws ValidationException {

		if (dcLists == null || dcLists.isEmpty()) {
			throw new ValidationException("Lists are empty for dataConfig", ErrorCode.CONTENT_NOT_VALID);
		}

		List<ListType> partyList = new ArrayList<>(dcLists.size());
		for (DCList dcList : dcLists) {
			ListType list = new ListType();
			list.setListIdentification(dcList.getAlias());
			primeNumbersByIdList.put(dcList.getAlias(), dcList.getPrimeNumber().toString());
			list.setCandidate(getCandidateList(dcList.getCandidatePositions()));
			partyList.add(list);
		}

		return partyList;
	}

	/**
	 * Create candidate list for only candidates.
	 *
	 * @param dcCandidates
	 * @return
	 */
	private static List<CandidateType> createOnlyCandidateList(List<DCCandidate> dcCandidates) {

		List<CandidateType> candidateList = new ArrayList<>();

		if (dcCandidates != null && !dcCandidates.isEmpty()) {
			for (DCCandidate dcCandidate : dcCandidates) {
				// Create candidate
				CandidateType candidate = new CandidateType();
				candidate.setCandidateIdentification(dcCandidate.getAlias());
				candidateList.add(candidate);

				// Put prime number
				if (!primeNumbersByIdCandidate.containsKey(dcCandidate.getAlias())) {
					primeNumbersByIdCandidate.put(dcCandidate.getAlias(), dcCandidate.getPrimeNumber());
				}
			}
		}

		return candidateList;
	}

	/**
	 * Method to get and election with choice codes for lists and candidates.
	 *
	 * @param election
	 * @param printingChoiceCodeMap
	 * @param primeNumbersByIdList
	 * @param primeNumbersByIdCandidate
	 * @return ElectionType
	 */
	private static ElectionType updateElectionWithChoiceCode(ElectionType election, Map<String, String> printingChoiceCodeMap,
			Map<String, String> primeNumbersByIdList, Map<String, List<BigInteger>> primeNumbersByIdCandidate) {

		ElectionType electionCopy = new ElectionType();

		if (election != null && printingChoiceCodeMap != null && !printingChoiceCodeMap.isEmpty()) {

			if (election.getList() != null && !election.getList().isEmpty()) {
				for (ListType list : election.getList()) {
					ListType copy = updatePartyWithChoiceCode(list, printingChoiceCodeMap, primeNumbersByIdList, primeNumbersByIdCandidate);
					electionCopy.getList().add(copy);
				}
			}
			if (election.getCandidate() != null && !election.getCandidate().isEmpty()) {
				for (CandidateType candidate : election.getCandidate()) {
					CandidateType copy = updateCandidateWithChoiceCodeOnlyCandidate(candidate, printingChoiceCodeMap, primeNumbersByIdCandidate);
					electionCopy.getCandidate().add(copy);
				}
			}

			electionCopy.setElectionIdentification(election.getElectionIdentification());
		}

		return electionCopy;
	}

	/**
	 * Method to get a list with choice codes.
	 *
	 * @param list
	 * @param printingChoiceCodeMap
	 * @param primeNumbersByIdList
	 * @param primeNumbersByIdCandidate
	 * @return ListType
	 */
	private static ListType updatePartyWithChoiceCode(ListType list, Map<String, String> printingChoiceCodeMap,
			Map<String, String> primeNumbersByIdList, Map<String, List<BigInteger>> primeNumbersByIdCandidate) {

		ListType listCopy = new ListType();

		if (list != null && list.getListIdentification() != null && !primeNumbersByIdList.isEmpty()
				&& primeNumbersByIdList.get(list.getListIdentification()) != null && printingChoiceCodeMap != null
				&& printingChoiceCodeMap.get(primeNumbersByIdList.get(list.getListIdentification())) != null) {

			listCopy.setChoiceCode(printingChoiceCodeMap.get(primeNumbersByIdList.get(list.getListIdentification())));
			listCopy.setListIdentification(list.getListIdentification());

			if (list.getCandidate() != null && !list.getCandidate().isEmpty()) {

				for (CandidateListType candidate : list.getCandidate()) {
					listCopy.getCandidate().add(updateCandidateWithChoiceCode(candidate, printingChoiceCodeMap, primeNumbersByIdCandidate));
				}
			}
		}

		return listCopy;
	}

	/**
	 * This method returns a list of candidates
	 *
	 * @param dcCandidates
	 * @return List<CandidateListType>
	 * @throws ValidationException
	 */
	private static List<CandidateListType> getCandidateList(List<DCCandidatePosition> dcCandidates) throws ValidationException {

		if (dcCandidates == null || dcCandidates.isEmpty()) {
			throw new ValidationException("Candidates are empty for dataConfig", ErrorCode.CONTENT_NOT_VALID);
		}

		List<CandidateListType> candidateList = new ArrayList<>(dcCandidates.size());
		for (DCCandidatePosition dcCandidate : dcCandidates) {
			CandidateListType candidate = new CandidateListType();
			candidate.setCandidateListIdentification(dcCandidate.getCandidateListId());

			if (!primeNumbersByIdCandidate.containsKey(dcCandidate.getCandidateListId())) {
				primeNumbersByIdCandidate.put(dcCandidate.getCandidateListId(), dcCandidate.getPrimeNumber());
			}

			if (dcCandidate.getInitialAccumulation() != null && dcCandidate.getInitialAccumulation().compareTo(BigInteger.ONE) > 0) {
				for (int i = 1; i < dcCandidate.getInitialAccumulation().intValue(); i++) {
					candidateList.add(candidate);
				}
			}
			candidateList.add(candidate);
		}

		return candidateList;
	}

	/**
	 * Method to get a candidate with choice codes.
	 *
	 * @param candidate
	 * @param printingChoiceCodeMap
	 * @param primeNumbersByIdCandidate
	 * @return CandidateListType
	 */
	private static CandidateListType updateCandidateWithChoiceCode(CandidateListType candidate, Map<String, String> printingChoiceCodeMap,
			Map<String, List<BigInteger>> primeNumbersByIdCandidate) {

		CandidateListType candidateCopy = new CandidateListType();

		if (candidate != null && candidate.getCandidateListIdentification() != null && !primeNumbersByIdCandidate.isEmpty()
				&& primeNumbersByIdCandidate.get(candidate.getCandidateListIdentification()) != null && printingChoiceCodeMap != null) {

			candidateCopy
					.setChoiceCode(choiceCodes(primeNumbersByIdCandidate.get(candidate.getCandidateListIdentification()), printingChoiceCodeMap));
			candidateCopy.setCandidateListIdentification(candidate.getCandidateListIdentification());
		}

		return candidateCopy;
	}

	/**
	 * This method returns a candidate with choice codes
	 *
	 * @param candidate
	 * @param printingChoiceCodeMap
	 * @param primeNumbersByIdCandidate
	 * @return
	 */
	private static CandidateType updateCandidateWithChoiceCodeOnlyCandidate(CandidateType candidate, Map<String, String> printingChoiceCodeMap,
			Map<String, List<BigInteger>> primeNumbersByIdCandidate) {

		CandidateType candidateCopy = new CandidateType();

		if (candidate != null && candidate.getCandidateIdentification() != null && !primeNumbersByIdCandidate.isEmpty()
				&& primeNumbersByIdCandidate.get(candidate.getCandidateIdentification()) != null && printingChoiceCodeMap != null) {
			candidateCopy.setCandidateIdentification(candidate.getCandidateIdentification());
			candidateCopy.setChoiceCode(choiceCodes(primeNumbersByIdCandidate.get(candidate.getCandidateIdentification()), printingChoiceCodeMap));
		}

		return candidateCopy;
	}

	/**
	 * Get choice codes for candidate
	 *
	 * @param primeNumberList
	 * @param printingChoiceCodeMap
	 * @return List<String>
	 */
	private static List<String> choiceCodes(List<BigInteger> primeNumberList, Map<String, String> printingChoiceCodeMap) {

		List<String> choiceCodeList = null;

		if (primeNumberList != null && !primeNumberList.isEmpty()) {
			choiceCodeList = new ArrayList<>(primeNumberList.size());
			for (BigInteger primeNumber : primeNumberList) {
				choiceCodeList.add(printingChoiceCodeMap.get(primeNumber.toString()));
			}
		}

		return choiceCodeList;
	}

	/**
	 * @return the primeNumbersByIdList
	 */
	public static Map<String, String> getPrimeNumbersByIdList() {
		return primeNumbersByIdList;
	}

	/**
	 * @return the primeNumbersByIdCandidate
	 */
	public static Map<String, List<BigInteger>> getPrimeNumbersByIdCandidate() {
		return primeNumbersByIdCandidate;
	}

}
