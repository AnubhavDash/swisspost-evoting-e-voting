/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils;

import java.io.Console;
import java.util.Arrays;

import ch.post.it.evoting.tools.commons.exception.PasswordReaderUtilsException;

/**
 * Provides utilities to read passwords.
 */
public class PasswordReaderUtils {

	/**
	 * Non-public constructor
	 */
	private PasswordReaderUtils() {
	}

	/**
	 * Reads a password twice in order to confirm that the user wrote it correctly.
	 * <p>
	 * Note that this method is to be used when asking a password to the user when creating a
	 * Keystore.
	 * </p>
	 */
	public static char[] readPasswordFromConsoleAndConfirm() {

		Console console = getConsole();

		boolean noMatch;
		char[] password1;
		char[] password2;
		do {
			password1 = console.readPassword("Please choose a password for the keystore (it must contain at least 16 characters): ");
			password2 = console.readPassword("Enter the password again: ");
			noMatch = !Arrays.equals(password1, password2);
			if (noMatch) {
				console.format("Passwords don't match. Try again.%n");
			} else {
				console.format("Password correctly set.%n");
			}
		} while (noMatch);

		Arrays.fill(password2, '\u0000');
		return password1;
	}

	/**
	 * Reads a password from console.
	 * <p>
	 * Note that this method is to be used when asking a password to the user when opening a Keystore.
	 * </p>
	 */
	public static char[] readPasswordFromConsole() {
		Console console = getConsole();
		return console.readPassword("Enter your password: ");
	}

	private static Console getConsole() {
		Console console = System.console();
		if (console == null) {
			throw new PasswordReaderUtilsException("No console was found");
		}
		return console;
	}
}
