/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.output.tools.builder;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ch.post.it.evoting.ech.results.counter.constants.CounterConstants;
import ch.post.it.evoting.ech.results.counter.model.dto.CElection;
import ch.post.it.evoting.ech.results.counter.model.dto.WriteInsDTO;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidatePositionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidateType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CandidateInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CandidateListResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.CandidateResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ResultDetailType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.CandidateTextInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.CandidateTextInformationType.CandidateTextInfo;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.LanguageType;

public class CandidateResultBuilder {

	/**
	 * This method returns a candidate result type.
	 *
	 * @param electionConfig
	 * @param candidateConfig
	 * @param election
	 * @return the CandidateResultType
	 */
	public CandidateResultType createCandidate(final ElectionInformationType electionConfig, final CandidateType candidateConfig,
			final CElection election, final boolean alliance) {

		CandidateResultType candidateResult = null;

		if (candidateConfig != null && candidateConfig.getCandidateIdentification() != null && election != null) {

			LogHelper.log(LogAction.BUILD_ECH0110, "Building candidate " + candidateConfig.getCandidateIdentification(), LogSeverity.INFO);

			candidateResult = new CandidateResultType();
			BigInteger candidateTotal = BigInteger.ZERO;

			// Candidate information
			candidateResult.setCandidateInformation(getCandidateInformationType(candidateConfig));

			if (!election.isAnEmptyElection() && isOnlyCandidate(electionConfig)) {
				// Total votes
				if (election.getCandidatesTotal() != null
						&& election.getCandidatesTotal().get(candidateConfig.getCandidateIdentification()) != null) {
					candidateTotal = candidateTotal.add(election.getCandidatesTotal().get(candidateConfig.getCandidateIdentification()));
				}
			} else if (!election.isAnEmptyElection()) {
				CandidatePositionType candidatePosition = null;
				List<CandidatePositionType> candidatePositionList = null;

				if (alliance) {
					candidatePositionList = getCandidatePositionListTypeFromCandId(electionConfig, candidateConfig.getCandidateIdentification());
					if (candidatePositionList.isEmpty()) {
						LogHelper.log(LogAction.BUILD_ECH0110,
								"The candidate " + candidateConfig.getCandidateIdentification() + " is not present in any list, it will be ignored.",
								LogSeverity.WARNING);
						return null;
					}
				} else {
					candidatePosition = getCandidatePositionTypeFromCandId(electionConfig, candidateConfig.getCandidateIdentification());
					if (candidatePosition == null) {
						LogHelper.log(LogAction.BUILD_ECH0110,
								"The candidate " + candidateConfig.getCandidateIdentification() + " is not present in any list, it will be ignored.",
								LogSeverity.WARNING);
						return null;
					}
				}

				// Total votes
				if (alliance) {
					for (CandidatePositionType candPos : candidatePositionList) {
						if (election.getCandidatesTotal() != null
								&& election.getCandidatesTotal().get(candPos.getCandidateListIdentification()) != null) {
							candidateTotal = candidateTotal.add(election.getCandidatesTotal().get(candPos.getCandidateListIdentification()));
						}
					}
				} else if (election.getCandidatesTotal() != null
						&& election.getCandidatesTotal().get(candidatePosition.getCandidateListIdentification()) != null) {
					candidateTotal = candidateTotal.add(election.getCandidatesTotal().get(candidatePosition.getCandidateListIdentification()));
				}
				candidateResult.setCountOfVotesTotal(candidateTotal);

				// List Result
				if (electionConfig != null && electionConfig.getList() != null && !electionConfig.getList().isEmpty()) {
					List<CandidateListResultType> listResults = new ArrayList<CandidateListResultType>();

					// Search in lists
					for (ListType list : electionConfig.getList()) {
						CandidateListResultType candidateListResult = new CandidateListResultType();

						// List Identification
						candidateListResult.setListIdentification(list.getListIdentification());

						if (alliance) {
							ResultDetailType resultTypeChangedTotal = new ResultDetailType();
							BigInteger changedVotes = BigInteger.ZERO;
							ResultDetailType resultTypeUnchangedTotal = new ResultDetailType();
							BigInteger unChangedVotes = BigInteger.ZERO;
							for (CandidatePositionType candPos : candidatePositionList) {
								if (candPos != null) {
									// Changed votes
									changedVotes = changedVotes.add(getChangedCandidateVotes(election, candPos, list).getTotal());
									// Unchanged votes
									if (candPos.getCandidateListIdentification() != null) {
										unChangedVotes = unChangedVotes
												.add(getUnchangedCandidateVotes(election, candPos.getCandidateListIdentification(), list).getTotal());
									}
								}
							}
							// Set changed
							resultTypeChangedTotal.setTotal(changedVotes);
							candidateListResult.setCountOfvotesFromChangedBallots(resultTypeChangedTotal);
							// Set unchanged
							resultTypeUnchangedTotal.setTotal(unChangedVotes);
							candidateListResult.setCountOfvotesFromUnchangedBallots(resultTypeUnchangedTotal);
						} else {
							// Changed votes
							candidateListResult.setCountOfvotesFromChangedBallots(getChangedCandidateVotes(election, candidatePosition, list));
							// Unchanged votes
							candidateListResult.setCountOfvotesFromUnchangedBallots(
									getUnchangedCandidateVotes(election, candidatePosition.getCandidateListIdentification(), list));
						}

						// Check that has votes
						if ((candidateListResult.getCountOfvotesFromChangedBallots() != null
								&& candidateListResult.getCountOfvotesFromChangedBallots().getTotal() != null
								&& candidateListResult.getCountOfvotesFromChangedBallots().getTotal().compareTo(BigInteger.ZERO) > 0) || (
								candidateListResult.getCountOfvotesFromUnchangedBallots() != null
										&& candidateListResult.getCountOfvotesFromUnchangedBallots().getTotal() != null
										&& candidateListResult.getCountOfvotesFromUnchangedBallots().getTotal().compareTo(BigInteger.ZERO) > 0)) {
							listResults.add(candidateListResult);
						}
					}
					candidateResult.setListResults(listResults);
				}
			}
			candidateResult.setCountOfVotesTotal(candidateTotal);
		}

		return candidateResult;
	}

