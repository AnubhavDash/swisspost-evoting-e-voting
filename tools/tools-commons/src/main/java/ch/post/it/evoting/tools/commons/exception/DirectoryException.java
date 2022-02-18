/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.exception;

/**
 * Exception to manage errors related to directory and path.
 */
public class DirectoryException extends BaseException {

	/**
	 *
	 */
	private static final long serialVersionUID = 5121142735306887602L;

	/**
	 * Instantiates a new directory exception.
	 */
	public DirectoryException(final ErrorCode errorCode) {
		super(errorCode);
	}

	/**
	 * Instantiates a new directory exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 */
	public DirectoryException(final String message, final ErrorCode errorCode) {
		super(message, errorCode);
	}

	/**
	 * Instantiates a new directory exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 * @param cause     the cause
	 */
	public DirectoryException(final String message, final ErrorCode errorCode, final Throwable cause) {
		super(message, errorCode, cause);
	}
}
