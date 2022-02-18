/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.exception;

/**
 * The ECHBaseRuntimeException type
 */
public class BaseRuntimeException extends RuntimeException {
	/**
	 *
	 */
	private static final long serialVersionUID = 1419675842095907805L;

	private final ErrorCode errorCode;

	/**
	 * Instantiates a new base runtime exception.
	 */
	public BaseRuntimeException(final ErrorCode errorCode) {
		this.errorCode = errorCode;
	}

	/**
	 * Instantiates a new base runtime exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 */
	public BaseRuntimeException(final String message, final ErrorCode errorCode) {
		super(message);
		this.errorCode = errorCode;
	}

	/**
	 * Instantiates a new base runtime exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 * @param cause     the cause
	 */
	public BaseRuntimeException(final String message, final ErrorCode errorCode, final Throwable cause) {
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
