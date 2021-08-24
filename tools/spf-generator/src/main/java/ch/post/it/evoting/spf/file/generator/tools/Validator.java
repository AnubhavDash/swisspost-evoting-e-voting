/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.spf.file.generator.tools;

import java.io.File;

import ch.post.it.evoting.tools.commons.exception.DirectoryException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;

/**
 * The type Validator.
 */
public class Validator {

	/**
	 * Constructor
	 */
	private Validator() {

	}

	/**
	 * Method to validate if a directory exists
	 *
	 * @param directory the directory
	 * @throws DirectoryException the directory exception
	 */
	public static void validateDirectory(File directory) throws DirectoryException {
		if (!directory.exists()) {
			throw new DirectoryException("Directory " + directory.getPath() + " not found", ErrorCode.FILE_NOT_FOUND);
		}
	}
}
