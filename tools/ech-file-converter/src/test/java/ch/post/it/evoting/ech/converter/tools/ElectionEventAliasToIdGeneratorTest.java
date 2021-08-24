/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.converter.tools;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.apache.log4j.Appender;
import org.apache.log4j.Layout;
import org.apache.log4j.Logger;
import org.apache.log4j.PatternLayout;
import org.apache.log4j.WriterAppender;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import ch.post.it.evoting.tools.commons.exception.ErrorCode;

public class ElectionEventAliasToIdGeneratorTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes";

	Generator generator = new Generator();

	ByteArrayOutputStream out;

	Logger errorLogger;

	Logger successLogger;

	String privateKey;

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

		privateKey = new String(Files.readAllBytes(Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/csr/privateKey.pem")),
				StandardCharsets.UTF_8);
	}

	@Test
	public void testGenerateElectionEventAliasToIdStandard() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/input/elections_config.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/output/election_event_alias_to_id.csv").toString();
		boolean sign = false;

		generator.generateElectionEventAliasToId(electionExport, output, privateKey, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateElectionEventAliasToIdVariant() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/input/elections_config.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/output/election_event_alias_to_id.csv").toString();
		boolean sign = false;

		generator.generateElectionEventAliasToId(electionExport, output, privateKey, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateElectionEventAliasToIdVariantSeveralTiebreaks() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/input/elections_config.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/output/election_event_alias_to_id.csv").toString();
		boolean sign = false;

		generator.generateElectionEventAliasToId(electionExport, output, privateKey, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateElectionEventAliasToIdMixedVote() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/input/elections_config.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/output/election_event_alias_to_id.csv").toString();
		boolean sign = false;

		generator.generateElectionEventAliasToId(electionExport, output, privateKey, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateElectionEventAliasToIdExplicitBlank() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/input/elections_config.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/output/election_event_alias_to_id.csv").toString();
		boolean sign = false;

		generator.generateElectionEventAliasToId(electionExport, output, privateKey, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testGenerateElectionEventAliasToIdOneElection() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/input/elections_config.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/output/election_event_alias_to_id.csv").toString();
		boolean sign = false;

		generator.generateElectionEventAliasToId(electionExport, output, privateKey, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateElectionEventAliasToIdInitialAccumulation() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/input/elections_config.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/output/election_event_alias_to_id.csv").toString();
		boolean sign = false;

		generator.generateElectionEventAliasToId(electionExport, output, privateKey, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateElectionEventAliasToIdWriteIns() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/input/elections_config.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/output/election_event_alias_to_id.csv").toString();
		boolean sign = false;

		generator.generateElectionEventAliasToId(electionExport, output, privateKey, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateElectionEventAliasToIdAlliance() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/input/elections_config.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/output/election_event_alias_to_id.csv").toString();
		boolean sign = false;

		generator.generateElectionEventAliasToId(electionExport, output, privateKey, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateElectionEventAliasToIdTwoElections() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/input/elections_config.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/output/election_event_alias_to_id.csv").toString();
		boolean sign = false;

		generator.generateElectionEventAliasToId(electionExport, output, privateKey, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}

	@Test
	public void testGenerateElectionEventAliasToIdOnlyCandidates() {

		String electionExport = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/input/elections_config.json").toString();
		String output = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/output/election_event_alias_to_id.csv").toString();
		boolean sign = false;

		generator.generateElectionEventAliasToId(electionExport, output, privateKey, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);

	}
}
