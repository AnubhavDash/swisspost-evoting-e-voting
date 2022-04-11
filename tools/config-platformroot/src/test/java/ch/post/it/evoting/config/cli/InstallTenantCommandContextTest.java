/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;

import java.security.KeyPair;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.config.commons.ConfigPlatformRootKeyLoader;
import ch.post.it.evoting.config.commons.exception.ConfigPlatformRootException;
import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;

@ExtendWith(MockitoExtension.class)
class InstallTenantCommandContextTest {

	private static final String TENANT_CERT = "src/test/resources/testMaterial/tenantCAandKS/tenant_manolo.pem";

	private static final String SYSTEM_KEYS = "src/test/resources/testMaterial/systemKeys";

	private static final String PASSWORD = "33HQ7IHDTCHIV35SHBAOG7HKXAS4CI2Z";

	private static Map<String, String> params2values;

	@BeforeAll
	static void setUp() {
		String[] inputParams = { "-tenantid", "100", "-tenantcert", TENANT_CERT, "-systemkeys", SYSTEM_KEYS, "-password", PASSWORD };
		params2values = Action.INSTALL_TENANT.validateAndArrange(inputParams);
	}

	@Test
	void installPlatformToContexts() throws ConfigPlatformRootException {
		try (MockedStatic<ConfigPlatformRootKeyLoader> configPlatformRootKeyLoaderMockedStatic = Mockito.mockStatic(
				ConfigPlatformRootKeyLoader.class)) {
			final ConfigPlatformRootKeyLoader mock = Mockito.mock(ConfigPlatformRootKeyLoader.class);
			configPlatformRootKeyLoaderMockedStatic.when(ConfigPlatformRootKeyLoader::getInstance).thenReturn(mock);
			AsymmetricService asymmetricService = new AsymmetricService();
			KeyPair keyPair = asymmetricService.getKeyPairForSigning();
			when(mock.getPrivateKeyFromKeystore(Mockito.anyString())).thenReturn(keyPair.getPrivate());

			assertDoesNotThrow(() -> new InstallTenantCommand().execute(params2values));
		}
	}
}