	/**
	 * This method creates chosen candidates from writeIns.
	 *
	 * @param election
	 * @return the list of CandidateResultType
	 */
	public List<CandidateResultType> createCandidateWriteIns(final CElection election) {

		LogHelper.log(LogAction.BUILD_ECH0110, "Building writeIns candidates", LogSeverity.INFO);

		List<CandidateResultType> candidateResultList = new ArrayList<>();

		if (election != null && election.getWriteInsCandidates() != null && !election.getWriteInsCandidates().isEmpty()) {

			List<WriteInsDTO> writeInsList = election.getWriteInsCandidates().stream()
					.sorted((w1, w2) -> w1.getWriteInsId().compareTo(w2.getWriteInsId())).collect(Collectors.toList());
			for (WriteInsDTO w : writeInsList) {
				if (w != null) {
					CandidateResultType candidateResult = new CandidateResultType();

					// Set candidate information
					candidateResult.setCandidateInformation(getCandidateInformationType(w));

					// Set total of votes
					// Always is 1
					candidateResult.setCountOfVotesTotal(BigInteger.ONE);

					// Set list results
					// It will have one list
					if (w.getListIdentification() != null) {
						List<CandidateListResultType> listResults = new ArrayList<CandidateListResultType>();
						CandidateListResultType candidateListResult = new CandidateListResultType();
						candidateListResult.setListIdentification(w.getListIdentification());
						// WriteIns unchanged is 0
						ResultDetailType unchangedBallots = new ResultDetailType();
						unchangedBallots.setTotal(BigInteger.ZERO);
						candidateListResult.setCountOfvotesFromUnchangedBallots(unchangedBallots);
						// WriteIns unchanged is 1
						ResultDetailType changedBallots = new ResultDetailType();
						changedBallots.setTotal(BigInteger.ONE);
						candidateListResult.setCountOfvotesFromChangedBallots(changedBallots);
						listResults.add(candidateListResult);

						candidateResult.setListResults(listResults);
					}

					candidateResultList.add(candidateResult);
				}
			}
		}

		return candidateResultList;
	}

