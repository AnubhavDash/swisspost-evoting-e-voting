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
import ch.post.it.evoting.ech.converter.model.output.SVVOutputCSVRow;
import ch.post.it.evoting.ech.converter.utils.BuildersUtils;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.DirectoryException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.FileHandlingException;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.csv.SVVCSVRow;
import ch.post.it.evoting.tools.commons.model.integration.csv.VotingCardAliasToIdCSVRow;
import ch.post.it.evoting.tools.commons.utils.CsvFileUtils;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierCsv;

/**
 * The type Svv builder.
 */
public class SVVBuilder {

	private SVVBuilder() {

	}

	/**
	 * Build svv output csv rows list.
	 *
	 * @param votingCardAliasToIdPath
	 * @param ballotsSourcePath
	 * @param svvFileName
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param ballotBoxFilename
	 * @param electionInformationContentPath
	 * @param abCaChainPath
	 * @param verifySign
	 * @return
	 * @throws BaseException
	 */
	public static List<SVVOutputCSVRow> buildSVVOutputCSVRows(String votingCardAliasToIdPath, String ballotsSourcePath, String svvFileName,
			final String csrPath, final String electionExportPath, final String electionEventId, final String ballotBoxFilename,
			final String electionInformationContentPath, final List<String> abCaChainPath, final boolean verifySign) throws BaseException {
		LogHelper.log(LogAction.SVV, "Starting creation SVV file", LogSeverity.DEBUG);
		List<SVVOutputCSVRow> svvOutputCSVRows = new ArrayList<>();
		svvOutputCSVRows.add(generateHeaders());
		HashMap<String, String> idToAlias = getVotingCardMapIdToAlias(votingCardAliasToIdPath);

		LogHelper.log(LogAction.SVV, "Searching for SVV files in directory " + ballotsSourcePath, LogSeverity.DEBUG);
		searchInBallotsDirectory(ballotsSourcePath, svvFileName, svvOutputCSVRows, idToAlias, csrPath, electionExportPath, electionEventId,
				ballotBoxFilename, electionInformationContentPath, abCaChainPath, verifySign);

		return svvOutputCSVRows;
	}

