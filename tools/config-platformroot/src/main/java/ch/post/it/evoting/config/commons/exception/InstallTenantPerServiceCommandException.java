/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons.exception;

public class InstallTenantPerServiceCommandException extends ConfigPlatformException {

	private static final long serialVersionUID = -3257288177187687966L;

	public InstallTenantPerServiceCommandException(final String message) {
		super(message);
	}

	public InstallTenantPerServiceCommandException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public InstallTenantPerServiceCommandException(final Throwable cause) {
		super(cause);
	}
}
