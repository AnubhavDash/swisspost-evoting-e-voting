/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FileUtils;

import ch.post.it.evoting.ech.converter.constants.CSVHeaders;
import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.ech.converter.model.output.SIVOutputCSVRow;
import ch.post.it.evoting.ech.converter.utils.BuildersUtils;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.DirectoryException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.FileHandlingException;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.csv.SIVCSVRow;
import ch.post.it.evoting.tools.commons.model.integration.csv.VotingCardAliasToIdCSVRow;
import ch.post.it.evoting.tools.commons.utils.CsvFileUtils;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierCsv;

/**
 * The type Siv builder.
 */
public class SIVBuilder {

	/**
	 * constructor
	 */
	private SIVBuilder() {

	}

	/**
	 * Build siv output csv rows list.
	 *
	 * @param votingCardAliasToIdPath
	 * @param ballotsSourcePath
	 * @param sivFileName
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param ballotBoxFilename
	 * @param electionInformationContentPath
	 * @param abCaChainPath
	 * @return
	 */
	public static List<SIVOutputCSVRow> buildSIVOutputCSVRows(String votingCardAliasToIdPath, String ballotsSourcePath, String sivFileName,
			final String csrPath, final String electionExportPath, final String electionEventId, final String ballotBoxFilename,
			final String electionInformationContentPath, final List<String> abCaChainPath, final boolean verifySign) throws BaseException {
		LogHelper.log(LogAction.SIV, "Starting creation SIV file", LogSeverity.DEBUG);

		List<SIVOutputCSVRow> sivOutput = new ArrayList<>();
		sivOutput.add(generateHeaders());

		HashMap<String, String> mapIdAlias = getVotingCardMapIdToAlias(votingCardAliasToIdPath);

		LogHelper.log(LogAction.SIV, "Searching for SIV files in directory " + ballotsSourcePath, LogSeverity.DEBUG);
		searchInBallotsDirectory(ballotsSourcePath, sivFileName, sivOutput, mapIdAlias, csrPath, electionExportPath, electionEventId,
				ballotBoxFilename, electionInformationContentPath, abCaChainPath, verifySign);

		return sivOutput;
	}

	/**
	 * Method to read ballots directory and build a SIV file
	 *
	 * @param ballotsSourcePath
	 * @param sivFileName
	 * @param sivOutput
	 * @param mapIdAlias
	 * @param verifySign
	 * @throws BaseException
	 */
	private static void searchInBallotsDirectory(String ballotsSourcePath, String sivFileName, List<SIVOutputCSVRow> sivOutput,
			HashMap<String, String> mapIdAlias, final String csrPath, final String electionExportPath, final String electionEventId,
			final String ballotBoxFilename, final String electionInformationContentPath, final List<String> abCaChainPath, final boolean verifySign)
			throws BaseException {
		File ballotsDirectory = new File(ballotsSourcePath);
		if (ballotsDirectory.exists()) {
			File[] ballotFiles = ballotsDirectory.listFiles();

			if (ballotFiles == null) {
				throw new DirectoryException("Folder containing ballots is empty", ErrorCode.FILE_NOT_FOUND);
			}

			for (File ballotDirectory : ballotFiles) {

				String ballotBoxesDirectoryPath = ballotDirectory.getPath() + File.separator + ConverterConstants.BALLOT_BOXES_DIRECTORY;

				searchInBallotBoxesDirectory(sivFileName, sivOutput, mapIdAlias, ballotBoxesDirectoryPath, csrPath, electionExportPath,
						electionEventId, ballotBoxFilename, electionInformationContentPath, abCaChainPath, verifySign);
			}
		} else {
			throw new DirectoryException("Ballots directory " + ballotsDirectory.getPath() + " not found", ErrorCode.FILE_NOT_FOUND);
		}
	}

	/**
	 * Method to read ballot boxes directory and build a SIV file
	 *
	 * @param sivFileName
	 * @param sivOutput
	 * @param mapIdAlias
	 * @param ballotBoxesDirectoryPath
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param ballotBoxFilename
	 * @param electionInformationContentPath
	 * @param abCaChainPath
	 * @param verifySign
	 * @throws BaseException
	 */
	private static void searchInBallotBoxesDirectory(String sivFileName, List<SIVOutputCSVRow> sivOutput, HashMap<String, String> mapIdAlias,
			String ballotBoxesDirectoryPath, final String csrPath, final String electionExportPath, final String electionEventId,
			final String ballotBoxFilename, final String electionInformationContentPath, final List<String> abCaChainPath, final boolean verifySign)
			throws BaseException {
		File ballotBoxesDirectory = new File(ballotBoxesDirectoryPath);
		if (ballotBoxesDirectory.exists()) {

			File[] ballotboxesFiles = ballotBoxesDirectory.listFiles();
			if (ballotboxesFiles == null) {
				throw new DirectoryException("Folder containig ballotboxes is empty", ErrorCode.FILE_NOT_FOUND);
			}

			for (File ballotBoxDirectory : ballotboxesFiles) {

				String filePath = ballotBoxDirectory.getPath() + File.separator + sivFileName;
				File sivFile = new File(filePath);

				if (sivFile.exists()) {
					// Copy the file to verify sign and delete the sign
					Path copyPath = Paths.get(ballotBoxDirectory.getPath() + File.separator + ConverterConstants.TEMPORARY_SIV);
					try {
						FileUtils.copyFile(sivFile, copyPath.toFile());
					} catch (IOException e) {
						throw new DirectoryException("Error copying file to verify sign", ErrorCode.GENERAL_ERROR);
					}

					// Verify siv file
					if (verifySign) {
						LogHelper.log(LogAction.APP, "Verify signature of files", LogSeverity.DEBUG);
						Map<String, String[]> certificateMap = BuildersUtils
								.getCertificateFromBallotBox(ballotBoxDirectory.getPath(), csrPath, electionExportPath, electionEventId,
										ballotBoxFilename, electionInformationContentPath, abCaChainPath);
						VerifierCsv verifier = new VerifierCsv();
						verifier.verifyCsvSign(certificateMap.get(ConverterConstants.SIGNER_CERTIFICATE)[0], copyPath,
								certificateMap.get(ConverterConstants.CHAIN_CERTIFICATES), sivFile.getAbsolutePath());
					}
					processSIVInputFile(sivOutput, mapIdAlias, copyPath.toString());
					copyPath.toFile().deleteOnExit();
				} else {
					LogHelper.log(LogAction.SIV, "Missing " + sivFileName + " in folder " + ballotBoxDirectory.getPath(), LogSeverity.WARNING);
				}
			}
		} else {
			throw new DirectoryException("BallotBoxes directory " + ballotBoxesDirectory.getPath() + " not found", ErrorCode.FILE_NOT_FOUND);
		}
	}

