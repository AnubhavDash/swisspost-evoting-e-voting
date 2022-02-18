/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons.exception;

public class CommandFactoryException extends ConfigPlatformException {

	private static final long serialVersionUID = 952070105485302476L;

	public CommandFactoryException(final String message) {
		super(message);
	}

	public CommandFactoryException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public CommandFactoryException(final Throwable cause) {
		super(cause);
	}
}
