/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.exception;

public class CSRLoaderException extends RuntimeException {

	private static final long serialVersionUID = 3115164062771006609L;

	public CSRLoaderException(final String message) {
		super(message);
	}

	public CSRLoaderException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public CSRLoaderException(final Throwable cause) {
		super(cause);
	}

}
