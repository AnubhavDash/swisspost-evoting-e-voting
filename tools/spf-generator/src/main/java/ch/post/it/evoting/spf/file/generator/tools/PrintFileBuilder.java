/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.spf.file.generator.tools;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;

import ch.post.it.evoting.spf.file.generator.model.ContestType;
import ch.post.it.evoting.spf.file.generator.model.ElectionType;
import ch.post.it.evoting.spf.file.generator.model.VoteType;
import ch.post.it.evoting.spf.file.generator.model.VotingCardList;
import ch.post.it.evoting.spf.file.generator.model.VotingCardType;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.DirectoryException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.FileHandlingException;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.csv.ChoiceCode;
import ch.post.it.evoting.tools.commons.model.integration.csv.PrintingDataCSVRow;
import ch.post.it.evoting.tools.commons.model.integration.csv.VotingCardAliasToIdCSVRow;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCBallotBox;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DataConfig;
import ch.post.it.evoting.tools.commons.utils.CsvFileUtils;

/**
 * The type print file builder.
 */
public class PrintFileBuilder {

	/**
	 * The constant CSV_SUFFIX.
	 */
	public static final String CSV_SUFFIX = ".csv";

	/**
	 * The constant COMMA_DELIMITER.
	 */
	public static final String COMMA_DELIMITER = ",";

	public static final String TEMP_FOLDER = "tmp";

	/**
	 * Constructor
	 */
	private PrintFileBuilder() {

	}

	/**
	 * Returns a VotingCardList to generate the print file.
	 *
	 * @param printingDataPath
	 * @param printingDataPattern
	 * @param votingCardAliasToIdPath
	 * @param dataConfig
	 * @return
	 * @throws BaseException
	 */
	public static VotingCardList buildEvotingPrint(final String printingDataPath, final String printingDataPattern,
			final String votingCardAliasToIdPath, final DataConfig dataConfig) throws BaseException {

		LogHelper.log(LogAction.SPF, "Starting creation evoting-print file", LogSeverity.DEBUG);

		if (printingDataPath == null) {
			throw new DirectoryException("Printing data directory not found", ErrorCode.FILE_NOT_FOUND);
		}

		if (dataConfig == null || dataConfig.getElectionEvent() == null || dataConfig.getElectionEvent().getBallotBoxes() == null || dataConfig
				.getElectionEvent().getBallotBoxes().isEmpty()) {
			throw new ValidationException("No information in dataConfig", ErrorCode.CONTENT_NOT_VALID);
		}
		VotingCardList printingFile = new VotingCardList();

		// Create contest
		ContestType contest = new ContestType();
		contest.setContestIdentification(dataConfig.getElectionEvent().getAlias());
		contest.setVotingCard(
				createListOfVotingCards(dataConfig.getElectionEvent().getBallotBoxes(), getVotingCardsIdForVCSMap(votingCardAliasToIdPath),
						printingDataPath, printingDataPattern));
		printingFile.setContest(contest);

		return printingFile;
	}