	/**
	 * This method gets the candidate information.
	 *
	 * @param candidateConfig
	 * @return the candidate information
	 */
	private CandidateInformationType getCandidateInformationType(final CandidateType candidateConfig) {

		CandidateInformationType candidateInformation = null;

		if (candidateConfig != null) {
			candidateInformation = new CandidateInformationType();

			candidateInformation.setCandidateIdentification(candidateConfig.getCandidateIdentification());
			candidateInformation.setCallName(candidateConfig.getCallName());
			candidateInformation.setFirstName(candidateConfig.getFirstName());
			candidateInformation.setFamilyName(candidateConfig.getFamilyName());
			candidateInformation.setCandidateText(getCandidateTextInfo(candidateConfig));
			if (candidateConfig.getReferenceOnPosition() != null) {
				candidateInformation.setCandidateReference(candidateConfig.getReferenceOnPosition());
			} else {
				candidateInformation.setCandidateReference(CounterConstants.CANDIDATE_REFERENCE);
			}

			// If there is not write-ins, the value is always true
			candidateInformation.setOfficialCandidateYesNo(true);
		}

		return candidateInformation;
	}

	/**
	 * This method get the default information for writeIns candidates.
	 *
	 * @param writeIns
	 * @return candidate information
	 */
	private CandidateInformationType getCandidateInformationType(final WriteInsDTO writeIns) {

		CandidateInformationType candidateInformation = null;

		if (writeIns != null) {
			candidateInformation = new CandidateInformationType();

			candidateInformation.setCandidateIdentification(writeIns.getWriteInsId());
			candidateInformation.setCandidateReference(CounterConstants.WRITE_INS_REFERENCE_CANDIDATE);

			// Split writeIns for space character, the first part
			// is the family name, and the second part the call name.
			// If space is not found then family name is the writeIns and
			// the call name is "-".
			String writeInsValue = writeIns.getWriteInsValue().trim();
			int indexOfSpace = writeInsValue.indexOf(CounterConstants.WRITE_INS_STR_TO_SPLIT);
			String callName = CounterConstants.WRITE_INS_NO_VALUE;
			if (indexOfSpace == -1) {
				candidateInformation.setFamilyName(writeInsValue.trim());
			} else {
				candidateInformation.setFamilyName(writeInsValue.substring(0, indexOfSpace).trim());
				callName = writeInsValue.substring(indexOfSpace).trim();
			}

			candidateInformation.setCallName(callName);

			candidateInformation.setOfficialCandidateYesNo(false);
		}

		return candidateInformation;
	}

	/**
	 * This method returns the candidate position from election.
	 *
	 * @param electionConfig
	 * @param candidateIdentification
	 * @return the candidate position
	 */
	private CandidatePositionType getCandidatePositionTypeFromCandId(final ElectionInformationType electionConfig,
			final String candidateIdentification) {

		CandidatePositionType candidatePosition = null;

		if (electionConfig != null && electionConfig.getList() != null && !electionConfig.getList().isEmpty() && candidateIdentification != null) {

			for (ListType list : electionConfig.getList()) {
				if (list.getCandidatePosition() != null && !list.getCandidatePosition().isEmpty()) {
					for (CandidatePositionType c : list.getCandidatePosition()) {
						if (c.getCandidateIdentification() != null && c.getCandidateIdentification().equals(candidateIdentification)) {
							candidatePosition = c;
							break;
						}
					}
				}
			}
		}

		return candidatePosition;
	}

	/**
	 * This method returns a list of candidate positions to add votes of alliances.
	 *
	 * @param electionConfig
	 * @param candidateIdentification
	 * @return the list of candidate position
	 */
	private List<CandidatePositionType> getCandidatePositionListTypeFromCandId(final ElectionInformationType electionConfig,
			final String candidateIdentification) {

		List<CandidatePositionType> candidatePositionList = new ArrayList<>();

		if (electionConfig != null && electionConfig.getList() != null && !electionConfig.getList().isEmpty() && candidateIdentification != null) {
			for (ListType list : electionConfig.getList()) {
				if (list.getCandidatePosition() != null && !list.getCandidatePosition().isEmpty()) {
					for (CandidatePositionType c : list.getCandidatePosition()) {
						if (c.getCandidateIdentification() != null && c.getCandidateIdentification().equals(candidateIdentification)) {
							candidatePositionList.add(c);
						}
					}
				}
			}
		}

		return candidatePositionList;
	}

