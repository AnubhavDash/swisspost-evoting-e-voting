/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.tenant.exception;

public class KeyStoreServiceException extends ConfigTenantException {

	private static final long serialVersionUID = -3589200081340878956L;

	public KeyStoreServiceException(final String message) {
		super(message);
	}

	public KeyStoreServiceException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public KeyStoreServiceException(final Throwable cause) {
		super(cause);
	}

}
