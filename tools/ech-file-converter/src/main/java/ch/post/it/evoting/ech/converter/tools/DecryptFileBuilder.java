/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.io.File;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.DirectoryException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCAnswer;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCBallotBox;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCCandidate;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCCandidatePosition;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCCountingCircle;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCDomainOfInfluence;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCElection;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCList;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCQuestion;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCVote;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DataConfig;
import ch.post.it.evoting.tools.commons.model.integration.sdf.BallotBoxType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.BallotElectionType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.BallotVoteType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.CountingCircleType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.DomainOfInfluenceType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.ElectionType;
import ch.post.it.evoting.tools.commons.model.integration.sdf.Results;
import ch.post.it.evoting.tools.commons.model.integration.sdf.VoteType;
import ch.post.it.evoting.tools.commons.utils.CsvFileUtils;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierMetadata;

/**
 * The type Sdf builder.
 */
public class DecryptFileBuilder {

	private int castedBallot = 0;

	private String usedAuth = "";

	/**
	 * Constructor
	 */
	public DecryptFileBuilder() {
		usedAuth = "";
		castedBallot = 0;
	}

	/**
	 * Build decrypt file results.
	 *
	 * @param ballotsPath
	 * @param decryptedOutputName
	 * @param dataConfig
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param abCaChainPath
	 * @param verifySign
	 * @return the result
	 * @throws BaseException
	 */
	public Results buildDecryptFile(String ballotsPath, String decryptedOutputName, DataConfig dataConfig, final String csrPath,
			final String electionExportPath, final String electionEventId, final List<String> abCaChainPath, final boolean verifySign)
			throws BaseException {
		LogHelper.log(LogAction.SDF, "Starting creation of evoting-decrypt file", LogSeverity.DEBUG);

		if (dataConfig == null || dataConfig.getElectionEvent() == null || dataConfig.getElectionEvent().getBallotBoxes() == null || dataConfig
				.getElectionEvent().getBallotBoxes().isEmpty()) {
			throw new ValidationException("Data config file is not valid", ErrorCode.CONTENT_NOT_VALID);
		}

		Results result = new Results();
		result.setContestIdentification(dataConfig.getElectionEvent().getAlias());
		result.setBallotsBox(
				getBallotBoxList(ballotsPath, decryptedOutputName, dataConfig, csrPath, electionExportPath, electionEventId, abCaChainPath,
						verifySign));

		result.setCastBallots(BigInteger.valueOf(castedBallot));
		return result;

	}

	/**
	 * Get the ballot list.
	 *
	 * @param ballotsPath
	 * @param decryptedOutputName
	 * @param dataConfig
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param abCaChainPath
	 * @param verifySign
	 * @return the list of ballot boxes
	 * @throws BaseException
	 */
	private List<BallotBoxType> getBallotBoxList(String ballotsPath, String decryptedOutputName, DataConfig dataConfig, final String csrPath,
			final String electionExportPath, final String electionEventId, final List<String> abCaChainPath, final boolean verifySign)
			throws BaseException {

		List<BallotBoxType> ballotBoxList;

		File[] ballotFiles = getBallotFiles(ballotsPath);
		ballotBoxList = new ArrayList<>();
		// Check in ballot folders
		for (File ballotDirectory : ballotFiles) {

			File[] ballotboxesFiles = getBallotBoxFiles(ballotDirectory);

			// Check in ballot box folders
			for (File ballotBoxDirectory : ballotboxesFiles) {

				LogHelper.log(LogAction.SDF, "Searching for decryptedOutput file in folder " + ballotBoxDirectory.getAbsolutePath(),
						LogSeverity.DEBUG);

				String decryptedFilePath = ballotBoxDirectory.getPath() + File.separator + decryptedOutputName;
				File decryptedFile = new File(decryptedFilePath);

				if (decryptedFile.exists()) {
					if (verifySign) {
						LogHelper.log(LogAction.APP, "Verify signature of files", LogSeverity.DEBUG);
						VerifierMetadata verifier = new VerifierMetadata();
						verifier.verifySignatureOfFiles(electionExportPath, csrPath, electionEventId, abCaChainPath, decryptedFilePath);
					}

					LogHelper.log(LogAction.SDF, "Reading " + decryptedFile.getAbsolutePath() + " file", LogSeverity.DEBUG);

					// Get data from decrypted csv
					List<String[]> decryptedContent = CsvFileUtils.readCsv(decryptedFilePath, null, false);

					// Create ballot box for sdf
					BallotBoxType ballotBox = new BallotBoxType();
					DCBallotBox bbFromDataConfig = dataConfig.getElectionEvent().getBallotBoxes().stream()
							.filter(o -> ballotBoxDirectory.getAbsolutePath().contains(o.getId())).findFirst().get();

					ballotBox.setBallotBoxIdentification(bbFromDataConfig.getAuthId());
					ballotBox.setCountingCircle(
							getCountingCircleList(bbFromDataConfig.getCountingCircles(), decryptedContent, bbFromDataConfig.getAuthId()));

					ballotBoxList.add(ballotBox);
				} else {
					LogHelper.log(LogAction.SDF, "File " + decryptedFile.getAbsolutePath() + " missing", LogSeverity.WARNING);
				}
			}
		}

		return ballotBoxList;
	}

