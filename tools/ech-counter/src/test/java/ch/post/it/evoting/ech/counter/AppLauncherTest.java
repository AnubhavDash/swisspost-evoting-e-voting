/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.counter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Appender;
import org.apache.log4j.Layout;
import org.apache.log4j.Logger;
import org.apache.log4j.PatternLayout;
import org.apache.log4j.WriterAppender;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import ch.post.it.evoting.ech.counter.constants.Arguments;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;

public class AppLauncherTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes";

	static final String ELECTION_EVENT_ID = "0a1e2fba4cc54e3e96afad8cf26c4959";

	String eVotingConfig;

	String eVotingDecrypt;

	String output;

	String privateKey;

	String csrPath;

	String electionExportPath;

	ByteArrayOutputStream out;

	Logger errorLogger;

	Logger successLogger;

	@Before
	public void setUp() throws IOException {
		System.setProperty("logPath", "logs/test.log");

		eVotingConfig = Paths.get(TARGET_RESOURCES_PATH, "/input/configuration-anonymized.xml").toString();

		eVotingDecrypt = Paths.get(TARGET_RESOURCES_PATH, "/input/evoting-decrypt.xml").toString();

		output = Paths.get(TARGET_RESOURCES_PATH, "/output/eCH0110.xml").toString();

		privateKey = new String(Files.readAllBytes(Paths.get(TARGET_RESOURCES_PATH, "input/csr/privateKey.pem")), StandardCharsets.UTF_8);

		csrPath = Paths.get(TARGET_RESOURCES_PATH, "/input/csr").toString();

		electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "/input/elections_config.json").toString();

		out = new ByteArrayOutputStream();
		Layout layout = new PatternLayout("%m");
		System.setProperty("logPath", "logs/test");
		errorLogger = Logger.getLogger("ERROR_LOGGER");
		successLogger = Logger.getLogger("STD_LOGGER");
		Appender appender = new WriterAppender(layout, out);
		errorLogger.addAppender(appender);
		successLogger.addAppender(appender);

	}

	@Test
	public void testHelpTest() {

		List<String> args = new ArrayList<>();
		args.add("--help");

		AppLauncher.main(args.toArray(new String[args.size()]));

	}

	@Test
	public void testInvalidParameter() {

		List<String> args = new ArrayList<>();
		args.add("-invalid");
		args.add("test");

		AppLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.PARAMETER_NOT_VALID.getNumber()), logMsg);
	}

	@Test
	@Ignore
	public void testSuccessWithLogTest() {

		List<String> args = new ArrayList<>();
		args.add(Arguments.OUTPUT);
		args.add(output);
		args.add(Arguments.E_VOTING_DECRYPT_IN);
		args.add(eVotingDecrypt);
		args.add(Arguments.E_VOTING_CONFIG_IN);
		args.add(eVotingConfig);
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(ELECTION_EVENT_ID);
		args.add(Arguments.AB_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "/input/tenant_100.pem").toString());
		args.add(Arguments.AB_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "/input/platformRootCA.pem").toString());
		args.add(Arguments.INTEGRATION_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "/input/trustedCA.pem").toString());
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.CSR_PATH);
		args.add(csrPath);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(electionExportPath);
		args.add(Arguments.LOGGER);
		args.add(Paths.get(TARGET_RESOURCES_PATH + "/vote/log_test.log").toString());

		AppLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	@Ignore
	public void testSuccessWithoutLogTest() {

		List<String> args = new ArrayList<>();

		args.add(Arguments.OUTPUT);
		args.add(output);
		args.add(Arguments.E_VOTING_DECRYPT_IN);
		args.add(eVotingDecrypt);
		args.add(Arguments.E_VOTING_CONFIG_IN);
		args.add(eVotingConfig);
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(ELECTION_EVENT_ID);
		args.add(Arguments.AB_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "/input/tenant_100.pem").toString());
		args.add(Arguments.AB_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "/input/platformRootCA.pem").toString());
		args.add(Arguments.INTEGRATION_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "/input/trustedCA.pem").toString());
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.CSR_PATH);
		args.add(csrPath);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(electionExportPath);

		AppLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testMissingAllParameters() {

		List<String> args = new ArrayList<>();

		AppLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.MISSING_PARAMETER.getNumber()), logMsg);

	}

	@Test
	public void testMissingOutput() {

		List<String> args = new ArrayList<>();

		args.add(Arguments.E_VOTING_DECRYPT_IN);
		args.add(eVotingDecrypt);
		args.add(Arguments.E_VOTING_CONFIG_IN);
		args.add(eVotingConfig);

		AppLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.MISSING_PARAMETER.getNumber()), logMsg);
	}
}
