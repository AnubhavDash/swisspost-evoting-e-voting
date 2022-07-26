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

public class VotingCardAliasEaCodeGeneratorTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes";

	static final String ELECTION_EVENT_ID = "0a1e2fba4cc54e3e96afad8cf26c4959";

	static final String VOTING_CARD_SET_ID = "74a4e530b24f4086b099d153321cf1b3";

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
	public void tesGenerateVotingCardAliasEaCodeStdVote() {

		String printingDataVoteFolder = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/input/printing").toString();

		String votingCardAliasPath = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/output/voting_card_alias.csv").toString();

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/input/elections_config.json").toString();

		boolean verifySign = false;
		boolean sign = true;

		generator.generateVotingCardAliasEaCode(printingDataVoteFolder, votingCardAliasPath, electionExportPath, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void tesGenerateVotingCardAliasEaCodeVariant() {

		String printingDataVoteFolder = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/input/printing").toString();

		String votingCardAliasPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/output/voting_card_alias.csv").toString();

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/input/elections_config.json").toString();

		boolean verifySign = false;
		boolean sign = true;

		generator.generateVotingCardAliasEaCode(printingDataVoteFolder, votingCardAliasPath, electionExportPath, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void tesGenerateVotingCardAliasEaCodeVariantSeveralTiebreaks() {

		String printingDataVoteFolder = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/input/printing").toString();

		String votingCardAliasPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/output/voting_card_alias.csv").toString();

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/input/elections_config.json").toString();

		boolean verifySign = false;
		boolean sign = true;

		generator.generateVotingCardAliasEaCode(printingDataVoteFolder, votingCardAliasPath, electionExportPath, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void tesGenerateVotingCardAliasEaCodeMixedVote() {

		String printingDataVoteFolder = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/input/printing").toString();

		String votingCardAliasPath = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/output/voting_card_alias.csv").toString();

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/input/elections_config.json").toString();

		boolean verifySign = false;
		boolean sign = true;

		generator.generateVotingCardAliasEaCode(printingDataVoteFolder, votingCardAliasPath, electionExportPath, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void tesGenerateVotingCardAliasEaCodeExplicitBlank() {

		String printingDataVoteFolder = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/input/printing").toString();

		String votingCardAliasPath = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/output/voting_card_alias.csv").toString();

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/input/elections_config.json").toString();

		boolean verifySign = false;
		boolean sign = true;

		generator.generateVotingCardAliasEaCode(printingDataVoteFolder, votingCardAliasPath, electionExportPath, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void tesGenerateVotingCardAliasEaCodeOneElection() {

		String printingDataVoteFolder = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/input/printing").toString();

		String votingCardAliasPath = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/output/voting_card_alias.csv").toString();

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/input/elections_config.json").toString();

		boolean verifySign = false;
		boolean sign = true;

		generator.generateVotingCardAliasEaCode(printingDataVoteFolder, votingCardAliasPath, electionExportPath, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void tesGenerateVotingCardAliasEaCodeInitialAccumulation() {

		String printingDataVoteFolder = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/input/printing").toString();

		String votingCardAliasPath = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/output/voting_card_alias.csv").toString();

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/input/elections_config.json").toString();

		boolean verifySign = false;
		boolean sign = true;

		generator.generateVotingCardAliasEaCode(printingDataVoteFolder, votingCardAliasPath, electionExportPath, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void tesGenerateVotingCardAliasEaCodeWriteIns() {

		String printingDataVoteFolder = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/input/printing").toString();

		String votingCardAliasPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/output/voting_card_alias.csv").toString();

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/input/elections_config.json").toString();

		boolean verifySign = false;
		boolean sign = true;

		generator.generateVotingCardAliasEaCode(printingDataVoteFolder, votingCardAliasPath, electionExportPath, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void tesGenerateVotingCardAliasEaCodeAlliance() {

		String printingDataVoteFolder = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/input/printing").toString();

		String votingCardAliasPath = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/output/voting_card_alias.csv").toString();

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/input/elections_config.json").toString();

		boolean verifySign = false;
		boolean sign = true;

		generator.generateVotingCardAliasEaCode(printingDataVoteFolder, votingCardAliasPath, electionExportPath, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void tesGenerateVotingCardAliasEaCodeTwoElections() {

		String printingDataVoteFolder = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/input/printing").toString();

		String votingCardAliasPath = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/output/voting_card_alias.csv").toString();

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections/input/elections_config.json").toString();

		boolean verifySign = false;
		boolean sign = true;

		generator.generateVotingCardAliasEaCode(printingDataVoteFolder, votingCardAliasPath, electionExportPath, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	public void tesGenerateVotingCardAliasEaCodeOnlyCandidates() {

		String printingDataVoteFolder = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/input/printing").toString();

		String votingCardAliasPath = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/output/voting_card_alias.csv").toString();

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidate/input/elections_config.json").toString();

		boolean verifySign = false;
		boolean sign = true;

		generator.generateVotingCardAliasEaCode(printingDataVoteFolder, votingCardAliasPath, electionExportPath, privateKey, null, verifySign, sign);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}

	@Test
	@Ignore("need to generate test files")
	public void testGenerateVotingCardAliasEaCodeSignFile() throws BaseException {

		String printingDataVoteFolder = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/printing").toString();

		String votingCardAliasPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/output/voting_card_alias.csv").toString();

		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/elections_config.json").toString();

		String integrationCaPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/trustedCA.pem").toString();

		boolean verifySign = true;
		boolean sign = true;

		generator.generateVotingCardAliasEaCode(printingDataVoteFolder, votingCardAliasPath, electionExportPath, privateKey, integrationCaPath,
				verifySign, sign);

		String csrPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/csr").toString();
		String platformPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/platformRootCA.pem").toString();
		String tenantPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/tenant_100.pem").toString();
		List<String> chainPath = new ArrayList<>();
		chainPath.add(tenantPath);
		chainPath.add(platformPath);
		String aliasesPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/printing", VOTING_CARD_SET_ID, "aliases.csv").toString();
		verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, ELECTION_EVENT_ID, chainPath, aliasesPath);

		String logMsg = out.toString();
		Assert.assertNotNull(logMsg);
		Assert.assertEquals(String.valueOf(ErrorCode.SUCCESS.getNumber()), logMsg);
	}
}
