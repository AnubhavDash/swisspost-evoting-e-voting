/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PasswordCleanerTest {

	private static final PasswordCleaner target = new PasswordCleaner();

	@Test
	void whenCleanThenPasswordCleaned() {

		String password = "Q5H4B5WUIQWCR6J3UQS2KEVVZU";

		char[] passwordAsCharArray = password.toCharArray();

		target.clean(passwordAsCharArray);

		for (char c : passwordAsCharArray) {
			assertEquals('\u0000', c);
		}
	}
}