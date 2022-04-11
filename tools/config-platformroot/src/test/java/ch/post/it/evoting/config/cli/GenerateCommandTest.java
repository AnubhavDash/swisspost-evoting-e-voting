/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.util.Date;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import ch.post.it.evoting.config.utils.KeyPairValidator;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.certificates.factory.CryptoX509Certificate;
import ch.post.it.evoting.cryptolib.certificates.utils.PemUtils;
import ch.post.it.evoting.cryptolib.extendedkeystore.cryptoapi.CryptoAPIExtendedKeyStore;
import ch.post.it.evoting.cryptolib.extendedkeystore.service.ExtendedKeyStoreService;
import ch.post.it.evoting.tools.commons.utils.PasswordReaderUtils;

class GenerateCommandTest {

	private static final String OUTPUT_PATH = "target/generatePlatformRoot/";

	private static final char[] PASSWORD = "1111111111111111".toCharArray();

	private static final String PRIVATE_KEY_ALIAS = "privatekey";

	private static final String PLATFORM_NAME = "foo";

	private static Map<String, String> params2values;

	@BeforeAll
	static void setUp() {

		String[] inputParams = { "-out", OUTPUT_PATH, "-name", PLATFORM_NAME };
		params2values = Action.GEN_ROOT.validateAndArrange(inputParams);

	}

	@Test
	void generateThePlatformRootKeys() throws GeneralCryptoLibException, IOException {
		try (MockedStatic<PasswordReaderUtils> passwordReaderUtilsMockedStatic = Mockito.mockStatic(PasswordReaderUtils.class)) {
			passwordReaderUtilsMockedStatic.when(PasswordReaderUtils::readPasswordFromConsoleAndConfirm).thenReturn("1111111111111111".toCharArray());

			GenerateCommand generateCommand = new GenerateCommand();
			generateCommand.execute(params2values);

			Path pathCertificate = Paths.get(OUTPUT_PATH, PLATFORM_NAME + "RootCA.pem");
			assertTrue(Files.exists(pathCertificate));

			Path pathKeyStore = Paths.get(OUTPUT_PATH, PLATFORM_NAME + "RootCA.sks");
			assertTrue(Files.exists(pathKeyStore));

			CryptoAPIExtendedKeyStore rootKeyStore = new ExtendedKeyStoreService().loadKeyStore(pathKeyStore, PASSWORD);
			PrivateKey privatekey = rootKeyStore.getPrivateKeyEntry(PRIVATE_KEY_ALIAS, PASSWORD);
			PublicKey keyStoreCertPubKey = rootKeyStore.getCertificateChain(PRIVATE_KEY_ALIAS)[0].getPublicKey();
			X509Certificate certificate = (X509Certificate) PemUtils
					.certificateFromPem(new String(Files.readAllBytes(pathCertificate), StandardCharsets.UTF_8));

			CryptoX509Certificate cryptoCert = new CryptoX509Certificate(certificate);
			assertTrue(cryptoCert.getSubjectDn().getCommonName().contains(PLATFORM_NAME));

			Date notBefore = cryptoCert.getNotBefore();
			Date notAfter = cryptoCert.getNotAfter();
			assertTrue(notAfter.after(notBefore));

			KeyPairValidator validator = new KeyPairValidator();
			validator.validateKeyPair(keyStoreCertPubKey, privatekey);

			PublicKey certPubKey = certificate.getPublicKey();
			validator.validateKeyPair(certPubKey, privatekey);
		}

	}

}