	/**
	 * Get the directory of ballots.
	 *
	 * @param ballotsPath
	 * @return the list of files
	 * @throws BaseException
	 */
	private File[] getBallotFiles(String ballotsPath) throws BaseException {

		File ballotsDirectory = new File(ballotsPath);
		if (!ballotsDirectory.exists()) {
			throw new DirectoryException("Folder containing ballots does not exist", ErrorCode.FILE_NOT_FOUND);
		}

		File[] ballotFiles = ballotsDirectory.listFiles();

		if (ballotFiles == null) {
			throw new DirectoryException("Folder containing ballots is empty", ErrorCode.FILE_NOT_FOUND);
		}

		return ballotFiles;
	}

	/**
	 * Get the dictory of ballot boxes.
	 *
	 * @param ballotDirectory
	 * @return the lits of files
	 * @throws BaseException
	 */
	private File[] getBallotBoxFiles(File ballotDirectory) throws BaseException {

		LogHelper.log(LogAction.SDF, "Searching in folder " + ballotDirectory.getAbsolutePath(), LogSeverity.DEBUG);

		String ballotBoxesDirectoryPath = ballotDirectory.getPath() + File.separator + ConverterConstants.BALLOT_BOXES_DIRECTORY;
		File ballotBoxesDirectory = new File(ballotBoxesDirectoryPath);

		if (!ballotBoxesDirectory.exists()) {
			throw new DirectoryException("There is not a folder called ballotBoxes in " + ballotDirectory.getName() + " folder",
					ErrorCode.FILE_NOT_FOUND);
		}

		File[] ballotboxesFiles = ballotBoxesDirectory.listFiles();
		if (ballotboxesFiles == null) {
			throw new DirectoryException("Folder containing ballot boxes is empty", ErrorCode.FILE_NOT_FOUND);
		}

		return ballotboxesFiles;
	}

	/**
	 * Method to the a counting circle list
	 *
	 * @param ccFromDataConfig
	 * @param decryptedContent
	 * @param auth
	 * @return the list of counting circles
	 * @throws ValidationException
	 */
	private List<CountingCircleType> getCountingCircleList(List<DCCountingCircle> ccFromDataConfig, List<String[]> decryptedContent, String auth)
			throws ValidationException {

		LogHelper.log(LogAction.SDF, "Getting counting circle", LogSeverity.DEBUG);

		if (ccFromDataConfig == null || ccFromDataConfig.isEmpty()) {
			throw new ValidationException("Counting circle is empty for data config", ErrorCode.CONTENT_NOT_VALID);
		}

		List<CountingCircleType> ccList = new ArrayList<>();

		for (DCCountingCircle cc : ccFromDataConfig) {
			CountingCircleType countingCircle = new CountingCircleType();
			countingCircle.setCountingCircleIdentification(cc.getId());
			countingCircle.setDomainOfInfluence(getDomainOfInfluenceList(cc.getDomainOfInfluence(), decryptedContent, auth));
			ccList.add(countingCircle);
		}

		return ccList;
	}

