/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons.exception;

public class CredentialPropertiesProviderException extends ConfigPlatformException {

	private static final long serialVersionUID = 5477102761934186262L;

	public CredentialPropertiesProviderException(final String message) {
		super(message);
	}

	public CredentialPropertiesProviderException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public CredentialPropertiesProviderException(final Throwable cause) {
		super(cause);
	}
}
