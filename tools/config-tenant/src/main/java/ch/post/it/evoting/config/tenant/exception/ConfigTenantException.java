/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.tenant.exception;

public class ConfigTenantException extends RuntimeException {

	private static final long serialVersionUID = -7972511828583990234L;

	public ConfigTenantException(final String message) {
		super(message);
	}

	public ConfigTenantException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public ConfigTenantException(final Throwable cause) {
		super(cause);
	}

}