	/**
	 * Get the doi list.
	 *
	 * @param doiListFromDataConfig
	 * @param decryptedContent
	 * @return the list of dois
	 * @throws ValidationException
	 */
	private List<DomainOfInfluenceType> getDomainOfInfluenceList(List<DCDomainOfInfluence> doiListFromDataConfig, List<String[]> decryptedContent,
			String auth) throws ValidationException {

		LogHelper.log(LogAction.SDF, "Getting domain of influence", LogSeverity.DEBUG);

		if (doiListFromDataConfig == null || doiListFromDataConfig.isEmpty()) {
			throw new ValidationException("Domain of influence is empty for data config", ErrorCode.CONTENT_NOT_VALID);
		}

		List<DomainOfInfluenceType> doiList = new ArrayList<>();
		for (DCDomainOfInfluence doi : doiListFromDataConfig) {
			doiList.add(getDoi(doi, decryptedContent, auth));
		}

		return doiList;
	}

	/**
	 * Get the doi.
	 *
	 * @param doiListFromDataConfig
	 * @param decryptedContent
	 * @param auth
	 * @return the domain of influence
	 */
	private DomainOfInfluenceType getDoi(DCDomainOfInfluence doiListFromDataConfig, List<String[]> decryptedContent, String auth) {
		DomainOfInfluenceType doi = new DomainOfInfluenceType();
		doi.setDomainOfInfluenceIdentification(doiListFromDataConfig.getId());
		// Vote
		List<VoteType> voteList = getVoteList(doiListFromDataConfig.getVotes(), decryptedContent, auth);
		if (voteList != null && !voteList.isEmpty()) {
			doi.setVote(voteList);
		}
		// Election
		List<ElectionType> electionList = getElectionList(doiListFromDataConfig.getElections(), decryptedContent, auth);
		if (electionList != null && !electionList.isEmpty()) {
			doi.setElection(electionList);
		}

		return doi;
	}

	/**
	 * Get the vote lists from data config.
	 *
	 * @param votes
	 * @param decryptedContent
	 * @return the list of votes
	 */
	private List<VoteType> getVoteList(List<DCVote> votes, List<String[]> decryptedContent, String auth) {

		LogHelper.log(LogAction.SDF, "Getting vote list", LogSeverity.DEBUG);

		List<VoteType> voteList = null;

		if (votes != null && !votes.isEmpty()) {
			voteList = new ArrayList<>();
			for (DCVote v : votes) {
				VoteType vote = new VoteType();
				vote.setVoteIdentification(v.getAlias());
				// Get a map with identifier by prime number
				Map<String, String> answerByPrimeNumberMap = getAnswerByPrimeNumberMap(v.getQuestions());
				// Get a list of ballot with chosen answers
				List<BallotVoteType> ballotList = getBallotVoteList(answerByPrimeNumberMap, decryptedContent, auth);
				vote.setBallot(ballotList);
				voteList.add(vote);
			}
		}

		return voteList;
	}

	/**
	 * Builds a map of answers identification by prime number.
	 *
	 * @param questions
	 * @return the map
	 */
	private Map<String, String> getAnswerByPrimeNumberMap(List<DCQuestion> questions) {

		LogHelper.log(LogAction.SDF, "Getting answers by prime number map", LogSeverity.DEBUG);

		Map<String, String> answerByPrimeNumberMap = new HashMap<>();

		if (questions != null && !questions.isEmpty()) {
			// Search in data config to get a map of answer's
			// alias by prime number.
			for (DCQuestion q : questions) {
				if (q.getOptions() != null) {
					for (DCAnswer answer : q.getOptions()) {
						if (answer != null && answer.getAlias() != null && !answer.getAlias().isEmpty()) {
							answerByPrimeNumberMap.put(answer.getPrimeNumber().toString(), answer.getAlias());
						}
					}
				}
			}
		}

		return answerByPrimeNumberMap;
	}

