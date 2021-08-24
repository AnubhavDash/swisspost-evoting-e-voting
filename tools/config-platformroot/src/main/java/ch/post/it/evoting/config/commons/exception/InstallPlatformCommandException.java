/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons.exception;

public class InstallPlatformCommandException extends ConfigPlatformException {

	private static final long serialVersionUID = -5724349179957091099L;

	public InstallPlatformCommandException(final String message) {
		super(message);
	}

	public InstallPlatformCommandException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public InstallPlatformCommandException(final Throwable cause) {
		super(cause);
	}
}