	/**
	 * This method gets the text information of candidate.
	 *
	 * @param candidateConfig
	 * @return the text information
	 */
	private CandidateTextInformationType getCandidateTextInfo(final CandidateType candidateConfig) {

		CandidateTextInformationType candidateTextInfo = new CandidateTextInformationType();

		if (candidateConfig != null && candidateConfig.getCandidateText() != null && candidateConfig.getCandidateText().getCandidateTextInfo() != null
				&& !candidateConfig.getCandidateText().getCandidateTextInfo().isEmpty()) {

			List<CandidateTextInfo> candidateTextList = new ArrayList<CandidateTextInfo>();

			candidateConfig.getCandidateText().getCandidateTextInfo().forEach(cT -> {
				CandidateTextInfo candInfo = new CandidateTextInfo();
				// Language
				candInfo.setLanguage(LanguageType.fromValue(cT.getLanguage().value()));
				// Candidate text
				candInfo.setCandidateText(cT.getCandidateText());
				candidateTextList.add(candInfo);
			});
			candidateTextInfo.setCandidateTextInfo(candidateTextList);
		}

		return candidateTextInfo;
	}

	/**
	 * This method gets the changed votes of candidate.
	 *
	 * @param election
	 * @param candidateConfig
	 * @param listConfig
	 * @return ResultDetailType
	 */
	private ResultDetailType getChangedCandidateVotes(final CElection election, final CandidatePositionType candidateConfig,
			final ListType listConfig) {
		ResultDetailType resultChangedCandidates = new ResultDetailType();

		if (candidateConfig != null && candidateConfig.getCandidateListIdentification() != null && listConfig != null
				&& listConfig.getListIdentification() != null) {
			// Key for modified votes
			String modifiedKey = candidateConfig.getCandidateListIdentification() + CounterConstants.SEPARATOR_CHANGED_CANDIDATES + listConfig
					.getListIdentification();

			if (election != null && election.getChangedCandidates() != null && !election.getChangedCandidates().isEmpty() && election
					.getChangedCandidates().containsKey(modifiedKey)) {

				// Get votes from map
				resultChangedCandidates.setTotal(election.getChangedCandidates().get(modifiedKey));
			}

			if (resultChangedCandidates.getTotal() == null) {
				resultChangedCandidates.setTotal(BigInteger.ZERO);
			}
		} else {
			resultChangedCandidates.setTotal(BigInteger.ZERO);
		}

		return resultChangedCandidates;
	}

	/**
	 * This method gets the unchanged votes of candidate.
	 *
	 * @param election
	 * @param candidateConfigId
	 * @param listConfig
	 * @return ResultDetailType
	 */
	private ResultDetailType getUnchangedCandidateVotes(final CElection election, final String candidateConfigId, final ListType listConfig) {
		ResultDetailType resultUnchangedCandidates = new ResultDetailType();

		if (listConfig != null && listConfig.getCandidatePosition() != null && !listConfig.getCandidatePosition().isEmpty()
				&& candidateConfigId != null && election != null && election.getUnchangedCandidates() != null && !election.getUnchangedCandidates()
				.isEmpty()) {
			// Get candidates of list
			List<String> candidatesOfList = listConfig.getCandidatePosition().stream().map(c -> c.getCandidateListIdentification())
					.collect(Collectors.toList());
			// If it is a candidate of list
			if (candidatesOfList != null && !candidatesOfList.isEmpty() && candidatesOfList.contains(candidateConfigId)) {
				resultUnchangedCandidates.setTotal(election.getUnchangedCandidates().get(candidateConfigId));
			}
			if (resultUnchangedCandidates.getTotal() == null) {
				resultUnchangedCandidates.setTotal(BigInteger.ZERO);
			}
		} else {
			resultUnchangedCandidates.setTotal(BigInteger.ZERO);
		}

		return resultUnchangedCandidates;
	}

	/**
	 * Check if election has only the empty list and it is a Only Candidates
	 *
	 * @param electionConfig
	 * @return
	 */
	private boolean isOnlyCandidate(final ElectionInformationType electionConfig) {

		boolean onlyEmptyList = false;

		if (electionConfig.getList() != null && !electionConfig.getList().isEmpty() && electionConfig.getList().size() == 1) {
			onlyEmptyList = electionConfig.getList().get(0).isListEmpty();
		}

		return onlyEmptyList;
	}

}
