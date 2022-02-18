/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.ech.converter.constants.CSVHeaders;
import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.ech.converter.model.output.SIVDecryptionCSVRow;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.DirectoryException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.utils.CsvFileUtils;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierMetadata;

/**
 * The type Siv from decryption builder.
 */
public class SIVFromDecryptionBuilder {

	/**
	 * constructor
	 */
	private SIVFromDecryptionBuilder() {

	}

	/**
	 * Build siv decryption csv rows list.
	 *
	 * @param ballotSourcePath
	 * @param decryptionFileNamePrefix
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param abCaChainPath
	 * @param verifySign
	 * @return
	 * @throws BaseException
	 */
	public static List<SIVDecryptionCSVRow> buildSIVDecryptionCsvRows(final String ballotSourcePath, final String decryptionFileNamePrefix,
			final String csrPath, final String electionExportPath, final String electionEventId, final List<String> abCaChainPath,
			final Boolean verifySign) throws BaseException {
		final List<SIVDecryptionCSVRow> sivDecryptionCSVRowList = new ArrayList<>();
		LogHelper.log(LogAction.SIV_FROM_DECRYPTION, "Starting creation of SIV from decryption file", LogSeverity.DEBUG);
		sivDecryptionCSVRowList.add(createHeaders());

		final File ballotsDirectory = new File(ballotSourcePath);

		if (!ballotsDirectory.exists()) {
			throw new DirectoryException("Folder containing ballots does not exist", ErrorCode.FILE_NOT_FOUND);
		}

		final File[] ballotFiles = ballotsDirectory.listFiles();

		if (ballotFiles == null) {
			throw new DirectoryException("Folder containing ballots is empty", ErrorCode.FILE_NOT_FOUND);
		}

		for (final File ballotDirectory : ballotFiles) {

			LogHelper.log(LogAction.SIV_FROM_DECRYPTION, "Searching in folder " + ballotDirectory.getAbsolutePath(), LogSeverity.DEBUG);
			final String ballotBoxesDirectoryPath = ballotDirectory.getPath() + File.separator + ConverterConstants.BALLOT_BOXES_DIRECTORY;

			final File ballotBoxesDirectory = new File(ballotBoxesDirectoryPath);

			if (!ballotBoxesDirectory.exists()) {
				throw new DirectoryException("There is not a folder called ballotBoxes in " + ballotDirectory.getName() + " folder",
						ErrorCode.FILE_NOT_FOUND);
			}

			final File[] ballotboxesFiles = ballotBoxesDirectory.listFiles();

			if (ballotboxesFiles == null) {
				throw new DirectoryException("Folder containing ballotboxes is empty", ErrorCode.FILE_NOT_FOUND);
			}

			for (final File ballotBoxDirectory : ballotboxesFiles) {

				LogHelper.log(LogAction.SIV_FROM_DECRYPTION,
						"Searching for file pattern " + decryptionFileNamePrefix + " in folder " + ballotBoxDirectory.getAbsolutePath(),
						LogSeverity.DEBUG);
				final File[] ballotBoxFiles = ballotBoxDirectory.listFiles(new FilenameFilter() {
					@Override
					public boolean accept(final File dir, final String name) {
						return name.startsWith(decryptionFileNamePrefix) && name.endsWith(".csv");
					}
				});

				if (ballotBoxFiles == null) {
					throw new DirectoryException("Folder containing ballotboxes is empty", ErrorCode.FILE_NOT_FOUND);
				}

				for (final File ballotBoxFile : ballotBoxFiles) {
					if (verifySign) {
						LogHelper.log(LogAction.APP, "Verify signature of files", LogSeverity.DEBUG);
						final VerifierMetadata verifier = new VerifierMetadata();
						verifier.verifySignatureOfFiles(electionExportPath, csrPath, electionEventId, abCaChainPath, ballotBoxFile.getAbsolutePath());
					}

					final List<String[]> rows = CsvFileUtils.readCsv(ballotBoxFile.getPath(), null, false);

					for (final String[] row : rows) {
						sivDecryptionCSVRowList.add(new SIVDecryptionCSVRow(row));
					}
				}
			}
		}

		return sivDecryptionCSVRowList;

	}

	/**
	 * Create default headers
	 *
	 * @return SIVDecryptionCSVRow
	 */
	private static SIVDecryptionCSVRow createHeaders() {
		return new SIVDecryptionCSVRow(CSVHeaders.SIVD_TIMESTAMP, CSVHeaders.SIVD_REASON, CSVHeaders.SIVD_CONTENT, CSVHeaders.SIVD_FACTORS);
	}

}
