/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons.exception;

public class CertificateCommandException extends ConfigPlatformException {

	private static final long serialVersionUID = 730152086340252559L;

	public CertificateCommandException(final String message) {
		super(message);
	}

	public CertificateCommandException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public CertificateCommandException(final Throwable cause) {
		super(cause);
	}
}
