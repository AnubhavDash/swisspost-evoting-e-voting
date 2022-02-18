/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.tenant.exception;

public class IOUtilsServiceException extends ConfigTenantException {

	private static final long serialVersionUID = -195648582489872312L;

	public IOUtilsServiceException(final String message) {
		super(message);
	}

	public IOUtilsServiceException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public IOUtilsServiceException(final Throwable cause) {
		super(cause);
	}

}
