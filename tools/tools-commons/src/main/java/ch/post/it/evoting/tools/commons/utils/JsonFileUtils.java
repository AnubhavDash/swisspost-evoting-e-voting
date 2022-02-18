/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.fasterxml.jackson.core.JsonGenerationException;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.DirectoryException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.FileHandlingException;

/**
 * The type Json file utils.
 */
public class JsonFileUtils {

	/**
	 * Read from file t.
	 *
	 * @param <T>         the type parameter
	 * @param path        the path
	 * @param objectClass the object class
	 * @return the t
	 * @throws FileHandlingException the file handling exception
	 */
	public <T> T readFromFile(final Path path, final Class<T> objectClass) throws FileHandlingException {

		final T result;

		try (final InputStream is = Files.newInputStream(path)) {

			final ObjectMapper mapper = new ObjectMapper();
			result = mapper.readValue(is, objectClass);

		} catch (final IOException e) {
			throw new FileHandlingException(String.format("standard file %s is a not a valid json: %s", path.toString(), e.getMessage()),
					ErrorCode.ERROR_PARSING_FILE, e);
		}

		return result;
	}

	/**
	 * Write to file.
	 *
	 * @param jsonObject the json object
	 * @throws FileHandlingException the file handling exception
	 * @throws DirectoryException    the directory exception
	 */
	public ByteArrayOutputStream writeToOutputStream(final Object jsonObject) throws BaseException {
		ByteArrayOutputStream jsonOs = null;

		try {
			jsonOs = new ByteArrayOutputStream();

			final ObjectMapper mapper = new ObjectMapper();
			final ObjectWriter writer = mapper.writer(new DefaultPrettyPrinter());
			// jsonFile.getParentFile().mkdirs();
			writer.writeValue(jsonOs, jsonObject);
		} catch (final JsonGenerationException | JsonMappingException e) {
			throw new FileHandlingException("Unable to generate json file. Problem mapping json structure" + e.getMessage(),
					ErrorCode.ERROR_PARSING_FILE, e);
		} catch (final IOException e) {
			throw new DirectoryException("Unable to write json. Cause: " + e.getLocalizedMessage(), ErrorCode.FILE_NOT_FOUND, e);
		}

		return jsonOs;
	}

	/**
	 * Write to file.
	 *
	 * @param jsonObject the json object
	 * @param filePath   the destination file path
	 * @throws FileHandlingException the file handling exception
	 * @throws DirectoryException    the directory exception
	 */
	public void writeToFile(final Object jsonObject, final String filePath) throws BaseException {

		try (final OutputStreamWriter fileWriter = new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8)) {
			final ObjectMapper mapper = new ObjectMapper();
			final ObjectWriter writer = mapper.writer(new DefaultPrettyPrinter());
			writer.writeValue(fileWriter, jsonObject);
		} catch (final JsonGenerationException | JsonMappingException e) {
			throw new FileHandlingException("Unable to generate json file. Problem mapping json structure" + e.getMessage(),
					ErrorCode.ERROR_PARSING_FILE, e);
		} catch (final IOException e) {
			throw new DirectoryException("Unable to write json. Cause: " + e.getLocalizedMessage(), ErrorCode.FILE_NOT_FOUND, e);
		}
	}

	/**
	 * Validate file boolean.
	 *
	 * @param path the path
	 * @return the boolean
	 */
	public boolean validateFile(final String path) {
		final File file = new File(path);
		return file.exists();
	}
}
