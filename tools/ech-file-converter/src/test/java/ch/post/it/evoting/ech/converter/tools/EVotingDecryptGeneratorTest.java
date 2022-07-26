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
import org.junit.Ignore;
import org.junit.Test;

import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierP7;

public class EVotingDecryptGeneratorTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes";

	static final String ELECTION_EVENT_ID = "0a1e2fba4cc54e3e96afad8cf26c4959";

	Generator generator = new Generator();

	VerifierP7 verifierP7;

	ByteArrayOutputStream out;

	Logger errorLogger;

	Logger successLogger;

	String csrPath = "";

	String electionExportPath = "";

	String privateKey;

	@Before
	public void setUp() throws IOException {

		verifierP7 = new VerifierP7();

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
	public void testGenerateEVotingDecryptStdSingle() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/input/ballots").toString();
		String filename = "decryptedBallots.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/output/dataConfig_primes.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/output/sdf.xml").toString();

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, null, csrPath, electionExportPath, ELECTION_EVENT_ID, false, false);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateEVotingDecryptVariant() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/input/ballots").toString();
		String filename = "decryptedBallots.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/output/dataConfig_primes.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/output/sdf.xml").toString();

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, null, csrPath, electionExportPath, ELECTION_EVENT_ID, false, false);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateEVotingDecryptVariantSeveralTiebreaks() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/input/ballots").toString();
		String filename = "decryptedBallots.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/output/dataConfig_primes.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/output/sdf.xml").toString();

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, null, csrPath, electionExportPath, ELECTION_EVENT_ID, false, false);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateEVotingDecryptMixedVote() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/input/ballots").toString();
		String filename = "decryptedBallots.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/output/dataConfig_primes.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/output/sdf.xml").toString();

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, null, csrPath, electionExportPath, ELECTION_EVENT_ID, false, false);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateEVotingDecryptExplicitBlank() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/input/ballots").toString();
		String filename = "decryptedBallots.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/output/dataConfig_primes.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/output/sdf.xml").toString();

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, null, csrPath, electionExportPath, ELECTION_EVENT_ID, false, false);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateEVotingDecryptOneElection() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/input/ballots").toString();
		String filename = "decryptedBallots.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/output/dataConfig_primes.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/output/sdf.xml").toString();

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, null, csrPath, electionExportPath, ELECTION_EVENT_ID, false, false);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateEVotingDecryptInitialAccumulation() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/input/ballots").toString();
		String filename = "decryptedBallots.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/output/dataConfig_primes.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/output/sdf.xml").toString();

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, null, csrPath, electionExportPath, ELECTION_EVENT_ID, false, false);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateEVotingDecryptWriteIns() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/input/ballots").toString();
		String filename = "decryptedBallots.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/output/dataConfig_primes.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/output/sdf.xml").toString();

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, null, csrPath, electionExportPath, ELECTION_EVENT_ID, false, false);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateEVotingDecryptAlliance() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/input/ballots").toString();
		String filename = "decryptedBallots.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/output/dataConfig_primes.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/output/sdf.xml").toString();

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, null, csrPath, electionExportPath, ELECTION_EVENT_ID, false, false);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateEVotingDecryptTwoElections() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/input/ballots").toString();
		String filename = "decryptedBallots.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/output/dataConfig_primes.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/output/sdf.xml").toString();

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, null, csrPath, electionExportPath, ELECTION_EVENT_ID, false, false);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateEVotingDecryptWriteInsCharacters() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/writeInsChar/input/ballots").toString();
		String filename = "decryptedBallots.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/writeInsChar/output/dataConfig_TC28.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/writeInsChar/output/sdf.xml").toString();

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, null, csrPath, electionExportPath, ELECTION_EVENT_ID, false, false);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateEVotingDecryptOnlyCandidates() {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/input/ballots").toString();
		String filename = "decryptedBallots.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/output/dataConfig_primes.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/output/sdf.xml").toString();

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, null, csrPath, electionExportPath, ELECTION_EVENT_ID, false, false);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	@Ignore("need to generate test files")
	public void testGenerateEVotingDecryptSignFile() throws BaseException {

		String folder = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/ballots").toString();
		String filename = "decompressedVotes.csv";

		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/output/dataConfig_primes.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/output/eVoting-decrypt.xml").toString();

		csrPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/csr").toString();

		electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/elections_config.json").toString();

		String platformPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/platformRootCA.pem").toString();
		String tenantPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/tenant_100.pem").toString();
		List<String> chainPath = new ArrayList<>();
		chainPath.add(tenantPath);
		chainPath.add(platformPath);

		boolean verifySign = true;
		boolean sign = true;

		generator.generateSDF(folder, filename, dataConfig, output, privateKey, chainPath, csrPath, electionExportPath, ELECTION_EVENT_ID, verifySign,
				sign);

		verifierP7.verifyP7Signature(output, platformPath);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}
}