	/**
	 * Method to read a SIV from SDM and create a SIV file
	 *
	 * @param sivOutput
	 * @param mapIdAlias
	 * @param filePath
	 * @throws FileHandlingException
	 * @throws ValidationException
	 */
	private static void processSIVInputFile(List<SIVOutputCSVRow> sivOutput, HashMap<String, String> mapIdAlias, String filePath)
			throws FileHandlingException, ValidationException {
		List<String[]> sivRows = CsvFileUtils.readCsv(filePath, null, false);

		List<SIVCSVRow> siv = new ArrayList<>();
		for (String[] row : sivRows) {
			siv.add(new SIVCSVRow(row));
		}

		build(mapIdAlias, siv, sivOutput);
	}

	/**
	 * Method to build a SIV
	 *
	 * @param votingCardAliasToId map of voting card alias to id
	 * @param siv                 siv from SDM
	 * @param sivOutput           siv to generate
	 * @throws ValidationException
	 */
	private static void build(HashMap<String, String> votingCardAliasToId, List<SIVCSVRow> siv, List<SIVOutputCSVRow> sivOutput)
			throws ValidationException {
		SIVOutputCSVRow sivOutputCSVRow;
		for (SIVCSVRow row : siv) {
			sivOutputCSVRow = new SIVOutputCSVRow();
			sivOutputCSVRow.setVoterId(votingCardAliasToId.get(row.getVotingCredentialId()));
			if (sivOutputCSVRow.getVoterId() == null) {
				throw new ValidationException("Voter found in SIV input file but not in  voting card alias to id file", ErrorCode.CONTENT_NOT_VALID);
			}
			sivOutputCSVRow.setTimeStamp(row.getTimeStamp());
			sivOutputCSVRow.setErrorCode(row.getErrorCode());
			sivOutputCSVRow.setContent(row.getContent());

			sivOutput.add(sivOutputCSVRow);
		}
	}

	/**
	 * Method to generate the default headers of the file
	 *
	 * @return default header
	 */
	private static SIVOutputCSVRow generateHeaders() {
		LogHelper.log(LogAction.SIV, "Loading file headers", LogSeverity.DEBUG);
		SIVOutputCSVRow sivOutputCSVRow = new SIVOutputCSVRow();
		sivOutputCSVRow.setVoterId(CSVHeaders.SIV_VOTER_ID);
		sivOutputCSVRow.setTimeStamp(CSVHeaders.SIV_TIMESTAMP);
		sivOutputCSVRow.setErrorCode(CSVHeaders.SIV_REASON);
		sivOutputCSVRow.setContent(CSVHeaders.SIV_CONTENT);
		return sivOutputCSVRow;
	}

	/**
	 * Method to read the file votingCardAliasToIdPathand create a map of
	 * votingCards alias and id
	 *
	 * @param votingCardAliasToIdPath - file to read
	 * @return map of votingcards
	 * @throws FileHandlingException
	 */
	private static HashMap<String, String> getVotingCardMapIdToAlias(String votingCardAliasToIdPath) throws FileHandlingException {
		LogHelper.log(LogAction.SIV, "Loading voting card alias to id file", LogSeverity.DEBUG);
		HashMap<String, String> votingCardAliasToId = new HashMap<>();
		List<String[]> votingCardAliasToIdRows = CsvFileUtils.readCsv(votingCardAliasToIdPath, ",", true);

		VotingCardAliasToIdCSVRow votingCardAliasToIdRow;
		for (String[] row : votingCardAliasToIdRows) {
			votingCardAliasToIdRow = new VotingCardAliasToIdCSVRow(row);
			votingCardAliasToId.put(votingCardAliasToIdRow.getVotingCardId(), votingCardAliasToIdRow.getVotingCardAlias());
		}
		return votingCardAliasToId;
	}
}
