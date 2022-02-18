/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.results.counter;

import java.nio.file.Paths;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import ch.post.it.evoting.ech.results.counter.tools.Reader;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.integration.sdf.Results;

public class ReaderTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes/results-counter";

	Reader reader = new Reader();

	@Before
	public void setUp() {
		System.setProperty("logPath", "logs/test.log");
	}

	@Test
	public void testVerifySign() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/verifySign/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/verifySign/evoting-decrypt.xml").toString();
		String integrationCaPath = Paths.get(TARGET_RESOURCES_PATH, "election/verifySign/trustedCA.pem").toString();
		String abCaPath = Paths.get(TARGET_RESOURCES_PATH, "election/verifySign/platformRootCA.pem").toString();

		boolean verifySign = true;

		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, integrationCaPath, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, abCaPath, verifySign);

		Assert.assertNotNull(eVotingConfig);
		Assert.assertNotNull(eVotingDecrypt);
	}
}
