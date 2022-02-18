/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons.exception;

/**
 * The class {@code ConfigPlatformRootException} and its subclasses are <em>checked</em> exceptions.
 * They indicate that some kind of expected condition had happened and the caller application might
 * want to catch.
 */
public class ConfigPlatformRootException extends Exception {

	private static final long serialVersionUID = -2520664061262060862L;

	public ConfigPlatformRootException(final String message) {
		super(message);
	}

	public ConfigPlatformRootException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public ConfigPlatformRootException(final Throwable cause) {
		super(cause);
	}
}
