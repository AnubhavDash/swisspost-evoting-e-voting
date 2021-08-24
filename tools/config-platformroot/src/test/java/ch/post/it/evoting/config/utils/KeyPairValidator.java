/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.utils;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.PublicKey;

import org.junit.Assert;

import ch.post.it.evoting.cryptolib.api.asymmetric.AsymmetricServiceAPI;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;

public class KeyPairValidator {

	public void validateKeyPair(final PublicKey publicKey, final PrivateKey privateKey) throws GeneralCryptoLibException {

		final AsymmetricServiceAPI asymService = new AsymmetricService();

		final String testString = "word to be tested by foo hahaha bar";
		final byte[] encryptedTestString = asymService.encrypt(publicKey, testString.getBytes(StandardCharsets.UTF_8));
		final byte[] decryptedTestString = asymService.decrypt(privateKey, encryptedTestString);
		final String decrypted = new String(decryptedTestString, StandardCharsets.UTF_8);

		Assert.assertEquals(testString, decrypted);
	}
}