	/**
	 * Get lists of answers from answers by prime number map.
	 *
	 * @param answerByPrimeNumberMap
	 * @param decryptedContent
	 * @return the list of votes
	 */
	private List<BallotVoteType> getBallotVoteList(Map<String, String> answerByPrimeNumberMap, List<String[]> decryptedContent, String auth) {

		LogHelper.log(LogAction.SDF, "Getting list of answers", LogSeverity.DEBUG);

		List<BallotVoteType> ballotList = null;

		if (decryptedContent != null && !decryptedContent.isEmpty() && answerByPrimeNumberMap != null && !answerByPrimeNumberMap.isEmpty()) {
			ballotList = new ArrayList<>();
			for (String[] row : decryptedContent) {
				// In each change of authorization, a ballot is added
				if (usedAuth.isEmpty() || !usedAuth.equals(auth)) {
					castedBallot++;
				}
				// Get chosen answers for ballot
				List<String> chosenAnswerIdentificationList = new ArrayList<>();
				for (String s : row) {
					if (answerByPrimeNumberMap.get(s) != null) {
						chosenAnswerIdentificationList.add(answerByPrimeNumberMap.get(s));
					}
				}
				BallotVoteType ballot = new BallotVoteType();
				ballot.setChosenAnswerIdentification(chosenAnswerIdentificationList);
				ballotList.add(ballot);
			}
			usedAuth = auth;
		}

		return ballotList;
	}

	/**
	 * This method returns a list of election with the chosen candidates and
	 * lists.
	 *
	 * @param elections
	 * @param decryptedContent
	 * @param auth
	 * @return the list of elections
	 */
	private List<ElectionType> getElectionList(List<DCElection> elections, List<String[]> decryptedContent, String auth) {

		LogHelper.log(LogAction.SDF, "Getting election list", LogSeverity.DEBUG);

		List<ElectionType> electionList = null;

		if (elections != null && !elections.isEmpty()) {
			electionList = new ArrayList<>();
			for (DCElection dcElection : elections) {

				// Maps of identification by prime number
				Map<String, String> listsByPrimeNumberMap = null;
				Map<String, String> candidatesListByPrimeNumberMap = null;
				Map<String, String> candidatesByPrimeNumberMap = null;
				if (dcElection.getLists() != null && !dcElection.getLists().isEmpty()) {
					listsByPrimeNumberMap = getOptionByPrimeNumberMapList(dcElection.getLists());
					candidatesListByPrimeNumberMap = getOptionByPrimeNumberMapCandidateList(dcElection.getLists(), null);
					candidatesByPrimeNumberMap = getOptionByPrimeNumberMapCandidateId(dcElection.getLists(), null);

				} else {
					candidatesListByPrimeNumberMap = getOptionByPrimeNumberMapCandidateList(null, dcElection.getCandidates());
					candidatesByPrimeNumberMap = getOptionByPrimeNumberMapCandidateId(null, dcElection.getCandidates());
				}

				// Get ballots with chosen lists and candidates
				List<BallotElectionType> ballotElectionList = getBallotElectionList(listsByPrimeNumberMap, candidatesByPrimeNumberMap,
						candidatesListByPrimeNumberMap, dcElection.getWriteIns(), decryptedContent, auth);

				// Create election
				ElectionType election = new ElectionType();
				election.setElectionIdentification(dcElection.getAlias());
				election.setBallot(ballotElectionList);
				electionList.add(election);
			}
		}

		return electionList;
	}

