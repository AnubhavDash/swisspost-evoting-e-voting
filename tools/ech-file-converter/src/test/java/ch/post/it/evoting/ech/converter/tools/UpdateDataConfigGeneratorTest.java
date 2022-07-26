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
import ch.post.it.evoting.tools.commons.utils.signature.VerifierMetadata;

public class UpdateDataConfigGeneratorTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes";

	static final String ELECTION_EVENT_ID = "a5a9240067184e33b2a4dde4bea1fa60";

	Generator generator = new Generator();

	VerifierMetadata verifierMd;

	ByteArrayOutputStream out;

	Logger errorLogger;

	Logger successLogger;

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
	public void testUpdateDataConfigWithPrimeNumbersStdSingle() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/input/elections_config.json").toString();
		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/output/dataConfig.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/output/dataConfig_updated.json").toString();
		boolean verifySign = false;
		boolean sign = true;

		generator.updateDataConfigWithPrimeNumbers(dataConfig, electionExport, output, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testUpdateDataConfigWithPrimeNumbersVariant() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/input/elections_config.json").toString();
		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/output/dataConfig.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/output/dataConfig_updated.json").toString();
		boolean verifySign = false;
		boolean sign = true;

		generator.updateDataConfigWithPrimeNumbers(dataConfig, electionExport, output, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testUpdateDataConfigWithPrimeNumbersVariantSeveralTiebreaks() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/input/elections_config.json").toString();
		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/output/dataConfig.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/output/dataConfig_updated.json").toString();
		boolean verifySign = false;
		boolean sign = true;

		generator.updateDataConfigWithPrimeNumbers(dataConfig, electionExport, output, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testUpdateDataConfigWithPrimeNumbersMixedVote() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/input/elections_config.json").toString();
		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/output/dataConfig.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/output/dataConfig_updated.json").toString();
		boolean verifySign = false;
		boolean sign = true;

		generator.updateDataConfigWithPrimeNumbers(dataConfig, electionExport, output, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testUpdateDataConfigWithPrimeNumbersExplicitBlank() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/input/elections_config.json").toString();
		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/output/dataConfig.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/output/dataConfig_updated.json").toString();
		boolean verifySign = false;
		boolean sign = true;

		generator.updateDataConfigWithPrimeNumbers(dataConfig, electionExport, output, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testUpdateDataConfigWithPrimeNumbersOneElection() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/input/elections_config.json").toString();
		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/output/dataConfig.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/output/dataConfig_updated.json").toString();
		boolean verifySign = false;
		boolean sign = true;

		generator.updateDataConfigWithPrimeNumbers(dataConfig, electionExport, output, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testUpdateDataConfigWithPrimeNumbersInitialAccumulation() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/input/elections_config.json").toString();
		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/output/dataConfig.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/output/dataConfig_updated.json").toString();
		boolean verifySign = false;
		boolean sign = true;

		generator.updateDataConfigWithPrimeNumbers(dataConfig, electionExport, output, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testUpdateDataConfigWithPrimeNumbersWriteIns() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/input/elections_config.json").toString();
		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/output/dataConfig.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/output/dataConfig_updated.json").toString();
		boolean verifySign = false;
		boolean sign = true;

		generator.updateDataConfigWithPrimeNumbers(dataConfig, electionExport, output, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testUpdateDataConfigWithPrimeNumbersAlliance() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/input/elections_config.json").toString();
		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/output/dataConfig.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/output/dataConfig_updated.json").toString();
		boolean verifySign = false;
		boolean sign = true;

		generator.updateDataConfigWithPrimeNumbers(dataConfig, electionExport, output, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testUpdateDataConfigWithPrimeNumbersTwoElections() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/input/elections_config.json").toString();
		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/output/dataConfig.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/output/dataConfig_updated.json").toString();
		boolean verifySign = false;
		boolean sign = true;

		generator.updateDataConfigWithPrimeNumbers(dataConfig, electionExport, output, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testUpdateDataConfigWithPrimeNumbersOnlyCandidates() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/input/elections_config.json").toString();
		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/output/dataConfig.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/output/dataConfig_updated.json").toString();
		boolean verifySign = false;
		boolean sign = true;

		generator.updateDataConfigWithPrimeNumbers(dataConfig, electionExport, output, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	@Ignore("need to generate test files")
	public void testUpdateDataConfigWithPrimeNumbersVerifySign() throws BaseException {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/elections_config.json").toString();
		String dataConfig = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/output/dataConfig.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/output/dataConfig_updated.json").toString();
		String caPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/trustedCA.pem").toString();

		boolean verifySign = true;
		boolean sign = true;

		generator.updateDataConfigWithPrimeNumbers(dataConfig, electionExport, output, privateKey, caPath, verifySign, sign);

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/elections_config.json").toString();
		String csrPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/csr").toString();
		String platformPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/platformRootCA.pem").toString();
		String tenantPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/tenant_100.pem").toString();
		List<String> chainPath = new ArrayList<>();
		chainPath.add(tenantPath);
		chainPath.add(platformPath);
		verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, ELECTION_EVENT_ID, chainPath, output);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

}