	/**
	 * Create a list of voting cards for contest
	 *
	 * @param ballotBoxes
	 * @param votingCardAliasForVCSMap
	 * @param printingDataPath
	 * @param printingDataPattern
	 * @return
	 * @throws BaseException
	 */
	private static List<VotingCardType> createListOfVotingCards(List<DCBallotBox> ballotBoxes,
			Map<String, List<VotingCardAliasToIdCSVRow>> votingCardAliasForVCSMap, String printingDataPath, String printingDataPattern)
			throws BaseException {

		if (ballotBoxes == null || ballotBoxes.isEmpty() || votingCardAliasForVCSMap == null || votingCardAliasForVCSMap.isEmpty()) {
			throw new ValidationException("Ballot boxes in dataConfig or voting card alias are empty", ErrorCode.CONTENT_NOT_VALID);
		}

		/* Copy all searched files in a temporal folder.
		 * It makes the access to files easily (knowing the
		 * voting card set) and it avoids loops to find this
		 * files later so it's got an improvement of the
		 * management of the memory.
		 * */
		copyPatternFilesInAFolder(printingDataPath, ballotBoxes, printingDataPattern, TEMP_FOLDER);

		List<VotingCardType> listOfVotingCards = new ArrayList<>();
		// Create all voting cards for each ballot boxes
		for (DCBallotBox bb : ballotBoxes) {
			if (bb.getVcsAlias() == null || bb.getVcsAlias().isEmpty() || bb.getVcsId() == null || bb.getVcsId().isEmpty()
					|| bb.getCountingCircles() == null || bb.getCountingCircles().isEmpty()) {
				throw new ValidationException("Ballot box properties are empty for dataConfig", ErrorCode.CONTENT_NOT_VALID);
			}
			LogHelper.log(LogAction.SPF, "Ballot box " + bb.getId(), LogSeverity.DEBUG);

			/* Getting the voting cards from the csv file,
			 * knowing searched the voting card set.
			 */
			Map<String, PrintingDataCSVRow> votingCardByPrintingRowMap = getPrintingDataRows(printingDataPath, TEMP_FOLDER, bb.getVcsId());

			// Create vote list for this ballot box
			List<VoteType> voteList = VotePrintBuilder.createVoteList(bb.getCountingCircles());
			Map<String, String> primeNumbersByIdAnswers = VotePrintBuilder.getPrimeNumbersByIdAnswers();

			// Create election list for this ballot box
			List<ElectionType> electionList = ElectionPrintBuilder.createElectionList(bb.getCountingCircles());
			Map<String, String> primeNumbersByIdList = ElectionPrintBuilder.getPrimeNumbersByIdList();
			Map<String, List<BigInteger>> primeNumbersByIdCandidate = ElectionPrintBuilder.getPrimeNumbersByIdCandidate();

			Map<String, String> printingChoiceCodesMap;
			// Check all voting cards for current ballot box
			for (VotingCardAliasToIdCSVRow votingCardAlias : votingCardAliasForVCSMap.get(bb.getVcsAlias())) {

				LogHelper.log(LogAction.SPF, "Getting choice codes for voting card " + votingCardAlias.getVotingCardAlias(), LogSeverity.DEBUG);

				VotingCardType votingCardToPrintFile = new VotingCardType();

				votingCardToPrintFile.setVoterIdentification(votingCardAlias.getVotingCardAlias());
				votingCardToPrintFile.setVotingCardId(votingCardAlias.getVotingCardId());
				votingCardToPrintFile.setStartVotingKey(votingCardByPrintingRowMap.get(votingCardAlias.getVotingCardId()).getStartVotingKey());
				votingCardToPrintFile.setBallotCastingKey(votingCardByPrintingRowMap.get(votingCardAlias.getVotingCardId()).getBallotCastingKey());
				votingCardToPrintFile.setVoteCastCode(votingCardByPrintingRowMap.get(votingCardAlias.getVotingCardId()).getVoteCastCode());

				printingChoiceCodesMap = getChoiceCodeByPrimeNumberMap(
						votingCardByPrintingRowMap.get(votingCardAlias.getVotingCardId()).getChoiceCodes());

				// If vote list exists then to update with choice code
				if (voteList != null && !voteList.isEmpty()) {
					List<VoteType> copyVoteList = VotePrintBuilder
							.updateVoteListWithChoiceCodes(voteList, printingChoiceCodesMap, primeNumbersByIdAnswers);
					votingCardToPrintFile.setVote(copyVoteList);
				}
				// If election list exists then to update with choice code
				if (electionList != null && !electionList.isEmpty()) {
					List<ElectionType> copyElectionList = ElectionPrintBuilder
							.updateElectionListWithChoiceCodes(electionList, printingChoiceCodesMap, primeNumbersByIdList, primeNumbersByIdCandidate);
					votingCardToPrintFile.setElection(copyElectionList);
				}

				listOfVotingCards.add(votingCardToPrintFile);
			}
		}

		//Once the process finished, delete the created folder
		deleteTempDirectory(printingDataPath, TEMP_FOLDER);

		return listOfVotingCards;
	}

	/**
	 * Creates a map of choice codes by prime numbers.
	 *
	 * @param printingChoiceCodes
	 * @return
	 */
	private static Map<String, String> getChoiceCodeByPrimeNumberMap(List<ChoiceCode> printingChoiceCodes) {

		Map<String, String> choiceCodeMap = null;

		if (printingChoiceCodes != null && !printingChoiceCodes.isEmpty()) {
			choiceCodeMap = new HashMap<>(printingChoiceCodes.size());

			for (ChoiceCode cCode : printingChoiceCodes) {
				choiceCodeMap.put(cCode.getPrimeNumber(), cCode.getReturnCode());
			}
		}

		return choiceCodeMap;
	}

	/**
	 * Generates a map that contains the list of voting cards by each voting card set.
	 *
	 * @param votingCardAliasToIdPath
	 * @return
	 * @throws FileHandlingException
	 */
	private static Map<String, List<VotingCardAliasToIdCSVRow>> getVotingCardsIdForVCSMap(String votingCardAliasToIdPath)
			throws FileHandlingException {

		LogHelper.log(LogAction.SPF, "Get map with voting card alias", LogSeverity.DEBUG);

		Map<String, List<VotingCardAliasToIdCSVRow>> votingCardsIdForVCSMap = null;

		// Read the file
		List<String[]> votingCardAliasToIdRows = CsvFileUtils.readCsv(votingCardAliasToIdPath, COMMA_DELIMITER, true);

		List<VotingCardAliasToIdCSVRow> votingCardAliasList = new ArrayList<>();
		Set<String> vcsAliasSet = new TreeSet<>();
		VotingCardAliasToIdCSVRow votingCardAliasToIdRow;

		// Get list of voting card alias and list of voting card alias set
		for (String[] row : votingCardAliasToIdRows) {
			votingCardAliasToIdRow = new VotingCardAliasToIdCSVRow(row);
			votingCardAliasList.add(votingCardAliasToIdRow);
			vcsAliasSet.add(votingCardAliasToIdRow.getVotingCardSetAlias());
		}

		// Build the map
		if (!vcsAliasSet.isEmpty() && !votingCardAliasList.isEmpty()) {
			votingCardsIdForVCSMap = new HashMap<>(vcsAliasSet.size());
			for (String vcsAlias : vcsAliasSet) {
				List<VotingCardAliasToIdCSVRow> vcaForVcsList = votingCardAliasList.stream().filter(o -> o.getVotingCardSetAlias().equals(vcsAlias))
						.collect(Collectors.toList());
				votingCardsIdForVCSMap.put(vcsAlias, vcaForVcsList);
			}
		}

		return votingCardsIdForVCSMap;
	}

