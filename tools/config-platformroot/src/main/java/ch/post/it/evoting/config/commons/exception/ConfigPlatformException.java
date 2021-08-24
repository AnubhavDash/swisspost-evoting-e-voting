/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons.exception;

public class ConfigPlatformException extends RuntimeException {

	private static final long serialVersionUID = 1391495464878416778L;

	public ConfigPlatformException(final String message) {
		super(message);
	}

	public ConfigPlatformException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public ConfigPlatformException(final Throwable cause) {
		super(cause);
	}
}
