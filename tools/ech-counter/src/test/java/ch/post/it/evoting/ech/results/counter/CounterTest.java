/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.results.counter;

import java.nio.file.Paths;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import ch.post.it.evoting.ech.results.counter.model.dto.CElection;
import ch.post.it.evoting.ech.results.counter.model.dto.ResultCounter;
import ch.post.it.evoting.ech.results.counter.tools.Counter;
import ch.post.it.evoting.ech.results.counter.tools.Reader;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.integration.sdf.Results;

public class CounterTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes/results-counter";

	Counter counter = new Counter();

	String eVotingConfigPath;

	String eVotingDecryptPath;

	@Before
	public void setUp() {
		System.setProperty("logPath", "logs/test.log");
	}

	@Test
	public void testCountVote() throws BaseException {

		Reader reader = new Reader();
		eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/configuration_vote.xml").toString();
		eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "vote/sdf_vote.xml").toString();

		boolean verifySign = false;

		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);
		Assert.assertNotNull(resultCounter);

	}

	@Test
	public void testCountMajoralElection() throws BaseException {

		Reader reader = new Reader();
		eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/majoral/configuration-anonymized.xml").toString();
		eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/majoral/evoting-decrypt_TC08_test_initial_accumulation_EA_2.xml").toString();

		boolean verifySign = false;

		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);
		Assert.assertNotNull(resultCounter);

	}

	@Test
	public void testCountProportionalElection() throws BaseException {

		Reader reader = new Reader();
		eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/proportional/configuration-anonymized.xml").toString();
		eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/proportional/evoting-decrypt_TC01_test_proportional_election_EA.xml")
				.toString();

		boolean verifySign = false;

		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);
		Assert.assertNotNull(resultCounter);

	}

	@Test
	public void testCountWriteInsElection() throws BaseException {

		Reader reader = new Reader();
		eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/configuration-anonymized.xml").toString();
		eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/eVoting_decrypt_Test_writeIn_election_EA_5000voters.xml").toString();

		boolean verifySign = false;

		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);
		Assert.assertNotNull(resultCounter);

	}

	@Test
	public void testCountAllianceElection() throws BaseException {

		Reader reader = new Reader();
		eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/configuration-anonymized.xml").toString();
		eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/alliance/evoting-decrypt_TC10_alliance_EA.xml").toString();

		boolean verifySign = false;

		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);
		Assert.assertNotNull(resultCounter);

	}

	@Test
	public void testCountAccumulationElection() throws BaseException {

		Reader reader = new Reader();
		eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/accumulation/configuration-anonymized.xml").toString();
		eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/accumulation/evoting-decrypt_TC07_test_accumulation_EA.xml").toString();

		boolean verifySign = false;

		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);
		Assert.assertNotNull(resultCounter);

	}

	@Test
	public void testAddTwoEmptyBBSameCCSameDOI() throws BaseException {

		Reader reader = new Reader();
		eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/twoEmptyBBSameCCSameDOI/configuration-anonymized.xml").toString();
		eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/twoEmptyBBSameCCSameDOI/evoting-decrypt.xml").toString();
		boolean verifySign = false;

		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);
		Assert.assertNotNull(resultCounter);

		CElection searchedElection = resultCounter.getCountingCircles().stream().filter(c -> c.getIdCountingCircle().equals("GL-MU-1632")).findFirst()
				.get().getElections().stream().filter(e -> e.getIdElection().equals("1006")).findFirst().get();

		Assert.assertNull(searchedElection.getAccountedVotes());

	}

	@Test
	public void testCountMultipleAuthAndVotes() throws BaseException {

		Reader reader = new Reader();
		eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "vote/multiple_votes_auth/configuration-anonymized.xml").toString();
		eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "vote/multiple_votes_auth/evoting-decrypt.xml").toString();

		boolean verifySign = false;

		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		Assert.assertNotNull(resultCounter);

		int numberOfVotes = 3;
		Assert.assertEquals(numberOfVotes, resultCounter.getCountingCircles().get(0).getVotes().size());

		int blankVotesInVote1 = resultCounter.getCountingCircles().get(0).getVotes().get(1).getBallotResultList().get(0).getTotalInvalidBlanks()
				.intValue();
		int numberOfBlankVotes = 4;
		Assert.assertEquals(numberOfBlankVotes, blankVotesInVote1);
	}

	@Test
	public void test_two_elections_same_counting_circle() throws BaseException {

		Reader reader = new Reader();
		eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections_same_counting_circle/configuration-anonymized.xml").toString();
		eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/two_elections_same_counting_circle/evoting-decrypt.xml").toString();

		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, false);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, false);

		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		Assert.assertNotNull(resultCounter);

		Assert.assertNotNull(resultCounter.getCountingCircles().get(0).getElections());
		Assert.assertEquals(2, resultCounter.getCountingCircles().get(0).getElections().size());
		Assert.assertEquals("1-2", resultCounter.getCountingCircles().get(0).getElections().get(0).getIdElection());
		Assert.assertEquals("Anis Sebai",
				resultCounter.getCountingCircles().get(0).getElections().get(0).getWriteInsCandidates().get(0).getWriteInsValue());

		Assert.assertEquals("2-1", resultCounter.getCountingCircles().get(0).getElections().get(1).getIdElection());
		Assert.assertEquals("Anis Sebai",
				resultCounter.getCountingCircles().get(0).getElections().get(1).getWriteInsCandidates().get(0).getWriteInsValue());
	}
}
