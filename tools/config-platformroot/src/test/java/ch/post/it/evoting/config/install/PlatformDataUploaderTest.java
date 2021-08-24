/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.install;

import java.security.KeyPair;
import java.security.PrivateKey;

import org.junit.Assert;
import org.junit.Test;

import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.NodeIdentifier;
import ch.post.it.evoting.votingserver.commons.infrastructure.exception.OvCommonsInfrastructureException;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RestClientConnectionManager;

public class PlatformDataUploaderTest {

	@Test
	public void test() throws OvCommonsInfrastructureException {

		AsymmetricService asymmetricService = new AsymmetricService();
		KeyPair keyPair = asymmetricService.getKeyPairForSigning();
		PrivateKey privateKey = keyPair.getPrivate();

		Assert.assertNotNull(privateKey);

		RestClientConnectionManager.getInstance()
				.getRestClientWithInterceptor("https://localhost:8080", privateKey, NodeIdentifier.CONFIG_PLATFORM_ROOT);

	}

}
