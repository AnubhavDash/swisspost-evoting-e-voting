/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons.exception;

public class InstallTenantCommandException extends ConfigPlatformException {

	private static final long serialVersionUID = -7386041529966383152L;

	public InstallTenantCommandException(final String message) {
		super(message);
	}

	public InstallTenantCommandException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public InstallTenantCommandException(final Throwable cause) {
		super(cause);
	}
}
