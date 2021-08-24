/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import ch.post.it.evoting.ech.converter.model.output.VotingCardsAliasEaCodeCSVRow;
import ch.post.it.evoting.ech.converter.model.output.VotingCardsCSVRow;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.FileHandlingException;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionEvent;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionExport;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.VotingCardSet;
import ch.post.it.evoting.tools.commons.utils.CsvFileUtils;
import ch.post.it.evoting.tools.commons.utils.signature.SignerMetadata;

/**
 * The type Voting card alias ea code builder.
 */
public class VotingCardAliasEACodeBuilder {

	private static final String DELIMITER = ";";

	private static final String COMMA_DELIMITER = ",";

	private static final String CSV_SUFFIX = ".csv";

	private static final String EA_FILENAME = "aliases";

	/**
	 * constructor
	 */
	private VotingCardAliasEACodeBuilder() {

	}

	/**
	 * Build voting card alias ea code
	 *
	 * @param printingDataDirectory
	 * @param votingCardAliasPath
	 * @param electionExport
	 * @param privateKey
	 * @param sign
	 * @throws BaseException
	 */
	public static void buildVotingCardAliasEaCode(final File printingDataDirectory, final String votingCardAliasPath,
			final ElectionExport electionExport, final String privateKey, final boolean sign) throws BaseException {

		LogHelper.log(LogAction.VOTING_CARD_ALIAS_EA_CODE, "Starting creation voting_card_alias_ea_code files", LogSeverity.DEBUG);
		HashMap<String, List<VotingCardsAliasEaCodeCSVRow>> mapVcsExtendedAuth = new HashMap<>();
		String eeAlias = getVotingCardAliasCSV(votingCardAliasPath, mapVcsExtendedAuth);
		String eeId = getElectionEventId(electionExport, eeAlias);

		// validate printing folder exists, if not, create
		if (!printingDataDirectory.exists()) {
			try {
				// Check if parent directory (sdm/<eeid>/ONLINE) exists
				if (!printingDataDirectory.getParentFile().exists()) {
					printingDataDirectory.getParentFile().mkdir();
				}
				if (!printingDataDirectory.mkdir()) {
					LogHelper.log(LogAction.VOTING_CARD_ALIAS_EA_CODE, "Printing data folder already exists " + printingDataDirectory,
							LogSeverity.DEBUG);
				}
			} catch (SecurityException e) {
				throw new BaseException("Unable to create directory " + printingDataDirectory, ErrorCode.UNEXPECTED_ERROR, e);
			}
		}

		// Get just vcs for the actual election
		List<VotingCardSet> vcs = electionExport.getVotingCardSets(eeId);

		// For each votingCardSet
		for (VotingCardSet votingCardSet : vcs) {

			// We create a directory
			String newFolderPath = printingDataDirectory.getPath() + File.separator + votingCardSet.getId();
			try {
				File newFolder = new File(newFolderPath);
				if (!newFolder.mkdir()) {
					LogHelper.log(LogAction.VOTING_CARD_ALIAS_EA_CODE, "Voting card set directory already exists " + newFolder.getPath(),
							LogSeverity.DEBUG);
				}

			} catch (SecurityException e) {
				throw new BaseException("Unable to create directory " + newFolderPath, ErrorCode.UNEXPECTED_ERROR, e);
			}
			LogHelper.log(LogAction.VOTING_CARD_ALIAS_EA_CODE, "Creating folder for voting card set" + votingCardSet.getId(), LogSeverity.DEBUG);

			// Get all voting cards
			List<VotingCardsAliasEaCodeCSVRow> vcaEAList = mapVcsExtendedAuth.get(votingCardSet.getAlias());

			if (vcaEAList == null) {
				throw new ValidationException(
						String.format("Extended Authentication Mapping not found for" + " voting card set alias %s, with voting card set id %s",
								votingCardSet.getAlias(), votingCardSet.getId()), ErrorCode.CONTENT_NOT_VALID);
			}

			// Create the file
			String vcaEaCodePath = newFolderPath + File.separator + EA_FILENAME + CSV_SUFFIX;
			CsvFileUtils.writeCsvFile(vcaEAList, vcaEaCodePath, DELIMITER);
			if (sign) {
				SignerMetadata signer = new SignerMetadata();
				signer.signFile(privateKey, vcaEaCodePath);
			}

			LogHelper.log(LogAction.VOTING_CARD_ALIAS_EA_CODE, "File " + vcaEaCodePath + " generated ", LogSeverity.DEBUG);
		}
	}

	/**
	 * Method to get the voting card alias given the voting card alias file path
	 * and the extended auth map
	 *
	 * @param votingCardAliasPath
	 * @param mapVcsExtendedAuth
	 * @return
	 * @throws FileHandlingException
	 */
	private static String getVotingCardAliasCSV(String votingCardAliasPath, HashMap<String, List<VotingCardsAliasEaCodeCSVRow>> mapVcsExtendedAuth)
			throws FileHandlingException {

		String eeAlias = null;
		List<String[]> votingCardAliasRows;
		List<VotingCardsAliasEaCodeCSVRow> vcaEaList;

		try {
			// Read all rows for the votingCardAlias
			votingCardAliasRows = CsvFileUtils.readCsv(votingCardAliasPath, COMMA_DELIMITER, true);
		} catch (FileHandlingException e) {
			throw new FileHandlingException(e.getMessage() + " for " + votingCardAliasPath, e.getErrorCode(), e);
		}

		VotingCardsCSVRow votingCardAliasRow;
		// We keep a map with votingCardSetAlias / list of extendedAuth
		for (String[] row : votingCardAliasRows) {

			votingCardAliasRow = new VotingCardsCSVRow(row);
			if (eeAlias == null) {
				eeAlias = votingCardAliasRow.getElectionEventAlias();
			}

			VotingCardsAliasEaCodeCSVRow extendedAuth = new VotingCardsAliasEaCodeCSVRow(votingCardAliasRow.getVotingCardAlias(),
					votingCardAliasRow.getExtendedAuthenticationCode());

			if (mapVcsExtendedAuth.containsKey(votingCardAliasRow.getVotingCardSetAlias())) {
				vcaEaList = mapVcsExtendedAuth.get(votingCardAliasRow.getVotingCardSetAlias());

			} else {
				vcaEaList = new ArrayList<>();
			}

			vcaEaList.add(extendedAuth);
			mapVcsExtendedAuth.put(votingCardAliasRow.getVotingCardSetAlias(), vcaEaList);
		}

		return eeAlias;
	}

	/**
	 * Method to get the election event id given the alias
	 *
	 * @param electionExport
	 * @param alias
	 * @return
	 */
	private static String getElectionEventId(ElectionExport electionExport, String alias) {
		for (ElectionEvent ee : electionExport.getElectionEvents()) {
			if (ee.getAlias().equals(alias)) {
				return ee.getId();
			}
		}

		return null;
	}
}