	/**
	 * This method returns a map of alias list by prime number.
	 *
	 * @param lists
	 * @return the map
	 */
	private Map<String, String> getOptionByPrimeNumberMapList(List<DCList> lists) {

		LogHelper.log(LogAction.SDF, "Getting list by prime number map", LogSeverity.DEBUG);

		Map<String, String> optionByPrimeNumberMap = new HashMap<>();

		if (lists != null && !lists.isEmpty()) {
			for (DCList list : lists) {
				if (list.getAlias() != null && list.getPrimeNumber() != null) {
					optionByPrimeNumberMap.put(list.getPrimeNumber().toString(), list.getAlias());
				}
			}
		}

		return optionByPrimeNumberMap;
	}

	/**
	 * This method generates a map of candidate list id by prime number.
	 *
	 * @param lists
	 * @return the map
	 */
	private Map<String, String> getOptionByPrimeNumberMapCandidateList(List<DCList> lists, List<DCCandidate> candidates) {

		Map<String, String> optionByPrimeNumberMapCandidateList = new HashMap<>();

		if (lists != null && !lists.isEmpty()) {
			for (DCList list : lists) {
				if (list.getCandidatePositions() != null && !list.getCandidatePositions().isEmpty()) {
					for (DCCandidatePosition candidatePosition : list.getCandidatePositions()) {
						if (candidatePosition.getPrimeNumber() != null && !candidatePosition.getPrimeNumber().isEmpty()) {
							for (BigInteger primeNumber : candidatePosition.getPrimeNumber()) {
								optionByPrimeNumberMapCandidateList.put(primeNumber.toString(), candidatePosition.getCandidateListId());
							}
						}
					}
				}
			}
		} else if (candidates != null && !candidates.isEmpty()) {
			for (DCCandidate candidate : candidates) {
				if (candidate.isBlank() && candidate.getPrimeNumber() != null && !candidate.getPrimeNumber().isEmpty()) {
					for (BigInteger primeNumber : candidate.getPrimeNumber()) {
						optionByPrimeNumberMapCandidateList.put(primeNumber.toString(), candidate.getAlias());
					}
				}
			}
		}

		return optionByPrimeNumberMapCandidateList;
	}

	/**
	 * This method returns a map of candidate id by prime number.
	 *
	 * @param lists
	 * @param candidates
	 * @return the map
	 */
	private Map<String, String> getOptionByPrimeNumberMapCandidateId(List<DCList> lists, List<DCCandidate> candidates) {

		Map<String, String> optionByPrimeNumberMapCandidate = new HashMap<>();

		if (lists != null && !lists.isEmpty()) {
			// Map for blank candidates when list & candidates
			for (DCList list : lists) {
				if (list.getCandidatePositions() != null && !list.getCandidatePositions().isEmpty()) {
					for (DCCandidatePosition candidatePosition : list.getCandidatePositions()) {
						if (candidatePosition.getPrimeNumber() != null && !candidatePosition.getPrimeNumber().isEmpty() && candidatePosition
								.isBlank()) {
							for (BigInteger primeNumber : candidatePosition.getPrimeNumber()) {
								if (candidatePosition.isBlank()) {
									optionByPrimeNumberMapCandidate.put(primeNumber.toString(), null);
								}
							}
						}
					}
				}
			}
		} else if (candidates != null && !candidates.isEmpty()) {
			// Map for candidates when only candidates
			for (DCCandidate candidate : candidates) {
				if (!candidate.isBlank() && candidate.getPrimeNumber() != null && !candidate.getPrimeNumber().isEmpty()) {
					for (BigInteger primeNumber : candidate.getPrimeNumber()) {
						optionByPrimeNumberMapCandidate.put(primeNumber.toString(), candidate.getAlias());
					}
				}
			}
		}

		return optionByPrimeNumberMapCandidate;
	}

