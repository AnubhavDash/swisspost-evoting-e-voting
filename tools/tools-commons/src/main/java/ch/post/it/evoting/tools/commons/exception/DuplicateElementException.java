/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.exception;

/**
 * Exception to manage errors related to duplicated elements.
 */
public class DuplicateElementException extends BaseRuntimeException {

	/**
	 *
	 */
	private static final long serialVersionUID = -4413065799043408887L;

	/**
	 * Instantiates a new duplicate element exception.
	 */
	public DuplicateElementException(final ErrorCode errorCode) {
		super(errorCode);
	}

	/**
	 * Instantiates a new duplicate element exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 */
	public DuplicateElementException(final String message, final ErrorCode errorCode) {
		super(message, errorCode);
	}

	/**
	 * Instantiates a new duplicate element exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 * @param cause     the cause
	 */
	public DuplicateElementException(final String message, final ErrorCode errorCode, final Throwable cause) {
		super(message, errorCode, cause);
	}
}
