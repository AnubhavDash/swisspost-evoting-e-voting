/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils;

import java.util.Arrays;

public final class PasswordCleaner {

	public void clean(final char[] password) {
		Arrays.fill(password, '\u0000');
	}
}