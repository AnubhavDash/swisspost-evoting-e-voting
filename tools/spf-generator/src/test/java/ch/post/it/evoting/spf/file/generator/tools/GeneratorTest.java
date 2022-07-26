/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.spf.file.generator.tools;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;

import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierP7;

public class GeneratorTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes";

	static final String ELECTION_EVENT_ID = "e77dbe3c70874ea584c490a0c6ac0ca4";

	static VerifierP7 verifierP7;

	static String privateKey;

	Generator generator = new Generator();

	@BeforeClass
	static public void init() throws IOException {

		verifierP7 = new VerifierP7();

		privateKey = new String(Files.readAllBytes(Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/csr/privateKey.pem")),
				StandardCharsets.UTF_8);
	}

	@Before
	public void setUp() {

		System.setProperty("logPath", "logs/test");
	}

	@Test
	public void testGeneratePrintFileStdSingle() throws BaseException {

		String printingDataPattern = "printingData";

		String printingDataFolder = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/input/printing").toString();
		String votingCardAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/input/voting_card_alias_to_id.csv").toString();
		String dataConfigUpdatedPath = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/input/dataConfig_updated.json").toString();
		String printPath = Paths.get(TARGET_RESOURCES_PATH, "vote/standard_single/output/print_file.xml").toString();
		String csrPath = "";
		String electionExportPath = "";
		String electionEventId = "";

		generator.generatePrintFile(printingDataFolder, printingDataPattern, votingCardAliasToIdPath, dataConfigUpdatedPath, printPath, privateKey,
				null, csrPath, electionExportPath, electionEventId, false, false);

	}

	@Test
	public void testGeneratePrintFileVarSingle() throws BaseException {

		String printingDataPattern = "printingData";

		String printingDataFolder = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/input/printing").toString();
		String votingCardAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/input/voting_card_alias_to_id.csv").toString();
		String dataConfigUpdatedPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/input/dataConfig_updated.json").toString();
		String printPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_single/output/print_file.xml").toString();
		String csrPath = "";
		String electionExportPath = "";
		String electionEventId = "";

		generator.generatePrintFile(printingDataFolder, printingDataPattern, votingCardAliasToIdPath, dataConfigUpdatedPath, printPath, privateKey,
				null, csrPath, electionExportPath, electionEventId, false, false);

	}

	@Test
	public void testGeneratePrintFileVariantSeveralTiebreaks() throws BaseException {

		String printingDataPattern = "printingData";

		String printingDataFolder = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/input/printing").toString();
		String votingCardAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/input/voting_card_alias_to_id.csv")
				.toString();
		String dataConfigUpdatedPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/input/dataConfig_updated.json").toString();
		String printPath = Paths.get(TARGET_RESOURCES_PATH, "vote/variant_several_tiebreak/output/print_file.xml").toString();
		String csrPath = "";
		String electionExportPath = "";
		String electionEventId = "";

		generator.generatePrintFile(printingDataFolder, printingDataPattern, votingCardAliasToIdPath, dataConfigUpdatedPath, printPath, privateKey,
				null, csrPath, electionExportPath, electionEventId, false, false);

	}

	@Test
	public void testGeneratePrintFileMixedVote() throws BaseException {

		String printingDataPattern = "printingData";

		String printingDataFolder = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/input/printing").toString();
		String votingCardAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/input/voting_card_alias_to_id.csv").toString();
		String dataConfigUpdatedPath = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/input/dataConfig_updated.json").toString();
		String printPath = Paths.get(TARGET_RESOURCES_PATH, "vote/mixed/output/print_file.xml").toString();
		String csrPath = "";
		String electionExportPath = "";
		String electionEventId = "";

		generator.generatePrintFile(printingDataFolder, printingDataPattern, votingCardAliasToIdPath, dataConfigUpdatedPath, printPath, privateKey,
				null, csrPath, electionExportPath, electionEventId, false, false);

	}

	@Test
	public void testGeneratePrintFileExplicitBlank() throws BaseException {

		String printingDataPattern = "printingData";

		String printingDataFolder = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/input/printing").toString();
		String votingCardAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/input/voting_card_alias_to_id.csv").toString();
		String dataConfigUpdatedPath = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/input/dataConfig_updated.json").toString();
		String printPath = Paths.get(TARGET_RESOURCES_PATH, "vote/explicit_blank/output/print_file.xml").toString();
		String csrPath = "";
		String electionExportPath = "";
		String electionEventId = "";

		generator.generatePrintFile(printingDataFolder, printingDataPattern, votingCardAliasToIdPath, dataConfigUpdatedPath, printPath, privateKey,
				null, csrPath, electionExportPath, electionEventId, false, false);

	}

	@Test
	public void testGeneratePrintFileOneElection() throws BaseException {

		String printingDataPattern = "printingData";

		String printingDataFolder = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/input/printing").toString();
		String votingCardAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/input/voting_card_alias_to_id.csv").toString();
		String dataConfigUpdatedPath = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/input/dataConfig_updated.json").toString();
		String printPath = Paths.get(TARGET_RESOURCES_PATH, "election/one_election/output/print_file.xml").toString();
		String csrPath = "";
		String electionExportPath = "";
		String electionEventId = "";

		generator.generatePrintFile(printingDataFolder, printingDataPattern, votingCardAliasToIdPath, dataConfigUpdatedPath, printPath, privateKey,
				null, csrPath, electionExportPath, electionEventId, false, false);

	}

	@Test
	public void testGeneratePrintFileInitialAccumulation() throws BaseException {

		String printingDataPattern = "printingData";

		String printingDataFolder = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/input/printing").toString();
		String votingCardAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/input/voting_card_alias_to_id.csv")
				.toString();
		String dataConfigUpdatedPath = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/input/dataConfig_updated.json").toString();
		String printPath = Paths.get(TARGET_RESOURCES_PATH, "election/initialAccumulation/output/print_file.xml").toString();
		String csrPath = "";
		String electionExportPath = "";
		String electionEventId = "";

		generator.generatePrintFile(printingDataFolder, printingDataPattern, votingCardAliasToIdPath, dataConfigUpdatedPath, printPath, privateKey,
				null, csrPath, electionExportPath, electionEventId, false, false);

	}

	@Test
	public void testGeneratePrintFileWriteIns() throws BaseException {

		String printingDataPattern = "printingData";

		String printingDataFolder = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/input/printing").toString();
		String votingCardAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/input/voting_card_alias_to_id.csv").toString();
		String dataConfigUpdatedPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/input/dataConfig_updated.json").toString();
		String printPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/output/print_file.xml").toString();
		String csrPath = "";
		String electionExportPath = "";
		String electionEventId = "";

		generator.generatePrintFile(printingDataFolder, printingDataPattern, votingCardAliasToIdPath, dataConfigUpdatedPath, printPath, privateKey,
				null, csrPath, electionExportPath, electionEventId, false, false);

	}

	@Test
	public void testGeneratePrintFileAlliance() throws BaseException {

		String printingDataPattern = "printingData";

		String printingDataFolder = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/input/printing").toString();
		String votingCardAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/input/voting_card_alias_to_id.csv").toString();
		String dataConfigUpdatedPath = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/input/dataConfig_updated.json").toString();
		String printPath = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/output/print_file.xml").toString();
		String csrPath = "";
		String electionExportPath = "";
		String electionEventId = "";

		generator.generatePrintFile(printingDataFolder, printingDataPattern, votingCardAliasToIdPath, dataConfigUpdatedPath, printPath, privateKey,
				null, csrPath, electionExportPath, electionEventId, false, false);

	}

	@Test
	public void testGeneratePrintFileOnlyCandidates() throws BaseException {

		String printingDataPattern = "printingData";

		String printingDataFolder = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidates/input/printing").toString();
		String votingCardAliasToIdPath = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidates/input/voting_card_alias_to_id.csv").toString();
		String dataConfigUpdatedPath = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidates/input/dataConfig_updated.json").toString();
		String printPath = Paths.get(TARGET_RESOURCES_PATH, "election/onlyCandidates/output/print_file.xml").toString();
		String csrPath = "";
		String electionExportPath = "";
		String electionEventId = "";

		generator.generatePrintFile(printingDataFolder, printingDataPattern, votingCardAliasToIdPath, dataConfigUpdatedPath, printPath, privateKey,
				null, csrPath, electionExportPath, electionEventId, false, false);

	}

	@Test
	@Ignore("need to generate test files")
	public void testGeneratePrintFileSign() throws BaseException {

		String printingDataPattern = "printingData";

		String printingDataFolder = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/printing").toString();
		String votingCardAliasToIdPath = Paths
				.get(TARGET_RESOURCES_PATH, "election/signFile/input/voting_card_alias_to_id_Test_one_election_EA_4.csv").toString();
		String dataConfigUpdatedPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/dataConfig_Test_one_election_EA_4.json").toString();
		String printPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/output/print_file.xml").toString();
		String platformPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/platformRootCA.pem").toString();
		String tenantPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/tenant_100.pem").toString();
		List<String> chainPath = new ArrayList<>();
		chainPath.add(tenantPath);
		chainPath.add(platformPath);

		String csrPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/csr").toString();
		String electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "election/signFile/input/elections_config.json").toString();

		generator.generatePrintFile(printingDataFolder, printingDataPattern, votingCardAliasToIdPath, dataConfigUpdatedPath, printPath, privateKey,
				chainPath, csrPath, electionExportPath, ELECTION_EVENT_ID, true, true);

		verifierP7.verifyP7Signature(printPath, platformPath);

	}
}
