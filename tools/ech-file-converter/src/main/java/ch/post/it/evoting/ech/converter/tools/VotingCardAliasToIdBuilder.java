/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import ch.post.it.evoting.ech.converter.constants.CSVHeaders;
import ch.post.it.evoting.ech.converter.model.output.VotingCardsCSVRow;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.DirectoryException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.csv.PrintingDataCSVRow;
import ch.post.it.evoting.tools.commons.model.integration.csv.VotingCardAliasToIdCSVRow;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionExport;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.VotingCardSet;
import ch.post.it.evoting.tools.commons.utils.CsvFileUtils;

/**
 * The type Voting card alias to id builder.
 */
public class VotingCardAliasToIdBuilder {

	private static final String COMMA_DELIMITER = ",";

	private static final String CSV_SUFFIX = ".csv";

	private static Set<String> mapVotingCardAliasTaken;

	/**
	 * constructor
	 */
	private VotingCardAliasToIdBuilder() {

	}

	/**
	 * Build voting card alias to id list.
	 *
	 * @param votingCardAliasPath       the voting card alias path
	 * @param electionExport            the election export
	 * @param printingDataDirectoryPath the printing data directory path
	 * @param printingDataPattern       the printing data pattern
	 * @return the list
	 * @throws BaseException the base exception
	 */
	public static List<VotingCardAliasToIdCSVRow> buildVotingCardAliasToId(final String votingCardAliasPath, final ElectionExport electionExport,
			final String printingDataDirectoryPath, final String printingDataPattern) throws BaseException {

		final List<VotingCardAliasToIdCSVRow> vcaToIdRows = new ArrayList<>();
		LogHelper.log(LogAction.VOTING_CARD_ALIAS_TO_ID, "Starting creation of voting card alias to id file", LogSeverity.DEBUG);
		vcaToIdRows.add(createHeaders());

		final File printingDataDirectory = new File(printingDataDirectoryPath);
		// validate printing folder exists
		Validator.validateDirectory(printingDataDirectory);

		try {
			final List<Path> vcsFolders = Files.list(Paths.get(printingDataDirectory.toString())).filter(Files::isDirectory).collect(Collectors.toList());

			mapVotingCardAliasTaken = new HashSet<>();

			if (vcsFolders == null) {
				throw new DirectoryException("Folder containing the printing data is empty", ErrorCode.FILE_NOT_FOUND);
			}

			// For each votingCardSet folder
			for (final Path vcs : vcsFolders) {

				// Path where to find the printing data files
				LogHelper.log(LogAction.VOTING_CARD_ALIAS_TO_ID, "Searching in folder " + vcs.toString(), LogSeverity.DEBUG);

				final File filesDirectory = vcs.toFile();

				// Get all files that match the given pattern
				final File[] printingDataFiles = filesDirectory.listFiles(new FilenameFilter() {
					@Override
					public boolean accept(final File dir, final String name) {
						return name.startsWith(printingDataPattern) && name.endsWith(CSV_SUFFIX);
					}
				});

				if (printingDataFiles == null) {
					throw new DirectoryException("Folder containing ballot boxes is empty", ErrorCode.FILE_NOT_FOUND);
				}

				// Find votingCardSet alias from votingCardSetId in election_export
				final String votingCardSetAlias = getVotingCardSetAlias(vcs.getFileName().toString(), electionExport.getVotingCardSets());

				// For each file we find, we will get voter card id (first column) and voter card alias if exists (9th column)
				// if printing file does not have 9 columns, then we will do the mapping with the voting_card_alias.cvs and election_export.json
				for (final File printingDataFile : printingDataFiles) {

					// We read the printing data CSV file found
					final List<String[]> printingDataRows = CsvFileUtils.readCsv(printingDataFile.getPath(), null, false);

					// For each row of the file we create a row in the voting card alias to id
					for (final String[] row : printingDataRows) {

						final PrintingDataCSVRow printingDataCSVRow = new PrintingDataCSVRow(row);

						final VotingCardAliasToIdCSVRow vcaToId = new VotingCardAliasToIdCSVRow();
						vcaToId.setElectionEventId(printingDataCSVRow.getElectionEventId());
						vcaToId.setVerificationCardId(printingDataCSVRow.getVerificationCardId());
						vcaToId.setVotingCardId(printingDataCSVRow.getVotingCardId());
						vcaToId.setVotingCardSetAlias(votingCardSetAlias);

						if (printingDataCSVRow.getVotingCardAlias() != null) {
							// Printing data file has voting card alias info
							vcaToId.setVotingCardAlias(printingDataCSVRow.getVotingCardAlias());

						} else {

							// voting card alias info is in voting_card_alias file

							// Read the voting_card_alias file
							final List<VotingCardsCSVRow> votingCardsCSVRowList = new ArrayList<>();
							for (final String[] vcaRow : CsvFileUtils.readCsv(votingCardAliasPath, COMMA_DELIMITER, true)) {
								votingCardsCSVRowList.add(new VotingCardsCSVRow(vcaRow));
							}

							// Get voting card alias from votingCardsCSVRowList
							vcaToId.setVotingCardAlias(getVotingCardAliasInfo(votingCardSetAlias, votingCardsCSVRowList));
						}

						vcaToIdRows.add(vcaToId);
					}
				}
			}
		} catch (final IOException e) {
			throw new DirectoryException("Directory " + printingDataDirectory.toString() + " not found", ErrorCode.FILE_NOT_FOUND, e);
		}
		return vcaToIdRows;
	}

