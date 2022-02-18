/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.converter.tools;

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
import org.junit.Test;

import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierMetadata;

public class SivFromDecryptGeneratorTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes";

	static final String ELECTION_EVENT_ID = "0a1e2fba4cc54e3e96afad8cf26c4959";

	Generator generator = new Generator();

	VerifierMetadata verifierMd;

	ByteArrayOutputStream out;

	Logger errorLogger;

	Logger successLogger;

	String csrPath = "";

	String electionExportPath = "";

	String privateKey;

	@Before
	public void setUp() throws IOException {

		verifierMd = new VerifierMetadata();

		out = new ByteArrayOutputStream();
		Layout layout = new PatternLayout("%m");
		System.setProperty("logPath", "logs/test");
		errorLogger = Logger.getLogger("ERROR_LOGGER");
		successLogger = Logger.getLogger("STD_LOGGER");
		Appender appender = new WriterAppender(layout, out);
		errorLogger.addAppender(appender);
		successLogger.addAppender(appender);

		privateKey = new String(Files.readAllBytes(Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/csr/privateKey.pem")),
				StandardCharsets.UTF_8);
	}

	@Test
	public void testGenerateSIVFromDecryptionStdSingle() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/input/ballots").toString();
		String pattern = "auditableVotes";
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/output/siv_decryption.csv").toString();

		boolean verifySign = false;
		boolean sign = false;

		generator.generateSIVFromDecryption(folder, pattern, output, privateKey, csrPath, electionExportPath, ELECTION_EVENT_ID, null, verifySign,
				sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateSIVFromDecryptionVariant() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/input/ballots").toString();
		String pattern = "auditableVotes";
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/output/siv_decryption.csv").toString();

		boolean verifySign = false;
		boolean sign = false;

		generator.generateSIVFromDecryption(folder, pattern, output, privateKey, csrPath, electionExportPath, ELECTION_EVENT_ID, null, verifySign,
				sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateSIVFromDecryptionVariantSeveralTiebreaks() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/input/ballots").toString();
		String pattern = "auditableVotes";
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/output/siv_decryption.csv").toString();

		boolean verifySign = false;
		boolean sign = false;

		generator.generateSIVFromDecryption(folder, pattern, output, privateKey, csrPath, electionExportPath, ELECTION_EVENT_ID, null, verifySign,
				sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateSIVFromDecryptionMixedVote() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/input/ballots").toString();
		String pattern = "auditableVotes";
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/output/siv_decryption.csv").toString();

		boolean verifySign = false;
		boolean sign = false;

		generator.generateSIVFromDecryption(folder, pattern, output, privateKey, csrPath, electionExportPath, ELECTION_EVENT_ID, null, verifySign,
				sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateSIVFromDecryptionExplicitBlank() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/input/ballots").toString();
		String pattern = "auditableVotes";
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/output/siv_decryption.csv").toString();

		boolean verifySign = false;
		boolean sign = false;

		generator.generateSIVFromDecryption(folder, pattern, output, privateKey, csrPath, electionExportPath, ELECTION_EVENT_ID, null, verifySign,
				sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateSIVFromDecryptionOneElection() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/input/ballots").toString();
		String pattern = "auditableVotes";
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/output/siv_decryption.csv").toString();

		boolean verifySign = false;
		boolean sign = false;

		generator.generateSIVFromDecryption(folder, pattern, output, privateKey, csrPath, electionExportPath, ELECTION_EVENT_ID, null, verifySign,
				sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateSIVFromDecryptionInitialAccumulation() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/input/ballots").toString();
		String pattern = "auditableVotes";
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/output/siv_decryption.csv").toString();

		boolean verifySign = false;
		boolean sign = false;

		generator.generateSIVFromDecryption(folder, pattern, output, privateKey, csrPath, electionExportPath, ELECTION_EVENT_ID, null, verifySign,
				sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateSIVFromDecryptionWriteIns() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/input/ballots").toString();
		String pattern = "auditableVotes";
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/output/siv_decryption.csv").toString();

		boolean verifySign = false;
		boolean sign = false;

		generator.generateSIVFromDecryption(folder, pattern, output, privateKey, csrPath, electionExportPath, ELECTION_EVENT_ID, null, verifySign,
				sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateSIVFromDecryptionAlliance() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/input/ballots").toString();
		String pattern = "auditableVotes";
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/output/siv_decryption.csv").toString();

		boolean verifySign = false;
		boolean sign = false;

		generator.generateSIVFromDecryption(folder, pattern, output, privateKey, csrPath, electionExportPath, ELECTION_EVENT_ID, null, verifySign,
				sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateSIVFromDecryptionTwoElections() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/input/ballots").toString();
		String pattern = "auditableVotes";
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/output/siv_decryption.csv").toString();

		boolean verifySign = false;
		boolean sign = false;

		generator.generateSIVFromDecryption(folder, pattern, output, privateKey, csrPath, electionExportPath, ELECTION_EVENT_ID, null, verifySign,
				sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateSIVFromDecryptionOnlyCandidates() throws BaseException {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/input/ballots").toString();
		String pattern = "auditableVotes";
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/output/siv_decryption.csv").toString();
		electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/elections_config.json").toString();
		csrPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/csr").toString();
		String platformPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/platformRootCA.pem").toString();
		String tenantPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/tenant_100.pem").toString();
		List<String> chainPath = new ArrayList<>();
		chainPath.add(tenantPath);
		chainPath.add(platformPath);

		boolean verifySign = true;
		boolean sign = true;

		generator
				.generateSIVFromDecryption(folder, pattern, output, privateKey, csrPath, electionExportPath, ELECTION_EVENT_ID, chainPath, verifySign,
						sign);

		verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, ELECTION_EVENT_ID, chainPath, output);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}
}