	/**
	 * @param ballotsSourcePath
	 * @param svvFileName
	 * @param svvOutputCSVRows
	 * @param idToAlias
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param ballotBoxFilename
	 * @param electionInformationContentPath
	 * @param abCaChainPath
	 * @param verifySign
	 * @throws BaseException
	 */
	private static void searchInBallotsDirectory(String ballotsSourcePath, String svvFileName, List<SVVOutputCSVRow> svvOutputCSVRows,
			HashMap<String, String> idToAlias, final String csrPath, final String electionExportPath, final String electionEventId,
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

				searchInBallotBoxesDirectory(svvFileName, svvOutputCSVRows, idToAlias, ballotBoxesDirectoryPath, csrPath, electionExportPath,
						electionEventId, ballotBoxFilename, electionInformationContentPath, abCaChainPath, verifySign);
			}
		} else {
			throw new DirectoryException("Ballots directory " + ballotsDirectory.getPath() + " not found", ErrorCode.FILE_NOT_FOUND);
		}
	}

	/**
	 * Method to search ballot boxes in a directory path
	 *
	 * @param svvFileName
	 * @param svvOutputCSVRows
	 * @param idToAlias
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
	private static void searchInBallotBoxesDirectory(String svvFileName, List<SVVOutputCSVRow> svvOutputCSVRows, HashMap<String, String> idToAlias,
			String ballotBoxesDirectoryPath, final String csrPath, final String electionExportPath, final String electionEventId,
			final String ballotBoxFilename, final String electionInformationContentPath, final List<String> abCaChainPath, final boolean verifySign)
			throws BaseException {
		File ballotBoxesDirectory = new File(ballotBoxesDirectoryPath);
		if (ballotBoxesDirectory.exists()) {
			File[] ballotboxes = ballotBoxesDirectory.listFiles();
			if (ballotboxes == null) {
				throw new DirectoryException("Folder containing ballot boxes is empty", ErrorCode.FILE_NOT_FOUND);
			}

			for (File ballotBoxDirectory : ballotboxes) {

				String filePath = ballotBoxDirectory.getPath() + File.separator + svvFileName;
				File svvFile = new File(filePath);

				if (svvFile.exists()) {
					// Copy the file to verify sign and delete the sign
					Path copyPath = Paths.get(ballotBoxDirectory.getPath() + File.separator + ConverterConstants.TEMPORARY_SVV);
					try {
						FileUtils.copyFile(svvFile, copyPath.toFile());
					} catch (IOException e) {
						throw new DirectoryException("Error copying file to verify sign", ErrorCode.GENERAL_ERROR);
					}

					// Verify svv file
					if (verifySign) {
						LogHelper.log(LogAction.APP, "Verify signature of files", LogSeverity.DEBUG);
						Map<String, String[]> certificateMap = BuildersUtils
								.getCertificateFromBallotBox(ballotBoxDirectory.getPath(), csrPath, electionExportPath, electionEventId,
										ballotBoxFilename, electionInformationContentPath, abCaChainPath);
						VerifierCsv verifier = new VerifierCsv();
						verifier.verifyCsvSign(certificateMap.get(ConverterConstants.SIGNER_CERTIFICATE)[0], copyPath,
								certificateMap.get(ConverterConstants.CHAIN_CERTIFICATES), svvFile.getAbsolutePath());
					}

					processSVVInputFile(svvOutputCSVRows, idToAlias, copyPath.toString());
					copyPath.toFile().deleteOnExit();
				} else {
					LogHelper.log(LogAction.SVV, "Missing " + svvFileName + " in folder " + ballotBoxDirectory.getPath(), LogSeverity.WARNING);
				}
			}
		} else {
			throw new DirectoryException("BallotBoxes directory " + ballotBoxesDirectory.getPath() + " not found", ErrorCode.FILE_NOT_FOUND);
		}
	}

	/**
	 * Method to process the values for a svv
	 *
	 * @param svvOutputCSVRows
	 * @param idToAlias
	 * @param filePath
	 * @throws FileHandlingException
	 * @throws ValidationException
	 */
	private static void processSVVInputFile(List<SVVOutputCSVRow> svvOutputCSVRows, HashMap<String, String> idToAlias, String filePath)
			throws FileHandlingException, ValidationException {
		List<String[]> svvRows = CsvFileUtils.readCsv(filePath, null, false);

		List<SVVCSVRow> svv = new ArrayList<>();
		for (String[] row : svvRows) {
			if (ConverterConstants.NUM_FIELDS_PER_SUCCESSFUL_VOTE_ROW == row.length) {
				svv.add(new SVVCSVRow(row));
			}
		}
		build(idToAlias, svv, svvOutputCSVRows);
	}

	/**
	 * Method to build a svv
	 *
	 * @param votingCardMapIdToAlias
	 * @param svv
	 * @param svvOutputCSVRows
	 * @throws ValidationException
	 */
	private static void build(HashMap<String, String> votingCardMapIdToAlias, List<SVVCSVRow> svv, List<SVVOutputCSVRow> svvOutputCSVRows)
			throws ValidationException {
		for (SVVCSVRow row : svv) {
			SVVOutputCSVRow svvOutputRow = new SVVOutputCSVRow();
			svvOutputRow.setVoterId(votingCardMapIdToAlias.get(row.getVotingCredentialID()));
			if (svvOutputRow.getVoterId() == null) {
				throw new ValidationException("Voter found in SVV input file but not in voting card alias to id file", ErrorCode.CONTENT_NOT_VALID);
			}
			svvOutputCSVRows.add(svvOutputRow);
		}
	}

	/**
	 * Method to generate default headers
	 *
	 * @return
	 */
	private static SVVOutputCSVRow generateHeaders() {
		LogHelper.log(LogAction.SVV, "Loading file headers", LogSeverity.DEBUG);
		SVVOutputCSVRow headerRow = new SVVOutputCSVRow();
		headerRow.setVoterId(CSVHeaders.SVV_VOTER_ID);
		return headerRow;
	}

	/**
	 * Method to get the voting card alias to id map
	 *
	 * @param votingCardAliasToIdPath
	 * @return
	 * @throws FileHandlingException
	 */
	private static HashMap<String, String> getVotingCardMapIdToAlias(String votingCardAliasToIdPath) throws FileHandlingException {
		LogHelper.log(LogAction.SVV, "Loading voting card alias to id file", LogSeverity.DEBUG);

		HashMap<String, String> votingCardAliasToId = new HashMap<>();
		List<String[]> votingCardAliasToIdRows = CsvFileUtils.readCsv(votingCardAliasToIdPath, ",", true);

		VotingCardAliasToIdCSVRow votingCardAliasToIdRow;
		for (String[] row : votingCardAliasToIdRows) {
			votingCardAliasToIdRow = new VotingCardAliasToIdCSVRow(row);
			votingCardAliasToId.put(votingCardAliasToIdRow.getVotingCardId(), votingCardAliasToIdRow.getVotingCardAlias());
		}
		LogHelper.log(LogAction.SVV, "voting card alias to id loaded", LogSeverity.DEBUG);
		return votingCardAliasToId;

	}
}