	/**
	 * Method to create the default headers
	 *
	 * @return the voting card alias
	 */
	private static VotingCardAliasToIdCSVRow createHeaders() {
		final VotingCardAliasToIdCSVRow headers = new VotingCardAliasToIdCSVRow();

		headers.setElectionEventId(CSVHeaders.VCA2ID_ELECTION_EVENT_ID);
		headers.setVotingCardSetAlias(CSVHeaders.VCA2ID_VOTING_CARD_SET_ALIAS);
		headers.setVotingCardAlias(CSVHeaders.VCA2ID_VOTING_CARD_ALIAS);
		headers.setVotingCardId(CSVHeaders.VCA2ID_VOTING_CARD_ID);
		headers.setVerificationCardId(CSVHeaders.VCA2ID_VERIFICATION_CARD_ID);

		return headers;
	}

	/**
	 * Method to get the voting card set alias from a list given an id
	 *
	 * @param votingCardSetId
	 * @param votingCardSetList
	 * @return the string
	 * @throws ValidationException
	 */
	private static String getVotingCardSetAlias(final String votingCardSetId, final List<VotingCardSet> votingCardSetList)
			throws ValidationException {
		for (final VotingCardSet votingCardSet : votingCardSetList) {
			if (votingCardSet.getId().equals(votingCardSetId)) {
				return votingCardSet.getAlias();
			}
		}

		throw new ValidationException("Unable to find alias for voting card set id " + votingCardSetId, ErrorCode.CONTENT_NOT_VALID);
	}

	/**
	 * Method to get the voting card alias info from a list given the voting card set alias
	 *
	 * @param votingCardSetAlias
	 * @param votingCardAliasRows
	 * @return the string
	 * @throws ValidationException
	 */
	private static String getVotingCardAliasInfo(final String votingCardSetAlias, final List<VotingCardsCSVRow> votingCardAliasRows) throws ValidationException {

		final String votingCardAlias;

		for (final VotingCardsCSVRow vcaRow : votingCardAliasRows) {

			// If voting card set alias matches and voting card alias is not already taken, then assign
			if (vcaRow.getVotingCardSetAlias().equals(votingCardSetAlias) && !mapVotingCardAliasTaken.contains(vcaRow.getVotingCardAlias())) {

				LogHelper.log(LogAction.VOTING_CARD_ALIAS_TO_ID, "Processing voting card set alias " + votingCardSetAlias, LogSeverity.DEBUG);
				votingCardAlias = vcaRow.getVotingCardAlias();
				mapVotingCardAliasTaken.add(votingCardAlias);
				return votingCardAlias;
			}
		}

		throw new ValidationException("Cannot find a voting card alias for voting card set " + votingCardSetAlias, ErrorCode.CONTENT_NOT_VALID);
	}
}