	/**
	 * Copy all pattern files in a temporal folder.
	 *
	 * @param printingDataPath
	 * @param ballotBoxes
	 * @param printingDataPattern
	 * @param folderName
	 * @throws FileHandlingException
	 */
	private static void copyPatternFilesInAFolder(final String printingDataPath, final List<DCBallotBox> ballotBoxes,
			final String printingDataPattern, final String folderName) throws FileHandlingException {

		List<String> vcsIdList = ballotBoxes.stream().map(bb -> bb.getVcsId()).collect(Collectors.toList());

		try {
			DirectoryStream<Path> streamPrintingFolder = Files.newDirectoryStream(Paths.get(printingDataPath));

			Path newPath = Paths.get(printingDataPath + File.separator + folderName);
			//Check if newPath already exists to clean it
			if (newPath.toFile().exists()) {
				FileUtils.deleteDirectory(newPath.toFile());
			}
			Path newDirectory = Files.createDirectory(newPath);
			// Copy all csv files in a directory
			for (Path path : streamPrintingFolder) {
				if (vcsIdList.contains(path.getFileName().toString())) {
					DirectoryStream<Path> streamPrintingCSV = Files.newDirectoryStream(path);
					for (Path csvPath : streamPrintingCSV) {
						if (csvPath.getFileName().toString().startsWith(printingDataPattern) && csvPath.getFileName().toString()
								.endsWith(CSV_SUFFIX)) {
							LogHelper.log(LogAction.SPF, "copy in TEST " + path.getFileName(), LogSeverity.DEBUG);
							FileUtils.copyFileToDirectory(csvPath.toFile(), newDirectory.toFile());
							Path oldFile = Paths.get(newDirectory.toString() + File.separator + csvPath.getFileName());
							Path newFile = Paths.get(newDirectory.toString() + File.separator + path.getFileName().toString() + CSV_SUFFIX);
							Files.move(oldFile, newFile);
						}
					}
					streamPrintingCSV.close();
				}
			}
			streamPrintingFolder.close();

		} catch (IOException e) {
			throw new FileHandlingException("Error reading printing csv.", ErrorCode.ERROR_PARSING_FILE);
		}
	}

	/**
	 * This method returns a map of voting cards in requested csv.
	 *
	 * @param printingDataPath
	 * @param folderName
	 * @param vcsId
	 * @return
	 * @throws FileHandlingException
	 * @throws ValidationException
	 */
	private static Map<String, PrintingDataCSVRow> getPrintingDataRows(final String printingDataPath, final String folderName, final String vcsId)
			throws FileHandlingException, ValidationException {
		LogHelper.log(LogAction.SPF, "Getting map for " + vcsId, LogSeverity.DEBUG);
		//Get the file
		Path newPath = Paths.get(printingDataPath + File.separator + folderName + File.separator + vcsId + CSV_SUFFIX);
		//Read csv file
		List<String[]> rows = CsvFileUtils.readCsvInputStream(newPath.toString(), null);
		Map<String, PrintingDataCSVRow> printingDataMap = new HashMap<>(rows.size());
		//Put voting cards to map
		for (String[] row : rows) {
			PrintingDataCSVRow rowToObject = new PrintingDataCSVRow(row);
			printingDataMap.put(rowToObject.getVotingCardId(), rowToObject);
		}

		return printingDataMap;
	}

	/**
	 * It deletes the given directory.
	 *
	 * @param printingDataPath
	 * @param folderName
	 * @throws FileHandlingException
	 */
	private static void deleteTempDirectory(final String printingDataPath, final String folderName) throws FileHandlingException {

		File folderDirectory = new File(printingDataPath + File.separator + folderName);

		try {
			if (folderDirectory.exists()) {
				FileUtils.deleteDirectory(folderDirectory);
			}

		} catch (IOException e) {
			throw new FileHandlingException(e.getMessage(), ErrorCode.ERROR_PARSING_FILE);
		}
	}
}
