/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.install;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.security.KeyPair;
import java.security.PrivateKey;

import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.NodeIdentifier;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RestClientConnectionManager;

class PlatformDataUploaderTest {

	@Test
	void test() {
		AsymmetricService asymmetricService = new AsymmetricService();
		KeyPair keyPair = asymmetricService.getKeyPairForSigning();
		PrivateKey privateKey = keyPair.getPrivate();

		assertNotNull(privateKey);

		RestClientConnectionManager.getInstance()
				.getRestClientWithInterceptor("https://localhost:8080", privateKey, NodeIdentifier.CONFIG_PLATFORM_ROOT);

	}

}
