/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons.exception;

public class GenerateCommandException extends ConfigPlatformException {

	private static final long serialVersionUID = -7845530821348379663L;

	public GenerateCommandException(final String message) {
		super(message);
	}

	public GenerateCommandException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public GenerateCommandException(final Throwable cause) {
		super(cause);
	}
}
