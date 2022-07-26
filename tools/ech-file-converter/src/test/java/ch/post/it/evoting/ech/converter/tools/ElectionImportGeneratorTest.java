/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.converter.tools;

import java.io.ByteArrayOutputStream;
import java.nio.file.Paths;

import org.apache.log4j.Appender;
import org.apache.log4j.Layout;
import org.apache.log4j.Logger;
import org.apache.log4j.PatternLayout;
import org.apache.log4j.WriterAppender;
import org.junit.Assert;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierP7;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class ElectionImportGeneratorTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes";

	Generator generator = new Generator();

	VerifierP7 verifierP7;

	ByteArrayOutputStream out;

	Logger errorLogger;

	Logger successLogger;

	@Before
	public void setUp() {

		verifierP7 = new VerifierP7();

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
	public void testGenerateElectionImportStandard() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportStandardMultiple() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_multiple/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_multiple/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_multiple/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_multiple/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportVariant() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportVariantMultiple() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_multiple/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_multiple/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_multiple/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_multiple/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportVariantNoTiebreak() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_no_tiebreak/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_no_tiebreak/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_no_tiebreak/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_no_tiebreak/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportVariantSeveralTiebreaks() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportMixedVote() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportExplicitBlank() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportImplicitBlank() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/implicit_blank/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/implicit_blank/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/implicit_blank/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "vote/implicit_blank/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportSeveralContests() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/several_contests/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/several_contests/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/several_contests/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "vote/several_contests/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportSeveralElections() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/several_elections/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/several_elections/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/several_elections/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "election/several_elections/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportOneElection() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportApparentment() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/apparentment/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/apparentment/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/apparentment/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "election/apparentment/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportInitialAccumulation() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportAccumulation() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/accumulation/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/accumulation/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/accumulation/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "election/accumulation/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals("ERROR: Error parsing date for voter 21732052", logMsg);
	}

	@Test
	public void testGenerateElectionImportWriteIn() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportAlliance() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertTrue(logMsg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportTwoElections() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String msg = out.toString();
		Assert.assertNotNull(msg);
		Assert.assertTrue(msg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportOnlyCandidate() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String msg = out.toString();
		Assert.assertNotNull(msg);
		Assert.assertTrue(msg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportIncumbent() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/incumbent/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/incumbent/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/incumbent/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "election/incumbent/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String msg = out.toString();
		Assert.assertNotNull(msg);
		Assert.assertTrue(msg.isEmpty());
	}

	@Test
	public void testGenerateElectionImportNonAdjacent() {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation_Non_Adjacent/input/configuration-anonymized.xml")
				.toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation_Non_Adjacent/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation_Non_Adjacent/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "election/incumbent/output/voting_card_alias.csv").toString();
		boolean verifySign = false;
		boolean sign = false;

		generator.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, null, null, null, verifySign, sign);

		String msg = out.toString();
		Assert.assertNotNull(msg);
		Assert.assertTrue(msg.isEmpty());
	}

	@Test
	@Ignore("need to generate test files")
	public void testGenerateElectionImportVerifyAndSign() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/configuration-anonymized.xml").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/output/AP_election_import.json").toString();
		String dataConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/output/dataConfig.json").toString();
		String csvPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/output/voting_card_alias.csv").toString();
		String caPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/trustedCA.pem").toString();
		String p12Path = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/c1.p12").toString();
		String password = "1234";
		boolean verifySign = true;
		boolean sign = true;

		generator
				.generateElectionImport(eVotingConfigPath, output, true, dataConfigPath, csvPath, p12Path, password.toCharArray(), caPath, verifySign,
						sign);

		verifierP7.verifyP7Signature(output, caPath);

		String msg = out.toString();
		Assert.assertNotNull(msg);
		Assert.assertTrue(msg.isEmpty());
	}

}
