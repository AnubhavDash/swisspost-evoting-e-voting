/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons.exception;

public class GenerateControlComponentNodeCertsAndKeysException extends ConfigPlatformException {

	private static final long serialVersionUID = 8437899453138116436L;

	public GenerateControlComponentNodeCertsAndKeysException(final String message) {
		super(message);
	}

	public GenerateControlComponentNodeCertsAndKeysException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public GenerateControlComponentNodeCertsAndKeysException(final Throwable cause) {
		super(cause);
	}
}
