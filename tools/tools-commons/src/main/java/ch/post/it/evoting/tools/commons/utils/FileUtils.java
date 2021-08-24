/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import java.nio.file.Paths;

import ch.post.it.evoting.tools.commons.exception.BaseRuntimeException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;

/**
 * The type File utils.
 */
public class FileUtils {

	/**
	 * Constructor
	 */
	private FileUtils() {
	}

	/**
	 * Validate paths boolean.
	 *
	 * @param pathToValidate Path to validate
	 * @return True ok||False nok
	 */
	public static Boolean validatePaths(String pathToValidate) {
		Boolean out = true;
		File file = new File(pathToValidate);
		try {
			if (!file.canRead()) {
				throw new FileNotFoundException();
			}
			return out;
		} catch (FileNotFoundException e) {
			LogHelper.log(LogAction.APP, e.getMessage(), ErrorCode.UNEXPECTED_ERROR, LogSeverity.ERROR);
			throw new BaseRuntimeException("Invalid path:  " + pathToValidate, ErrorCode.GENERAL_ERROR, e);
		}
	}

	/**
	 * @param file File to load
	 * @return inputStream with given file
	 * @throws FileNotFoundException
	 */

	public static InputStream loadFile(String file) throws FileNotFoundException {
		Path pathSourceFilePath = Paths.get(file);
		File sourcePath = pathSourceFilePath.toFile();
		return new FileInputStream(sourcePath);
	}

	/**
	 * This method write the received stream in a file.
	 *
	 * @param bos
	 * @param path
	 * @throws ValidationException
	 */
	public static void writeFile(final ByteArrayOutputStream bos, final String path) throws ValidationException {

		if (bos == null) {
			throw new ValidationException("Stream to write the file is empty", ErrorCode.CONTENT_NOT_VALID);
		}

		if (path == null || path.isEmpty()) {
			throw new ValidationException("Path of file to write it is empty", ErrorCode.CONTENT_NOT_VALID);
		}

		try (OutputStream outputStream = new FileOutputStream(path)) {
			bos.writeTo(outputStream);
		} catch (IOException e) {
			throw new ValidationException("Error writing file. Cause: " + e.getLocalizedMessage(), ErrorCode.GENERAL_ERROR);
		}
	}
}
