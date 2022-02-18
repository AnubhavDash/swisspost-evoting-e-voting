/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.DirectoryException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.FileHandlingException;

/**
 * The type Csv file utils.
 */
public class CsvFileUtils {

	private static final String DELIMITER = ";";

	private static final String NEW_LINE_SEPARATOR = "\n";

	/**
	 * constructor
	 */
	private CsvFileUtils() {

	}

	/**
	 * Write csv.
	 *
	 * @param <T>             the type parameter
	 * @param rows            the rows
	 * @param customDelimiter the custom delimiter
	 * @throws BaseException the base exception
	 */
	public static <T extends CSVRow> void writeCsvFile(final List<T> rows, final String csvPath, final String customDelimiter) throws BaseException {

		try (final OutputStreamWriter fileOutput = new OutputStreamWriter(new FileOutputStream(csvPath), StandardCharsets.UTF_8)) {
			StringBuilder textualRow;
			final String delimiter = (customDelimiter == null || customDelimiter.isEmpty()) ? DELIMITER : customDelimiter;

			for (final T row : rows) {
				textualRow = new StringBuilder();
				textualRow.append(StringUtils.join(row.getAttributesToBeWritten(), delimiter));
				textualRow.append(NEW_LINE_SEPARATOR);
				fileOutput.append(textualRow.toString());
			}

		} catch (final IOException e) {
			throw new DirectoryException("Unable to create CSV Stream. Cause: " + e.getLocalizedMessage(), ErrorCode.CONTENT_NOT_VALID, e);
		}
	}

	/**
	 * Read csv list.
	 *
	 * @param csvPath         the csv path
	 * @param customDelimiter the custom delimiter
	 * @param hasHeaders      the has headers
	 * @return the list
	 * @throws FileHandlingException the file handling exception
	 */
	public static List<String[]> readCsv(final String csvPath, final String customDelimiter, final boolean hasHeaders) throws FileHandlingException {
		final List<String[]> csvRows = new ArrayList<>();

		try (final BufferedReader fileReader = new BufferedReader(new InputStreamReader(new FileInputStream(csvPath), StandardCharsets.UTF_8))) {

			String line;
			if (hasHeaders) {
				line = fileReader.readLine();
			}

			final String delimiter;
			if (customDelimiter == null || customDelimiter.isEmpty()) {
				delimiter = DELIMITER;
			} else {
				delimiter = customDelimiter;
			}

			while ((line = fileReader.readLine()) != null) {
				if (!line.trim().isEmpty()) {
					csvRows.add(line.split(delimiter));
				}
			}

			return csvRows;

		} catch (final FileNotFoundException e) {
			throw new FileHandlingException("CSV file " + csvPath + " does not exist", ErrorCode.FILE_NOT_FOUND, e);
		} catch (final IOException e) {
			throw new FileHandlingException("Unable to read CSV file " + csvPath, ErrorCode.ERROR_PARSING_FILE, e);
		}
	}

	/**
	 * Read a csv using inputStream.
	 *
	 * @param csvPath
	 * @param customDelimiter
	 * @return
	 * @throws FileHandlingException
	 */
	public static List<String[]> readCsvInputStream(final String csvPath, String customDelimiter) throws FileHandlingException {

		final List<String[]> csvData = new ArrayList<>();
		final BufferedReader stream;

		try {
			final FileInputStream fis = new FileInputStream(csvPath);
			final InputStreamReader isr = new InputStreamReader(fis);
			stream = new BufferedReader(isr);
			String line;

			if (customDelimiter == null || customDelimiter.isEmpty()) {
				customDelimiter = DELIMITER;
			}
			while ((line = stream.readLine()) != null)
				csvData.add(line.split(customDelimiter));

			if (stream != null) {
				stream.close();
			}
		} catch (final FileNotFoundException e) {
			throw new FileHandlingException("File " + csvPath + " not found", ErrorCode.ERROR_PARSING_FILE, e);
		} catch (final IOException ioe) {
			throw new FileHandlingException("Unable to read CSV file " + csvPath, ErrorCode.ERROR_PARSING_FILE, ioe);
		}
		return csvData;
	}
}
