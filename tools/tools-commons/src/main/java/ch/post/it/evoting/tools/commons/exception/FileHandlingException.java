/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.exception;

/**
 * Exception to manage errors related to write and read generic files.
 */
public class FileHandlingException extends BaseException {

	/**
	 *
	 */
	private static final long serialVersionUID = -2098139203998056986L;

	/**
	 * Instantiates a new file handling exception.
	 */
	public FileHandlingException(ErrorCode errorCode) {
		super(errorCode);
	}

	/**
	 * Instantiates a new file handling exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 */
	public FileHandlingException(final String message, final ErrorCode errorCode) {
		super(message, errorCode);
	}

	/**
	 * Instantiates a new file handling exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 * @param cause     the cause
	 */
	public FileHandlingException(final String message, final ErrorCode errorCode, final Throwable cause) {
		super(message, errorCode, cause);
	}

}
