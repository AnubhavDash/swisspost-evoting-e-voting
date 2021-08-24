/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.spf.generator.settings;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.junit.BeforeClass;
import org.junit.Test;

import ch.post.it.evoting.tools.commons.exception.ArgumentException;

public class SettingsTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes";

	static final String ELECTION_EVENT_ID = "0a1e2fba4cc54e3e96afad8cf26c4959";

	static String privateKey;

	Settings settings = new Settings();

	@BeforeClass
	static public void init() throws IOException {

		privateKey = new String(Files.readAllBytes(Paths.get(TARGET_RESOURCES_PATH, "input/csr/privateKey.pem")), StandardCharsets.UTF_8);
	}

	@Test
	public void testValidArguments() throws ArgumentException {

		configureSettings();

		settings.validateArguments();
	}

	@Test(expected = ArgumentException.class)
	public void testMissingFolderArgument() throws ArgumentException {

		configureSettings();
		settings.setFolder(null);

		settings.validateArguments();
	}

	@Test(expected = ArgumentException.class)
	public void testMissingPatternArgument() throws ArgumentException {

		configureSettings();
		settings.setPattern(null);

		settings.validateArguments();
	}

	@Test(expected = ArgumentException.class)
	public void testMissingVotingCardAliasToIdInArgument() throws ArgumentException {

		configureSettings();
		settings.setVotingCardAliasToIdIn(null);

		settings.validateArguments();
	}

	@Test(expected = ArgumentException.class)
	public void testMissingDataConfigPathArgument() throws ArgumentException {

		configureSettings();
		settings.setDataConfigPath(null);

		settings.validateArguments();
	}

	@Test(expected = ArgumentException.class)
	public void testMissingPrivateKeyArgument() throws ArgumentException {

		configureSettings();
		settings.setPrivateKey(null);

		settings.validateArguments();
	}

	@Test(expected = ArgumentException.class)
	public void testMissingCsrPathArgument() throws ArgumentException {

		configureSettings();
		settings.setCsrPath(null);

		settings.validateArguments();
	}

	@Test(expected = ArgumentException.class)
	public void testMissingEeidArgument() throws ArgumentException {

		configureSettings();
		settings.setEeId(null);

		settings.validateArguments();
	}

	@Test(expected = ArgumentException.class)
	public void testMissingElectionExportInArgument() throws ArgumentException {

		configureSettings();
		settings.setElectionExportIn(null);

		settings.validateArguments();
	}

	@Test(expected = ArgumentException.class)
	public void testMissingOutputArgument() throws ArgumentException {

		configureSettings();
		settings.setOutput(null);

		settings.validateArguments();
	}

	private void configureSettings() {

		settings.setFolder(Paths.get(TARGET_RESOURCES_PATH, "input/printing").toString());
		settings.setPattern("printingData");
		settings.setVotingCardAliasToIdIn(Paths.get(TARGET_RESOURCES_PATH, "input/voting_card_alias_to_id_test.csv").toString());
		settings.setDataConfigPath(Paths.get(TARGET_RESOURCES_PATH, "input/resultsCounterConfig_test.json").toString());
		settings.setPrivateKey(privateKey);
		settings.setCsrPath(Paths.get(TARGET_RESOURCES_PATH, "input/csr").toString());
		settings.setEeId(ELECTION_EVENT_ID);
		settings.setElectionExportIn("electionExportIn");
		settings.setOutput(Paths.get(TARGET_RESOURCES_PATH, "input/spf_test.xml").toString());
	}
}
