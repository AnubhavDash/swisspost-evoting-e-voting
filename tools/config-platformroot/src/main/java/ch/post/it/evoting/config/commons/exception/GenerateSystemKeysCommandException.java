/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons.exception;

public class GenerateSystemKeysCommandException extends ConfigPlatformException {

	private static final long serialVersionUID = -2172134869385078201L;

	public GenerateSystemKeysCommandException(final String message) {
		super(message);
	}

	public GenerateSystemKeysCommandException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public GenerateSystemKeysCommandException(final Throwable cause) {
		super(cause);
	}
}
