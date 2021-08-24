/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.util.Map;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.runners.MockitoJUnitRunner;

import ch.post.it.evoting.config.commons.ConfigPlatformRootKeyLoader;
import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;

import mockit.Mock;
import mockit.MockUp;

@RunWith(MockitoJUnitRunner.class)
public class InstallTenantCommandContextTest {

	private static final String TENANT_CERT = "src/test/resources/testMaterial/tenantCAandKS/tenant_manolo.pem";

	private static final String SYSTEM_KEYS = "src/test/resources/testMaterial/systemKeys";

	private static final String PASSWORD = "33HQ7IHDTCHIV35SHBAOG7HKXAS4CI2Z";

	private static Map<String, String> params2values;

	@BeforeClass
	public static void setUp() {

		String[] inputParams = { "-tenantid", "100", "-tenantcert", TENANT_CERT, "-systemkeys", SYSTEM_KEYS, "-password", PASSWORD };
		params2values = Action.INSTALL_TENANT.validateAndArrange(inputParams);
	}

	@Test
	public void installPlatformToContexts() {
		new MockUp<ConfigPlatformRootKeyLoader>() {
			@Mock
			PrivateKey getPrivateKeyFromKeystore(final String password) {
				AsymmetricService asymmetricService = new AsymmetricService();
				KeyPair keyPair = asymmetricService.getKeyPairForSigning();
				return keyPair.getPrivate();
			}
		};
		new InstallTenantCommand().execute(params2values);
	}
}
