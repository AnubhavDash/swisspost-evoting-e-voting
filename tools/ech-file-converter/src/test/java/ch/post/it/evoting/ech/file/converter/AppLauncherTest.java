/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.file.converter;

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
import org.junit.BeforeClass;
import org.junit.Test;

import ch.post.it.evoting.ech.file.converter.constants.Actions;
import ch.post.it.evoting.ech.file.converter.constants.Arguments;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierMetadata;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierP7;

/**
 * Junit test for AppLauncher
 */
public class AppLauncherTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes";

	static final String ELECTION_EVENT_ID = "0a1e2fba4cc54e3e96afad8cf26c4959";

	static final String VOTING_CARD_SET_ID = "74a4e530b24f4086b099d153321cf1b3";

	static VerifierMetadata verifierMd;

	static VerifierP7 verifierP7;

	static String electionExportPath;

	static String caPath;

	static String platformPath;

	static String tenantPath;

	static String csrPath;

	static List<String> chainPath;

	static String privateKey;

	ByteArrayOutputStream out;

	Logger errorLogger;

	Logger successLogger;

	@BeforeClass
	public static void initialize() throws IOException {

		verifierMd = new VerifierMetadata();
		verifierP7 = new VerifierP7();

		electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "input/elections_config.json").toString();
		caPath = Paths.get(TARGET_RESOURCES_PATH, "input/trustedCA.pem").toString();
		csrPath = Paths.get(TARGET_RESOURCES_PATH, "input/csr").toString();
		platformPath = Paths.get(TARGET_RESOURCES_PATH, "input/platformRootCA.pem").toString();
		tenantPath = Paths.get(TARGET_RESOURCES_PATH, "input/tenant_100.pem").toString();
		chainPath = new ArrayList<>();
		chainPath.add(tenantPath);
		chainPath.add(platformPath);

		privateKey = new String(Files.readAllBytes(Paths.get(TARGET_RESOURCES_PATH, "input/csr/privateKey.pem")), StandardCharsets.UTF_8);
	}

	@Before
	public void setUp() throws IOException {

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

		AppLauncher.main(args.toArray(new String[args.size()]));
	}

	@Test
	public void testVoteEACode() throws BaseException {

		List<String> args = new ArrayList<>();
		args.add(Arguments.ACTION);
		args.add(Actions.VOTING_CARD_ALIAS_EA_CODE);
		args.add(Arguments.VOTING_CARD_ALIAS_IN);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "output/voting_card_alias.csv").toString());
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/elections_config.json").toString());
		args.add(Arguments.FOLDER);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/printing").toString());
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.INTEGRATION_CA_PATH);
		args.add(caPath);

		AppLauncher.main(args.toArray(new String[args.size()]));

		String aliasesPath = Paths.get(TARGET_RESOURCES_PATH, "input/printing", VOTING_CARD_SET_ID, "aliases.csv").toString();
		verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, ELECTION_EVENT_ID, chainPath, aliasesPath);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testElectionEvent2Id() throws BaseException {

		String electionEventAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "output/election_event_alias_to_id.csv").toString();

		List<String> args = new ArrayList<>();
		args.add(Arguments.ACTION);
		args.add(Actions.ELECTION_EVENT_ALIAS_TO_ID);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/elections_config.json").toString());
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.OUTPUT);
		args.add(electionEventAliasToIdPath);

		AppLauncher.main(args.toArray(new String[args.size()]));

		verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, ELECTION_EVENT_ID, chainPath, electionEventAliasToIdPath);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testUpdateDataConfig() throws BaseException {

		String dataConfigUpdatedPath = Paths.get(TARGET_RESOURCES_PATH, "output/dataConfig_updated.json").toString();

		List<String> args = new ArrayList<>();
		args.add(Arguments.ACTION);
		args.add(Actions.DATA_CONFIG_PN);
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/elections_config.json").toString());
		args.add(Arguments.DATA_CONFIG);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "output/dataConfig.json").toString());
		args.add(Arguments.OUTPUT);
		args.add(dataConfigUpdatedPath);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.INTEGRATION_CA_PATH);
		args.add(caPath);

		AppLauncher.main(args.toArray(new String[args.size()]));

		verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, ELECTION_EVENT_ID, chainPath, dataConfigUpdatedPath);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testVCA2Id() throws BaseException {

		String votingCardAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "output/voting_card_alias_to_id.csv").toString();

		List<String> args = new ArrayList<>();
		args.add(Arguments.ACTION);
		args.add(Actions.VOTING_CARD_ALIAS_TO_ID);
		args.add(Arguments.VOTING_CARD_ALIAS_IN);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "output/voting_card_alias.csv").toString());
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/elections_config.json").toString());
		args.add(Arguments.FOLDER);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/printing").toString());
		args.add(Arguments.PATTERN);
		args.add("printingData");
		args.add(Arguments.OUTPUT);
		args.add(votingCardAliasToIdPath);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.INTEGRATION_CA_PATH);
		args.add(caPath);

		AppLauncher.main(args.toArray(new String[args.size()]));

		verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, ELECTION_EVENT_ID, chainPath, votingCardAliasToIdPath);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testSVV() throws BaseException {

		String svvPath = Paths.get(TARGET_RESOURCES_PATH, "output/svv.csv").toString();

		List<String> args = new ArrayList<>();
		args.add(Arguments.ACTION);
		args.add(Actions.SVV);
		args.add(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/voting_card_alias_to_id_Test_one_election_EA_4.csv").toString());
		args.add(Arguments.FOLDER);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/ballots").toString());
		args.add(Arguments.FILENAME);
		args.add("successfulVotes.csv");
		args.add(Arguments.OUTPUT);
		args.add(svvPath);
		args.add(Arguments.CSR_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/csr").toString());
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/elections_config.json").toString());
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(ELECTION_EVENT_ID);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.BALLOT_BOX_FILENAME);
		args.add("ballotBox.json");
		args.add(Arguments.ELECTION_INFORMATION_CONTENT_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/electionInformationContents.json").toString());
		args.add(Arguments.AB_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/tenant_100.pem").toString());
		args.add(Arguments.AB_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/platformRootCA.pem").toString());

		AppLauncher.main(args.toArray(new String[args.size()]));

		verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, ELECTION_EVENT_ID, chainPath, svvPath);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testSIV() throws BaseException {

		String sivPath = Paths.get(TARGET_RESOURCES_PATH, "output/siv.csv").toString();

		List<String> args = new ArrayList<>();
		args.add(Arguments.ACTION);
		args.add(Actions.SIV);
		args.add(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/voting_card_alias_to_id_Test_one_election_EA_4.csv").toString());
		args.add(Arguments.FOLDER);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/ballots").toString());
		args.add(Arguments.FILENAME);
		args.add("failedVotes.csv");
		args.add(Arguments.OUTPUT);
		args.add(sivPath);
		args.add(Arguments.CSR_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/csr").toString());
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/elections_config.json").toString());
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(ELECTION_EVENT_ID);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.BALLOT_BOX_FILENAME);
		args.add("ballotBox.json");
		args.add(Arguments.ELECTION_INFORMATION_CONTENT_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/electionInformationContents.json").toString());
		args.add(Arguments.AB_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/tenant_100.pem").toString());
		args.add(Arguments.AB_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/platformRootCA.pem").toString());

		AppLauncher.main(args.toArray(new String[args.size()]));

		verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, ELECTION_EVENT_ID, chainPath, sivPath);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testSDF() throws BaseException {

		String evotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "output/evoting-decrypt.xml").toString();

		List<String> args = new ArrayList<>();
		args.add(Arguments.ACTION);
		args.add(Actions.SDF);
		args.add(Arguments.FOLDER);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/ballots").toString());
		args.add(Arguments.FILENAME);
		args.add("decompressedVotes.csv");
		args.add(Arguments.DATA_CONFIG);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "output/dataConfig_primes.json").toString());
		args.add(Arguments.OUTPUT);
		args.add(evotingDecryptPath);
		args.add(Arguments.CSR_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/csr").toString());
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/elections_config.json").toString());
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(ELECTION_EVENT_ID);
		args.add(Arguments.AB_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/tenant_100.pem").toString());
		args.add(Arguments.AB_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/platformRootCA.pem").toString());
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);

		AppLauncher.main(args.toArray(new String[args.size()]));

		verifierP7.verifyP7Signature(evotingDecryptPath, platformPath);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testSIVdecryption() throws BaseException {

		String sivDecryptionPath = Paths.get(TARGET_RESOURCES_PATH, "output/siv_decryption.csv").toString();

		List<String> args = new ArrayList<>();
		args.add(Arguments.ACTION);
		args.add(Actions.SIV_FROM_DECRYPTION);
		args.add(Arguments.FOLDER);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/ballots").toString());
		args.add(Arguments.PATTERN);
		args.add("auditableVotes");
		args.add(Arguments.OUTPUT);
		args.add(sivDecryptionPath);
		args.add(Arguments.CSR_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/csr").toString());
		args.add(Arguments.ELECTION_EXPORT_IN);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/elections_config.json").toString());
		args.add(Arguments.ELECTION_EVENT_ID);
		args.add(ELECTION_EVENT_ID);
		args.add(Arguments.PRIVATE_KEY);
		args.add(privateKey);
		args.add(Arguments.AB_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/tenant_100.pem").toString());
		args.add(Arguments.AB_CA_PATH);
		args.add(Paths.get(TARGET_RESOURCES_PATH, "input/platformRootCA.pem").toString());

		AppLauncher.main(args.toArray(new String[args.size()]));

		verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, ELECTION_EVENT_ID, chainPath, sivDecryptionPath);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

}
