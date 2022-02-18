/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.exception;

/**
 * The BaseException type
 */
public class BaseException extends Exception {

	private static final long serialVersionUID = 1L;

	private final ErrorCode errorCode;

	/**
	 * Instantiates a new Ech base exception.
	 */
	public BaseException(final ErrorCode errorCode) {
		this.errorCode = errorCode;
	}

	/**
	 * Instantiates a new Ech base exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 */
	public BaseException(final String message, final ErrorCode errorCode) {
		super(message);
		this.errorCode = errorCode;
	}

	/**
	 * Instantiates a new Ech base exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 * @param cause     the cause
	 */
	public BaseException(final String message, final ErrorCode errorCode, final Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	/**
	 * Gets error code.
	 *
	 * @return the error code
	 */
	public ErrorCode getErrorCode() {
		return errorCode;
	}
}
