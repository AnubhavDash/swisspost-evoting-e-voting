/*
 * (c) Copyright 2022 Swiss Post Ltd.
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

	private static final String DECOMPRESSED_VOTES_CSV = "decompressedVotes.csv";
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
	public Results buildDecryptFile(final String ballotsPath, final String decryptedOutputName, final DataConfig dataConfig, final String csrPath,
			final String electionExportPath, final String electionEventId, final List<String> abCaChainPath, final boolean verifySign)
			throws BaseException {
		LogHelper.log(LogAction.SDF, "Starting creation of evoting-decrypt file", LogSeverity.DEBUG);

		if (dataConfig == null || dataConfig.getElectionEvent() == null || dataConfig.getElectionEvent().getBallotBoxes() == null || dataConfig
				.getElectionEvent().getBallotBoxes().isEmpty()) {
			throw new ValidationException("Data config file is not valid", ErrorCode.CONTENT_NOT_VALID);
		}

		final Results result = new Results();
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
	private List<BallotBoxType> getBallotBoxList(final String ballotsPath, final String decryptedOutputName, final DataConfig dataConfig,
			final String csrPath,
			final String electionExportPath, final String electionEventId, final List<String> abCaChainPath, final boolean verifySign)
			throws BaseException {

		final List<BallotBoxType> ballotBoxList;

		final File[] ballotFiles = getBallotFiles(ballotsPath);
		ballotBoxList = new ArrayList<>();
		// Check in ballot folders
		for (final File ballotDirectory : ballotFiles) {

			final File[] ballotboxesFiles = getBallotBoxFiles(ballotDirectory);

			// Check in ballot box folders
			for (final File ballotBoxDirectory : ballotboxesFiles) {

				LogHelper.log(LogAction.SDF, "Searching for decryptedOutput file in folder " + ballotBoxDirectory.getAbsolutePath(),
						LogSeverity.DEBUG);

				final String decryptedFilePath = ballotBoxDirectory.getPath() + File.separator + decryptedOutputName;
				final File decryptedFile = new File(decryptedFilePath);

				if (decryptedFile.exists()) {
					// Currently, we do not have a signing key in the secure data manager.
					// The decompressedVotes.csv.metadata is not created at the moment.
					if (verifySign && !DECOMPRESSED_VOTES_CSV.equals(decryptedOutputName)) {
						LogHelper.log(LogAction.APP, "Verify signature of files", LogSeverity.DEBUG);
						final VerifierMetadata verifier = new VerifierMetadata();
						verifier.verifySignatureOfFiles(electionExportPath, csrPath, electionEventId, abCaChainPath, decryptedFilePath);
					}

					LogHelper.log(LogAction.SDF, "Reading " + decryptedFile.getAbsolutePath() + " file", LogSeverity.DEBUG);

					// Get data from decrypted csv
					final List<String[]> decryptedContent = CsvFileUtils.readCsv(decryptedFilePath, null, false);

					// Create ballot box for sdf
					final BallotBoxType ballotBox = new BallotBoxType();
					final DCBallotBox bbFromDataConfig = dataConfig.getElectionEvent().getBallotBoxes().stream()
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
	private File[] getBallotFiles(final String ballotsPath) throws BaseException {

		final File ballotsDirectory = new File(ballotsPath);
		if (!ballotsDirectory.exists()) {
			throw new DirectoryException("Folder containing ballots does not exist", ErrorCode.FILE_NOT_FOUND);
		}

		final File[] ballotFiles = ballotsDirectory.listFiles();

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
	private File[] getBallotBoxFiles(final File ballotDirectory) throws BaseException {

		LogHelper.log(LogAction.SDF, "Searching in folder " + ballotDirectory.getAbsolutePath(), LogSeverity.DEBUG);

		final String ballotBoxesDirectoryPath = ballotDirectory.getPath() + File.separator + ConverterConstants.BALLOT_BOXES_DIRECTORY;
		final File ballotBoxesDirectory = new File(ballotBoxesDirectoryPath);

		if (!ballotBoxesDirectory.exists()) {
			throw new DirectoryException("There is not a folder called ballotBoxes in " + ballotDirectory.getName() + " folder",
					ErrorCode.FILE_NOT_FOUND);
		}

		final File[] ballotboxesFiles = ballotBoxesDirectory.listFiles();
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
	private List<CountingCircleType> getCountingCircleList(final List<DCCountingCircle> ccFromDataConfig, final List<String[]> decryptedContent,
			final String auth)
			throws ValidationException {

		LogHelper.log(LogAction.SDF, "Getting counting circle", LogSeverity.DEBUG);

		if (ccFromDataConfig == null || ccFromDataConfig.isEmpty()) {
			throw new ValidationException("Counting circle is empty for data config", ErrorCode.CONTENT_NOT_VALID);
		}

		final List<CountingCircleType> ccList = new ArrayList<>();

		for (final DCCountingCircle cc : ccFromDataConfig) {
			final CountingCircleType countingCircle = new CountingCircleType();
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
	private List<DomainOfInfluenceType> getDomainOfInfluenceList(final List<DCDomainOfInfluence> doiListFromDataConfig,
			final List<String[]> decryptedContent,
			final String auth) throws ValidationException {

		LogHelper.log(LogAction.SDF, "Getting domain of influence", LogSeverity.DEBUG);

		if (doiListFromDataConfig == null || doiListFromDataConfig.isEmpty()) {
			throw new ValidationException("Domain of influence is empty for data config", ErrorCode.CONTENT_NOT_VALID);
		}

		final List<DomainOfInfluenceType> doiList = new ArrayList<>();
		for (final DCDomainOfInfluence doi : doiListFromDataConfig) {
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
	private DomainOfInfluenceType getDoi(final DCDomainOfInfluence doiListFromDataConfig, final List<String[]> decryptedContent, final String auth) {
		final DomainOfInfluenceType doi = new DomainOfInfluenceType();
		doi.setDomainOfInfluenceIdentification(doiListFromDataConfig.getId());
		// Vote
		final List<VoteType> voteList = getVoteList(doiListFromDataConfig.getVotes(), decryptedContent, auth);
		if (voteList != null && !voteList.isEmpty()) {
			doi.setVote(voteList);
		}
		// Election
		final List<ElectionType> electionList = getElectionList(doiListFromDataConfig.getElections(), decryptedContent, auth);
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
	private List<VoteType> getVoteList(final List<DCVote> votes, final List<String[]> decryptedContent, final String auth) {

		LogHelper.log(LogAction.SDF, "Getting vote list", LogSeverity.DEBUG);

		List<VoteType> voteList = null;

		if (votes != null && !votes.isEmpty()) {
			voteList = new ArrayList<>();
			for (final DCVote v : votes) {
				final VoteType vote = new VoteType();
				vote.setVoteIdentification(v.getAlias());
				// Get a map with identifier by prime number
				final Map<String, String> answerByPrimeNumberMap = getAnswerByPrimeNumberMap(v.getQuestions());
				// Get a list of ballot with chosen answers
				final List<BallotVoteType> ballotList = getBallotVoteList(answerByPrimeNumberMap, decryptedContent, auth);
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
	private Map<String, String> getAnswerByPrimeNumberMap(final List<DCQuestion> questions) {

		LogHelper.log(LogAction.SDF, "Getting answers by prime number map", LogSeverity.DEBUG);

		final Map<String, String> answerByPrimeNumberMap = new HashMap<>();

		if (questions != null && !questions.isEmpty()) {
			// Search in data config to get a map of answer's
			// alias by prime number.
			for (final DCQuestion q : questions) {
				if (q.getOptions() != null) {
					for (final DCAnswer answer : q.getOptions()) {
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
	private List<BallotVoteType> getBallotVoteList(final Map<String, String> answerByPrimeNumberMap, final List<String[]> decryptedContent,
			final String auth) {

		LogHelper.log(LogAction.SDF, "Getting list of answers", LogSeverity.DEBUG);

		List<BallotVoteType> ballotList = null;

		if (decryptedContent != null && !decryptedContent.isEmpty() && answerByPrimeNumberMap != null && !answerByPrimeNumberMap.isEmpty()) {
			ballotList = new ArrayList<>();
			for (final String[] row : decryptedContent) {
				// In each change of authorization, a ballot is added
				if (usedAuth.isEmpty() || !usedAuth.equals(auth)) {
					castedBallot++;
				}
				// Get chosen answers for ballot
				final List<String> chosenAnswerIdentificationList = new ArrayList<>();
				for (final String s : row) {
					if (answerByPrimeNumberMap.get(s) != null) {
						chosenAnswerIdentificationList.add(answerByPrimeNumberMap.get(s));
					}
				}
				final BallotVoteType ballot = new BallotVoteType();
				ballot.setChosenAnswerIdentification(chosenAnswerIdentificationList);
				ballotList.add(ballot);
			}
			usedAuth = auth;
		}

		return ballotList;
	}

	/**
	 * This method returns a list of election with the chosen candidates and lists.
	 *
	 * @param elections
	 * @param decryptedContent
	 * @param auth
	 * @return the list of elections
	 */
	private List<ElectionType> getElectionList(final List<DCElection> elections, final List<String[]> decryptedContent, final String auth) {

		LogHelper.log(LogAction.SDF, "Getting election list", LogSeverity.DEBUG);

		List<ElectionType> electionList = null;

		if (elections != null && !elections.isEmpty()) {
			electionList = new ArrayList<>();
			for (final DCElection dcElection : elections) {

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
				final List<BallotElectionType> ballotElectionList = getBallotElectionList(listsByPrimeNumberMap, candidatesByPrimeNumberMap,
						candidatesListByPrimeNumberMap, dcElection.getWriteIns(), decryptedContent, auth);

				// Create election
				final ElectionType election = new ElectionType();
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
	private Map<String, String> getOptionByPrimeNumberMapList(final List<DCList> lists) {

		LogHelper.log(LogAction.SDF, "Getting list by prime number map", LogSeverity.DEBUG);

		final Map<String, String> optionByPrimeNumberMap = new HashMap<>();

		if (lists != null && !lists.isEmpty()) {
			for (final DCList list : lists) {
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
	private Map<String, String> getOptionByPrimeNumberMapCandidateList(final List<DCList> lists, final List<DCCandidate> candidates) {

		final Map<String, String> optionByPrimeNumberMapCandidateList = new HashMap<>();

		if (lists != null && !lists.isEmpty()) {
			for (final DCList list : lists) {
				if (list.getCandidatePositions() != null && !list.getCandidatePositions().isEmpty()) {
					for (final DCCandidatePosition candidatePosition : list.getCandidatePositions()) {
						if (candidatePosition.getPrimeNumber() != null && !candidatePosition.getPrimeNumber().isEmpty()) {
							for (final BigInteger primeNumber : candidatePosition.getPrimeNumber()) {
								optionByPrimeNumberMapCandidateList.put(primeNumber.toString(), candidatePosition.getCandidateListId());
							}
						}
					}
				}
			}
		} else if (candidates != null && !candidates.isEmpty()) {
			for (final DCCandidate candidate : candidates) {
				if (candidate.isBlank() && candidate.getPrimeNumber() != null && !candidate.getPrimeNumber().isEmpty()) {
					for (final BigInteger primeNumber : candidate.getPrimeNumber()) {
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
	private Map<String, String> getOptionByPrimeNumberMapCandidateId(final List<DCList> lists, final List<DCCandidate> candidates) {

		final Map<String, String> optionByPrimeNumberMapCandidate = new HashMap<>();

		if (lists != null && !lists.isEmpty()) {
			// Map for blank candidates when list & candidates
			for (final DCList list : lists) {
				if (list.getCandidatePositions() != null && !list.getCandidatePositions().isEmpty()) {
					for (final DCCandidatePosition candidatePosition : list.getCandidatePositions()) {
						if (candidatePosition.getPrimeNumber() != null && !candidatePosition.getPrimeNumber().isEmpty() && candidatePosition
								.isBlank()) {
							for (final BigInteger primeNumber : candidatePosition.getPrimeNumber()) {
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
			for (final DCCandidate candidate : candidates) {
				if (!candidate.isBlank() && candidate.getPrimeNumber() != null && !candidate.getPrimeNumber().isEmpty()) {
					for (final BigInteger primeNumber : candidate.getPrimeNumber()) {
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
	private List<BallotElectionType> getBallotElectionList(final Map<String, String> listsByPrimeNumberMap,
			final Map<String, String> candidatesByPrimeNumberMap,
			final Map<String, String> candidatesListByPrimeNumberMap, final List<String> writeInsOfElection, final List<String[]> decryptedContent,
			final String auth) {

		LogHelper.log(LogAction.SDF, "Getting list of ballot election", LogSeverity.DEBUG);

		List<BallotElectionType> ballotElectionList = null;

		if (decryptedContent != null && !decryptedContent.isEmpty()) {
			ballotElectionList = new ArrayList<>();
			for (final String[] pnRow : decryptedContent) {
				// In each change of authorization, a ballot is added
				if (usedAuth.isEmpty() || !usedAuth.equals(auth)) {
					castedBallot++;
				}

				final BallotElectionType ballot = new BallotElectionType();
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
	private void fillBallot(final String[] pnRow, final Map<String, String> listsByPrimeNumberMap,
			final Map<String, String> candidatesByPrimeNumberMap,
			final Map<String, String> candidatesListByPrimeNumberMap, final List<String> writeInsOfElection, final BallotElectionType ballot) {

		if (pnRow != null) {
			final List<String> chosenCandidateIdentificationList = new ArrayList<>();
			final List<String> chosenCandidateListIdentificationList = new ArrayList<>();
			final List<String> chosenWriteInsCandidateValueList = new ArrayList<>();

			for (final String primeNumber : pnRow) {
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
					final String[] splitedString = primeNumber.split(ConverterConstants.PATTERN_SPLIT_WRITE_INS);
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
