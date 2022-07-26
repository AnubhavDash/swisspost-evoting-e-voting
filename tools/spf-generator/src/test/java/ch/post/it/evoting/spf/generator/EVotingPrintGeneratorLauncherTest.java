/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.spf.generator;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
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
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;

import ch.post.it.evoting.spf.generator.constants.Arguments;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierP7;

/**
 * Junit test for SPFGeneratorLauncher
 */
public class EVotingPrintGeneratorLauncherTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes";

	static final String ELECTION_EVENT_ID = "0a1e2fba4cc54e3e96afad8cf26c4959";

	static final String PLATFORM_ROOT_CA_PATH = TARGET_RESOURCES_PATH + "/input/platformRootCA.pem";

	static final String TENANT_CERTIFICATE_PATH = TARGET_RESOURCES_PATH + "/input/tenant_100.pem";

	static VerifierP7 verifierP7;

	static String privateKey;

	String printingDataFolder;
	String printingDataPattern;
	String votingCardAliasToIdPath;
	String dcPath;
	String printFilePath;
	String csrPath;
	String electionExportPath;
	String electionEventId;
	ByteArrayOutputStream out;
	Logger errorLogger;
	Logger successLogger;
	String log;

	@BeforeClass
	static public void init() throws IOException {

		verifierP7 = new VerifierP7();

		privateKey = new String(Files.readAllBytes(Paths.get(TARGET_RESOURCES_PATH, "input/csr/privateKey.pem")), StandardCharsets.UTF_8);
	}

	@Before
	public void setUp() {

		printingDataFolder = Paths.get(TARGET_RESOURCES_PATH, "input/printing").toString();
		printingDataPattern = "printingData";
		votingCardAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "input/voting_card_alias_to_id_Post_E2E_DEV.csv").toString();
		dcPath = Paths.get(TARGET_RESOURCES_PATH, "input/dataConfig_Post_E2E_DEV.json").toString();
		printFilePath = Paths.get(TARGET_RESOURCES_PATH, "output/printing_file.xml").toString();
		csrPath = Paths.get(TARGET_RESOURCES_PATH, "input/csr").toString();
		electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "input/elections_config.json").toString();
		electionEventId = ELECTION_EVENT_ID;
		log = TARGET_RESOURCES_PATH + "/input/log_test.log";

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
	public void testHelp() {
		List<String> args = new ArrayList<>();
		args.add("--help");

		EVotingPrintLauncher.main(args.toArray(new String[args.size()]));

	}

	@Test
	@Ignore("need to generate test files")
	public void testSuccess() throws BaseException {

		List<String> args = new ArrayList<>();
		args.add(Arguments.FOLDER);
		args.add(printingDataFolder);
		args.add(Arguments.PATTERN);
		args.add(printingDataPattern);
		args.add(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		args.add(votingCardAliasToIdPath);
		args.add(Arguments.DATA_CONFIG);
		args.add(dcPath);
		args.add(Arguments.OUTPUT);
		args.add(printFilePath);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.AB_CA_PATH);
		args.add(TENANT_CERTIFICATE_PATH);
		args.add(Arguments.AB_CA_PATH);
		args.add(PLATFORM_ROOT_CA_PATH);
		args.add(Arguments.CSR_PATH);
		args.add(csrPath);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(electionExportPath);
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(electionEventId);
		args.add(Arguments.LOGGER);
		args.add(log);

		EVotingPrintLauncher.main(args.toArray(new String[args.size()]));

		verifierP7.verifyP7Signature(printFilePath, PLATFORM_ROOT_CA_PATH);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	@Ignore("need to generate test files")
	public void testWithoutLog() throws BaseException {

		List<String> args = new ArrayList<>();
		args.add(Arguments.FOLDER);
		args.add(printingDataFolder);
		args.add(Arguments.PATTERN);
		args.add(printingDataPattern);
		args.add(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		args.add(votingCardAliasToIdPath);
		args.add(Arguments.DATA_CONFIG);
		args.add(dcPath);
		args.add(Arguments.OUTPUT);
		args.add(printFilePath);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.AB_CA_PATH);
		args.add(TENANT_CERTIFICATE_PATH);
		args.add(Arguments.AB_CA_PATH);
		args.add(PLATFORM_ROOT_CA_PATH);
		args.add(Arguments.CSR_PATH);
		args.add(csrPath);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(electionExportPath);
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(electionEventId);

		EVotingPrintLauncher.main(args.toArray(new String[args.size()]));

		verifierP7.verifyP7Signature(printFilePath, PLATFORM_ROOT_CA_PATH);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testInvalidParameter() {

		List<String> args = new ArrayList<>();
		args.add("-invalid");
		args.add(printingDataFolder);

		EVotingPrintLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.PARAMETER_NOT_VALID.getNumber()), logMsg);
	}

	@Test
	public void testFolderMissing() {

		List<String> args = new ArrayList<>();

		args.add(Arguments.PATTERN);
		args.add(printingDataPattern);
		args.add(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		args.add(votingCardAliasToIdPath);
		args.add(Arguments.DATA_CONFIG);
		args.add(dcPath);
		args.add(Arguments.OUTPUT);
		args.add(printFilePath);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.AB_CA_PATH);
		args.add(PLATFORM_ROOT_CA_PATH);
		args.add(Arguments.AB_CA_PATH);
		args.add(TENANT_CERTIFICATE_PATH);
		args.add(Arguments.CSR_PATH);
		args.add(csrPath);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(electionExportPath);
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(electionEventId);

		EVotingPrintLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.MISSING_PARAMETER.getNumber()), logMsg);
	}

	@Test
	public void testPatternMissing() {

		List<String> args = new ArrayList<>();
		args.add(Arguments.FOLDER);
		args.add(printingDataFolder);
		args.add(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		args.add(votingCardAliasToIdPath);
		args.add(Arguments.DATA_CONFIG);
		args.add(dcPath);
		args.add(Arguments.OUTPUT);
		args.add(printFilePath);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.AB_CA_PATH);
		args.add(PLATFORM_ROOT_CA_PATH);
		args.add(Arguments.AB_CA_PATH);
		args.add(TENANT_CERTIFICATE_PATH);
		args.add(Arguments.CSR_PATH);
		args.add(csrPath);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(electionExportPath);
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(electionEventId);
		args.add(Arguments.LOGGER);
		args.add(log);

		EVotingPrintLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.MISSING_PARAMETER.getNumber()), logMsg);
	}

	@Test
	public void testVCAToIdMissing() {

		List<String> args = new ArrayList<>();
		args.add(Arguments.FOLDER);
		args.add(printingDataFolder);
		args.add(Arguments.PATTERN);
		args.add(printingDataPattern);
		args.add(Arguments.DATA_CONFIG);
		args.add(dcPath);
		args.add(Arguments.OUTPUT);
		args.add(printFilePath);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.AB_CA_PATH);
		args.add(PLATFORM_ROOT_CA_PATH);
		args.add(Arguments.AB_CA_PATH);
		args.add(TENANT_CERTIFICATE_PATH);
		args.add(Arguments.CSR_PATH);
		args.add(csrPath);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(electionExportPath);
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(electionEventId);
		args.add(Arguments.LOGGER);
		args.add(log);

		EVotingPrintLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.MISSING_PARAMETER.getNumber()), logMsg);
	}

	@Test
	public void testDataConfigMissing() {

		List<String> args = new ArrayList<>();
		args.add(Arguments.FOLDER);
		args.add(printingDataFolder);
		args.add(Arguments.PATTERN);
		args.add(printingDataPattern);
		args.add(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		args.add(votingCardAliasToIdPath);
		args.add(Arguments.OUTPUT);
		args.add(printFilePath);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.AB_CA_PATH);
		args.add(PLATFORM_ROOT_CA_PATH);
		args.add(Arguments.AB_CA_PATH);
		args.add(TENANT_CERTIFICATE_PATH);
		args.add(Arguments.CSR_PATH);
		args.add(csrPath);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(electionExportPath);
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(electionEventId);
		args.add(Arguments.LOGGER);
		args.add(log);

		EVotingPrintLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.MISSING_PARAMETER.getNumber()), logMsg);
	}

	@Test
	public void testOutputMissing() {

		List<String> args = new ArrayList<>();
		args.add(Arguments.FOLDER);
		args.add(printingDataFolder);
		args.add(Arguments.PATTERN);
		args.add(printingDataPattern);
		args.add(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		args.add(votingCardAliasToIdPath);
		args.add(Arguments.DATA_CONFIG);
		args.add(dcPath);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.AB_CA_PATH);
		args.add(PLATFORM_ROOT_CA_PATH);
		args.add(Arguments.AB_CA_PATH);
		args.add(TENANT_CERTIFICATE_PATH);
		args.add(Arguments.CSR_PATH);
		args.add(csrPath);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(electionExportPath);
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(electionEventId);
		args.add(Arguments.LOGGER);
		args.add(log);

		EVotingPrintLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.MISSING_PARAMETER.getNumber()), logMsg);
	}

	@Test
	public void testPrivateKeyMissing() {

		List<String> args = new ArrayList<>();
		args.add(Arguments.FOLDER);
		args.add(printingDataFolder);
		args.add(Arguments.PATTERN);
		args.add(printingDataPattern);
		args.add(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		args.add(votingCardAliasToIdPath);
		args.add(Arguments.DATA_CONFIG);
		args.add(dcPath);
		args.add(Arguments.OUTPUT);
		args.add(printFilePath);
		args.add(Arguments.AB_CA_PATH);
		args.add(PLATFORM_ROOT_CA_PATH);
		args.add(Arguments.AB_CA_PATH);
		args.add(TENANT_CERTIFICATE_PATH);
		args.add(Arguments.CSR_PATH);
		args.add(csrPath);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(electionExportPath);
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(electionEventId);
		args.add(Arguments.LOGGER);
		args.add(log);

		EVotingPrintLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.MISSING_PARAMETER.getNumber()), logMsg);
	}

	@Test
	public void testCsrPathMissing() {

		List<String> args = new ArrayList<>();
		args.add(Arguments.FOLDER);
		args.add(printingDataFolder);
		args.add(Arguments.PATTERN);
		args.add(printingDataPattern);
		args.add(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		args.add(votingCardAliasToIdPath);
		args.add(Arguments.DATA_CONFIG);
		args.add(dcPath);
		args.add(Arguments.OUTPUT);
		args.add(printFilePath);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.AB_CA_PATH);
		args.add(PLATFORM_ROOT_CA_PATH);
		args.add(Arguments.AB_CA_PATH);
		args.add(TENANT_CERTIFICATE_PATH);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(electionExportPath);
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(electionEventId);
		args.add(Arguments.LOGGER);
		args.add(log);

		EVotingPrintLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.MISSING_PARAMETER.getNumber()), logMsg);
	}

	@Test
	public void testMoreParameters() {

		List<String> args = new ArrayList<>();
		args.add(Arguments.FOLDER);
		args.add(printingDataFolder);
		args.add(Arguments.PATTERN);
		args.add(printingDataPattern);
		args.add(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		args.add(votingCardAliasToIdPath);
		args.add(Arguments.DATA_CONFIG);
		args.add(dcPath);
		args.add(Arguments.OUTPUT);
		args.add(printFilePath);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.AB_CA_PATH);
		args.add(PLATFORM_ROOT_CA_PATH);
		args.add(Arguments.AB_CA_PATH);
		args.add(TENANT_CERTIFICATE_PATH);
		args.add(Arguments.CSR_PATH);
		args.add(csrPath);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(electionExportPath);
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(electionEventId);
		args.add(Arguments.LOGGER);
		args.add(log);
		args.add("-fo0lder");
		args.add(printingDataFolder);

		EVotingPrintLauncher.main(args.toArray(new String[args.size()]));

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.PARAMETER_NOT_VALID.getNumber()), logMsg);
	}

	@Test(expected = InvocationTargetException.class)
	public void argumentClassTest() throws NoSuchMethodException, IllegalAccessException, InstantiationException, InvocationTargetException {

		final Constructor<Arguments> constructor = Arguments.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		constructor.newInstance();
	}

}