	/**
	 * This method returns a list of ballot election with lists and candidates.
	 *
	 * @param listsByPrimeNumberMap
	 * @param candidatesByPrimeNumberMap
	 * @param candidatesListByPrimeNumberMap
	 * @param decryptedContent
	 * @param auth
	 * @return the list of ballot election
	 */
	private List<BallotElectionType> getBallotElectionList(Map<String, String> listsByPrimeNumberMap, Map<String, String> candidatesByPrimeNumberMap,
			Map<String, String> candidatesListByPrimeNumberMap, List<String> writeInsOfElection, List<String[]> decryptedContent, String auth) {

		LogHelper.log(LogAction.SDF, "Getting list of ballot election", LogSeverity.DEBUG);

		List<BallotElectionType> ballotElectionList = null;

		if (decryptedContent != null && !decryptedContent.isEmpty()) {
			ballotElectionList = new ArrayList<>();
			for (String[] pnRow : decryptedContent) {
				// In each change of authorization, a ballot is added
				if (usedAuth.isEmpty() || !usedAuth.equals(auth)) {
					castedBallot++;
				}

				BallotElectionType ballot = new BallotElectionType();
				fillBallot(pnRow, listsByPrimeNumberMap, candidatesByPrimeNumberMap, candidatesListByPrimeNumberMap, writeInsOfElection, ballot);
				ballotElectionList.add(ballot);
			}
			usedAuth = auth;
		}

		return ballotElectionList;
	}

	/**
	 * This method fill a ballot with choice codes.
	 *
	 * @param pnRow
	 * @param listsByPrimeNumberMap
	 * @param candidatesByPrimeNumberMap
	 * @param candidatesListByPrimeNumberMap
	 * @param writeInsOfElection
	 * @param ballot
	 */
	private void fillBallot(String[] pnRow, Map<String, String> listsByPrimeNumberMap, Map<String, String> candidatesByPrimeNumberMap,
			Map<String, String> candidatesListByPrimeNumberMap, List<String> writeInsOfElection, BallotElectionType ballot) {

		if (pnRow != null) {
			List<String> chosenCandidateIdentificationList = new ArrayList<>();
			List<String> chosenCandidateListIdentificationList = new ArrayList<>();
			List<String> chosenWriteInsCandidateValueList = new ArrayList<>();

			for (String primeNumber : pnRow) {
				// Set chosen list id
				if (listsByPrimeNumberMap != null && !listsByPrimeNumberMap.isEmpty() && listsByPrimeNumberMap.get(primeNumber) != null) {
					ballot.setChosenListIdentification(listsByPrimeNumberMap.get(primeNumber));
					// Set chosen candidate list id
				} else if (candidatesListByPrimeNumberMap != null && !candidatesListByPrimeNumberMap.isEmpty()
						&& candidatesListByPrimeNumberMap.get(primeNumber) != null) {

					chosenCandidateListIdentificationList.add(candidatesListByPrimeNumberMap.get(primeNumber));

					if (candidatesByPrimeNumberMap != null && !candidatesByPrimeNumberMap.isEmpty()
							&& candidatesByPrimeNumberMap.get(primeNumber) != null) {
						chosenCandidateIdentificationList.add(candidatesByPrimeNumberMap.get(primeNumber));
					}
					// Set chosen candidate id
				} else if (candidatesByPrimeNumberMap != null && !candidatesByPrimeNumberMap.isEmpty()
						&& candidatesByPrimeNumberMap.get(primeNumber) != null) {
					chosenCandidateIdentificationList.add(candidatesByPrimeNumberMap.get(primeNumber));
					// Chosen options for writeIns
				} else if (primeNumber.contains(ConverterConstants.PATTERN_SPLIT_WRITE_INS)) {
					String[] splitedString = primeNumber.split(ConverterConstants.PATTERN_SPLIT_WRITE_INS);
					if (splitedString != null && splitedString.length == 2 && writeInsOfElection != null && writeInsOfElection
							.contains(splitedString[0])) {
						chosenWriteInsCandidateValueList.add(splitedString[1]);
					}
				}
			}

			ballot.setChosenCandidateIdentification(chosenCandidateIdentificationList);
			ballot.setChosenCandidateListIdentification(chosenCandidateListIdentificationList);
			if (!chosenWriteInsCandidateValueList.isEmpty()) {
				ballot.setChosenWriteInsCandidateValue(chosenWriteInsCandidateValueList);
			}
		}
	}

}
