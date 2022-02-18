/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.exception;

/**
 * Exception to manage errors related to not found elements.
 */
public class ElementNotFoundException extends BaseRuntimeException {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * Instantiates a new element not found exception.
	 */
	public ElementNotFoundException(final ErrorCode errorCode) {
		super(errorCode);
	}

	/**
	 * Instantiates a new element not found exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 */
	public ElementNotFoundException(final String message, final ErrorCode errorCode) {
		super(message, errorCode);
	}

	/**
	 * Instantiates a new element not found exception.
	 *
	 * @param message   the message
	 * @param errorCode the error code
	 * @param cause     the cause
	 */
	public ElementNotFoundException(final String message, final ErrorCode errorCode, final Throwable cause) {
		super(message, errorCode, cause);
	}
}
