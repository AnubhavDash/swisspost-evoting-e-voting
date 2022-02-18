/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.exception;

/**
 * Exception to manage errors related to arguments.
 */
public class ArgumentException extends BaseException {

	private static final long serialVersionUID = 4227271328477785725L;

	/**
	 * Instantiates a new argument exception.
	 */
	public ArgumentException(ErrorCode errorCode) {
		super(errorCode);
	}

	/**
	 * Instantiates a new argument exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 */
	public ArgumentException(final String message, final ErrorCode errorCode) {
		super(message, errorCode);
	}

	/**
	 * Instantiates a new argument exception.
	 *
	 * @param e
	 * @param errorCode
	 */
	public ArgumentException(final Exception e, final ErrorCode errorCode) {
		super(e.getMessage(), errorCode);
	}

	/**
	 * Instantiates a new argument exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 * @param cause     the cause
	 */
	public ArgumentException(final String message, final ErrorCode errorCode, final Throwable cause) {
		super(message, errorCode, cause);
	}

}
