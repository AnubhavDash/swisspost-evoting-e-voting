/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.exception;

/**
 * Exception to manage errors related to validations.
 */
public class ValidationException extends BaseException {

	private static final long serialVersionUID = 3813828482262226660L;

	/**
	 * Instantiates a new validation exception.
	 */
	public ValidationException(ErrorCode errorCode) {
		super(errorCode);
	}

	/**
	 * Instantiates a new validation exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 */
	public ValidationException(final String message, final ErrorCode errorCode) {
		super(message, errorCode);
	}

	/**
	 * Instantiates a new validation exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 * @param cause     the cause
	 */
	public ValidationException(final String message, final ErrorCode errorCode, final Throwable cause) {
		super(message, errorCode, cause);
	}

}
