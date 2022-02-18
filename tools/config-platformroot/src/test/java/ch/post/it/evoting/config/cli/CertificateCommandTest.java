/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.cert.Certificate;
import java.util.Map;

import org.junit.BeforeClass;
import org.junit.Test;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.certificates.bean.X509CertificateType;
import ch.post.it.evoting.cryptolib.certificates.utils.PemUtils;
import ch.post.it.evoting.cryptolib.extendedkeystore.cryptoapi.CryptoAPIExtendedKeyStore;
import ch.post.it.evoting.cryptolib.extendedkeystore.service.ExtendedKeyStoreService;
import ch.post.it.evoting.tools.commons.utils.ChainValidator;
import ch.post.it.evoting.tools.commons.utils.PasswordReaderUtils;

import mockit.Mock;
import mockit.MockUp;

public class CertificateCommandTest {

	public static final String OUTPUT_PATH = "target/certificateCSR/";

	public static final char[] ROOT_PASSWORD = "1111111111111111".toCharArray();

	public static final String PRIVATE_KEY_ALIAS = "privatekey";

	private static final String ROOT_KS_PATH = "src/test/resources/testMaterial/platformRoot/swisspostRootCA.sks";

	private static final String CSR_PATH = "src/test/resources/testMaterial/tenantCSR/tenant_manolo_CSR.pem";

	private static Map<String, String> params2values;

	@BeforeClass
	public static void setUp() {

		String[] inputParams = { "-out", OUTPUT_PATH, "-ks", ROOT_KS_PATH, "-csr", CSR_PATH };
		params2values = Action.CERT_TENANT.validateAndArrange(inputParams);

	}

	@Test
	public void certificateTheTenant() throws IOException, GeneralCryptoLibException {

		CertificateCommand certificateCommand = new CertificateCommand();

		new MockUp<PasswordReaderUtils>() {

			@Mock
			public char[] readPasswordFromConsole() {
				return "1111111111111111".toCharArray();
			}
		};

		certificateCommand.execute(params2values);

		Path pathCertificate = Paths.get(OUTPUT_PATH, "tenant_manolo.pem");

		Certificate certificate = PemUtils.certificateFromPem(new String(Files.readAllBytes(pathCertificate), StandardCharsets.UTF_8));
		CryptoAPIExtendedKeyStore rootKeyStore = new ExtendedKeyStoreService().loadKeyStore(Paths.get(ROOT_KS_PATH), ROOT_PASSWORD);
		Certificate platformRootCA = rootKeyStore.getCertificateChain(PRIVATE_KEY_ALIAS)[0];

		ChainValidator.validateChain(platformRootCA, certificate, X509CertificateType.CERTIFICATE_AUTHORITY);

	}

}
