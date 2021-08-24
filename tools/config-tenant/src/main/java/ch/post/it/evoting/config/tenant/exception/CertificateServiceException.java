/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.tenant.exception;

public class CertificateServiceException extends ConfigTenantException {

	private static final long serialVersionUID = 4184732808649095700L;

	public CertificateServiceException(final String message) {
		super(message);
	}

	public CertificateServiceException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public CertificateServiceException(final Throwable cause) {
		super(cause);
	}

}
