/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.output.tools;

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

import ch.post.it.evoting.ech.results.counter.model.dto.ResultCounter;
import ch.post.it.evoting.ech.results.counter.tools.Counter;
import ch.post.it.evoting.ech.results.counter.tools.Reader;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.integration.sdf.Results;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierP7;

public class GeneratorTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes/results-output";

	static final String LOG_PATH = TARGET_RESOURCES_PATH + "/log.txt";

	static final String ELECTION_EVENT_ID = "0a1e2fba4cc54e3e96afad8cf26c4959";

	Generator generator = new Generator();

	String privateKey;

	VerifierP7 verifierP7;

	ByteArrayOutputStream out;

	Logger errorLogger;

	Logger successLogger;

	@Before
	public void setUp() throws IOException {

		System.setProperty("logPath", "logs/test.log");

		privateKey = new String(Files.readAllBytes(Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/csr/privateKey.pem")),
				StandardCharsets.UTF_8);

		verifierP7 = new VerifierP7();

		out = new ByteArrayOutputStream();
		Layout layout = new PatternLayout("%m");
		System.setProperty("logPath", LOG_PATH);
		errorLogger = Logger.getLogger("ERROR_LOGGER");
		successLogger = Logger.getLogger("STD_LOGGER");
		Appender appender = new WriterAppender(layout, out);
		errorLogger.addAppender(appender);
		successLogger.addAppender(appender);
	}

	@Test
	public void testVote() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/configuration_vote.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "vote/evoting-decrypt.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "vote/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testNoBallotDescription() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/no_ballotDescription/configuration_vote.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "vote/no_ballotDescription/evoting-decrypt.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "vote/no_ballotDescription/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testVoteNoTiebreak() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/no_tiebreak/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "vote/no_tiebreak/evoting-decrypt.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "vote/no_tiebreak/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testVoteTwoBBSameCC() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/two_bb_same_cc/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "vote/two_bb_same_cc/evoting-decrypt.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "vote/two_bb_same_cc/ech-0110.xml").toString();

		Reader reader = new Reader();
		boolean verifySign = false;

		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testVoteNoVotes() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/no_votes/configuration_vote.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "vote/no_votes/sdf_vote.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "vote/no_votes/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testVoteDoiThree() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/One_doi_three_contests/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "vote/One_doi_three_contests/evoting-decrypt_test_several_votes.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "vote/One_doi_three_contests/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	/*
	 * Two changed votes with accumulation.
	 */
	@Test
	public void testMajoralElection() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/majoral/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/majoral/evoting-decrypt_TC08_test_initial_accumulation_EA_2.xml")
				.toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "election/majoral/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testProportionalElectionNoVote() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/proportional/no_vote/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/proportional/no_vote/evoting-decrypt_no_vote_proportional.xml")
				.toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "election/proportional/no_vote/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	/*
	 * Counting circle FR-MU-9999 -> unchanged ballot Counting circle FR-MU-2309
	 * -> changed ballot Counting circle FR-MU-2226 -> changed ballot with
	 * additional votes Counting circle FR-MU-2148 -> blank vote
	 */
	@Test
	public void testProportionalElectionMixedVotes() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH,
				"election/proportional/unchangedBallot_changedBallot_changedWithAdditional_blank/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH,
				"election/proportional/unchangedBallot_changedBallot_changedWithAdditional_blank/evoting-decrypt_mixed_votes_proportional.xml")
				.toString();
		String ech0110Path = Paths
				.get(TARGET_RESOURCES_PATH, "election/proportional/unchangedBallot_changedBallot_changedWithAdditional_blank/ech-0110.xml")
				.toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	/*
	 * Three votes with writeIns
	 */
	@Test
	public void testWriteInsElection() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/eVoting_decrypt_Test_writeIn_election_EA_5000voters.xml")
				.toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testAccumulationElection() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/accumulation/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/accumulation/evoting-decrypt_TC07_test_accumulation_EA.xml")
				.toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "election/accumulation/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	/*
	 * Counting circle FR-MU-2309 -> changed ballot, a candidate eliminated.
	 * Counting circle FR-MU-9999 -> unchanged ballot
	 */
	@Test
	public void testInitialAccumulationElection() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/eVoting-decrypt.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testAllianceElection() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/evoting-decrypt_TC10_alliance_EA.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testCandidateNotInList() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/candidateNotInList/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/candidateNotInList/evoting-decrypt_cand_not_list.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "election/candidateNotInList/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testOnlyCandidates() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidates/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidates/eVoting-decrypt.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidates/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testTwoElections() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/eVoting-decrypt.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testEmptyBallotBox() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/emptyBallotBox/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/emptyBallotBox/evoting-decrypt.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "election/emptyBallotBox/ech-0110.xml").toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = false;
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, null, null, null, null, null, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void testSignFile() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/evoting-decrypt.xml").toString();
		String ech0110Path = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/output/ech-0110.xml").toString();
		String integrationCaPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/trustedCA.pem").toString();
		String platformPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/platformRootCA.pem").toString();
		boolean verifySign = true;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, integrationCaPath, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, integrationCaPath, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		boolean sign = true;
		String csrPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/csr").toString();

		String tenantPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/tenant_100.pem").toString();
		List<String> chainPath = new ArrayList<>();
		chainPath.add(tenantPath);
		chainPath.add(platformPath);
		String electionConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/elections_config.json").toString();
		generator.generateEch110(eVotingConfig, ech0110Path, resultCounter, privateKey, chainPath, csrPath, electionConfigPath, ELECTION_EVENT_ID,
				sign);

		verifierP7.verifyP7Signature(ech0110Path, platformPath);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}
}
