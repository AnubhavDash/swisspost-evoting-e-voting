/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons.exception;

public class PlataformDataUploaderException extends ConfigPlatformException {

	private static final long serialVersionUID = -7890379004551324084L;

	public PlataformDataUploaderException(final String message) {
		super(message);
	}

	public PlataformDataUploaderException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public PlataformDataUploaderException(final Throwable cause) {
		super(cause);
	}
}
