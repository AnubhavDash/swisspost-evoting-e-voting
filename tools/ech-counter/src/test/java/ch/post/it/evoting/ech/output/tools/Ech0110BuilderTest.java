/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.output.tools;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Appender;
import org.apache.log4j.Layout;
import org.apache.log4j.Logger;
import org.apache.log4j.PatternLayout;
import org.apache.log4j.WriterAppender;
import org.junit.Before;
import org.junit.Test;

import ch.post.it.evoting.ech.output.tools.builder.Ech0110Builder;
import ch.post.it.evoting.ech.results.counter.model.dto.ResultCounter;
import ch.post.it.evoting.ech.results.counter.tools.Counter;
import ch.post.it.evoting.ech.results.counter.tools.Reader;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.integration.sdf.Results;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.Delivery;

public class Ech0110BuilderTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes/results-output";

	Ech0110Builder ech0110Builder = new Ech0110Builder();

	ByteArrayOutputStream out;

	Logger errorLogger;

	Logger successLogger;

	private ValidatorTest validator = new ValidatorTest();

	@Before
	public void setUp() {

		System.setProperty("logPath", "logs/test.log");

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
	public void testElectionProportional() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH,
				"election/proportional/unchangedBallot_changedBallot_changedWithAdditional_blank/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH,
				"election/proportional/unchangedBallot_changedBallot_changedWithAdditional_blank/evoting-decrypt_mixed_votes_proportional.xml")
				.toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		Delivery eCH0110 = ech0110Builder.build(eVotingConfig, resultCounter);

		Map<String, BigInteger> dataMap = new HashMap<>();

		// Check FR-MU-9999 -> unchanged ballot to L1
		// 1 received voting card
		// 4 voters in cc
		// 1 accounted ballot
		// 0 unaccounted ballot
		// 0 changedBallotWithPartyAffiliation
		// 0 changedBallotWithoutPartyAffiliation
		// 0 emptyVotesFromBallotsWithoutPartyAffiliation
		// 0 changed ballots
		// 5 candidate votes
		// 0 additional votes
		// 1 unchanged vote for CAND-7101
		// 0 changed votes for CAND-7101
		// 1 total votes for CAND-7101
		dataMap.put(ConstantsTest.VOTING_CARDS, BigInteger.ONE);
		dataMap.put(ConstantsTest.VOTERS_INFO, BigInteger.valueOf(4));
		dataMap.put(ConstantsTest.ACCOUNTED_BALLOTS, BigInteger.ONE);
		dataMap.put(ConstantsTest.UNACCOUNTED_BALLOTS, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_WITH_PA, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_WITHOUT_PA, BigInteger.ZERO);
		dataMap.put(ConstantsTest.EMPTY_VOTES_FROM_BALLOTS_WITHOUT_PA, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_FOR_LIST, BigInteger.ZERO);
		dataMap.put(ConstantsTest.VOTES_FOR_LIST_CANDIDATES, BigInteger.valueOf(5));
		dataMap.put(ConstantsTest.ADDITIONAL_VOTES, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CANDIDATE_UNCHANGED_VOTES, BigInteger.ONE);
		dataMap.put(ConstantsTest.CANDIDATE_CHANGED_VOTES, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CANDIDATE_TOTAL_VOTES, BigInteger.ONE);
		validator.validateCountingCircle(eCH0110, "FR-MU-9999", "mixed_votes_proportional", "L1", "CAND-7101", dataMap);

		// Check FR-MU-2309-> L1 changed ballot, CAND-7105 replaced by CAND-7106
		// 1 received voting card
		// 3 voters in cc
		// 1 accounted ballot
		// 0 unaccounted ballot
		// 1 changedBallotWithPartyAffiliation
		// 0 changedBallotWithoutPartyAffiliation
		// 0 emptyVotesFromBallotsWithoutPartyAffiliation
		// 1 changed ballots
		// 4 candidate votes
		// 0 additional votes
		// 0 unchanged vote for CAND-7101
		// 1 changed votes for CAND-7101
		// 1 total votes for CAND-7101
		dataMap.put(ConstantsTest.VOTING_CARDS, BigInteger.ONE);
		dataMap.put(ConstantsTest.VOTERS_INFO, BigInteger.valueOf(3));
		dataMap.put(ConstantsTest.ACCOUNTED_BALLOTS, BigInteger.ONE);
		dataMap.put(ConstantsTest.UNACCOUNTED_BALLOTS, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_WITH_PA, BigInteger.ONE);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_WITHOUT_PA, BigInteger.ZERO);
		dataMap.put(ConstantsTest.EMPTY_VOTES_FROM_BALLOTS_WITHOUT_PA, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_FOR_LIST, BigInteger.ONE);
		dataMap.put(ConstantsTest.VOTES_FOR_LIST_CANDIDATES, BigInteger.valueOf(4));
		dataMap.put(ConstantsTest.ADDITIONAL_VOTES, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CANDIDATE_UNCHANGED_VOTES, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CANDIDATE_CHANGED_VOTES, BigInteger.ONE);
		dataMap.put(ConstantsTest.CANDIDATE_TOTAL_VOTES, BigInteger.ONE);
		validator.validateCountingCircle(eCH0110, "FR-MU-2309", "mixed_votes_proportional", "L1", "CAND-7101", dataMap);

		// Check FR-MU-2226 -> L1 changed ballot, CAND-7105 removed
		// 1 received voting card
		// 2 voters in cc
		// 1 accounted ballot
		// 0 unaccounted ballot
		// 1 changedBallotWithPartyAffiliation
		// 0 changedBallotWithoutPartyAffiliation
		// 0 emptyVotesFromBallotsWithoutPartyAffiliation
		// 1 changed ballots
		// 4 candidate votes
		// 1 additional votes
		// 0 unchanged vote for CAND-7101
		// 1 changed votes for CAND-7101
		// 1 total votes for CAND-7101
		dataMap.put(ConstantsTest.VOTING_CARDS, BigInteger.ONE);
		dataMap.put(ConstantsTest.VOTERS_INFO, BigInteger.valueOf(2));
		dataMap.put(ConstantsTest.ACCOUNTED_BALLOTS, BigInteger.ONE);
		dataMap.put(ConstantsTest.UNACCOUNTED_BALLOTS, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_WITH_PA, BigInteger.ONE);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_WITHOUT_PA, BigInteger.ZERO);
		dataMap.put(ConstantsTest.EMPTY_VOTES_FROM_BALLOTS_WITHOUT_PA, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_FOR_LIST, BigInteger.ONE);
		dataMap.put(ConstantsTest.VOTES_FOR_LIST_CANDIDATES, BigInteger.valueOf(4));
		dataMap.put(ConstantsTest.ADDITIONAL_VOTES, BigInteger.ONE);
		dataMap.put(ConstantsTest.CANDIDATE_UNCHANGED_VOTES, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CANDIDATE_CHANGED_VOTES, BigInteger.ONE);
		dataMap.put(ConstantsTest.CANDIDATE_TOTAL_VOTES, BigInteger.ONE);
		validator.validateCountingCircle(eCH0110, "FR-MU-2226", "mixed_votes_proportional", "L1", "CAND-7101", dataMap);

		// Check FR-MU-2148 -> blank vote
		// 1 received voting card
		// 3 voters in cc
		// 0 accounted ballot
		// 1 unaccounted ballot
		// 0 changedBallotWithPartyAffiliation
		// 0 changedBallotWithoutPartyAffiliation
		// 0 emptyVotesFromBallotsWithoutPartyAffiliation
		// 0 changed ballots
		// 0 candidate votes
		// 0 additional votes
		// 0 unchanged vote for CAND-7101
		// 0 changed votes for CAND-7101
		// 0 total votes for CAND-7101
		dataMap.put(ConstantsTest.VOTING_CARDS, BigInteger.ONE);
		dataMap.put(ConstantsTest.VOTERS_INFO, BigInteger.valueOf(3));
		dataMap.put(ConstantsTest.ACCOUNTED_BALLOTS, BigInteger.ZERO);
		dataMap.put(ConstantsTest.UNACCOUNTED_BALLOTS, BigInteger.ONE);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_WITH_PA, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_WITHOUT_PA, BigInteger.ZERO);
		dataMap.put(ConstantsTest.EMPTY_VOTES_FROM_BALLOTS_WITHOUT_PA, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_FOR_LIST, BigInteger.ZERO);
		dataMap.put(ConstantsTest.VOTES_FOR_LIST_CANDIDATES, BigInteger.ZERO);
		dataMap.put(ConstantsTest.ADDITIONAL_VOTES, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CANDIDATE_UNCHANGED_VOTES, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CANDIDATE_CHANGED_VOTES, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CANDIDATE_TOTAL_VOTES, BigInteger.ZERO);
		validator.validateCountingCircle(eCH0110, "FR-MU-2148", "mixed_votes_proportional", "L1", "CAND-7101", dataMap);

	}

	@Test
	public void testElectionWriteIns() throws BaseException {

		String eVotingConfigPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/configuration-anonymized.xml").toString();
		String eVotingDecryptPath = Paths.get(TARGET_RESOURCES_PATH, "election/writeIns/eVoting_decrypt_Test_writeIn_election_EA_5000voters.xml")
				.toString();
		boolean verifySign = false;

		Reader reader = new Reader();
		Configuration eVotingConfig = reader.readEVotingConfig(eVotingConfigPath, null, verifySign);
		Results eVotingDecrypt = reader.readEVotingDecrypt(eVotingDecryptPath, null, verifySign);

		Counter counter = new Counter();
		ResultCounter resultCounter = counter.count(eVotingConfig, eVotingDecrypt);

		Delivery eCH0110 = ech0110Builder.build(eVotingConfig, resultCounter);

		Map<String, BigInteger> dataMap = new HashMap<>();

		// Check FR-MU-9999 -> 71275251-A5B3-11E6-ACC2-00155D28151E
		// (F0713B3E-A5A8-11E6-ACC2-00155D28151E,
		// 10BDBE6B-A5B6-11E6-ACC2-00155D28151E, Lola VÂ‹zquez)
		// 16123755-A5A8-11E6-ACC2-00155D28151E (Lola VÂ‹zquez, Paco, MarÂ‘a)
		// 71275251-A5B3-11E6-ACC2-00155D28151E
		// (F0713B3E-A5A8-11E6-ACC2-00155D28151E, Pepito, Lola VÂ‹zquez)
		// 3 received voting card
		// 5075 voters in cc
		// 3 accounted ballot
		// 0 unaccounted ballot
		// 3 changedBallotWithPartyAffiliation
		// 0 changedBallotWithoutPartyAffiliation
		// 0 emptyVotesFromBallotsWithoutPartyAffiliation
		// 2 changed ballots for list
		// 2 candidate votes for list
		// 0 additional votes for list
		// 0 unchanged vote for CAND-7101
		// 2 changed votes for CAND-7101
		// 2 total votes for CAND-7101
		dataMap.put(ConstantsTest.VOTING_CARDS, BigInteger.valueOf(3));
		dataMap.put(ConstantsTest.VOTERS_INFO, BigInteger.valueOf(5075));
		dataMap.put(ConstantsTest.ACCOUNTED_BALLOTS, BigInteger.valueOf(3));
		dataMap.put(ConstantsTest.UNACCOUNTED_BALLOTS, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_WITH_PA, BigInteger.valueOf(3));
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_WITHOUT_PA, BigInteger.ZERO);
		dataMap.put(ConstantsTest.EMPTY_VOTES_FROM_BALLOTS_WITHOUT_PA, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CHANGED_BALLOTS_FOR_LIST, BigInteger.valueOf(2));
		dataMap.put(ConstantsTest.VOTES_FOR_LIST_CANDIDATES, BigInteger.valueOf(2));
		dataMap.put(ConstantsTest.ADDITIONAL_VOTES, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CANDIDATE_UNCHANGED_VOTES, BigInteger.ZERO);
		dataMap.put(ConstantsTest.CANDIDATE_CHANGED_VOTES, BigInteger.valueOf(2));
		dataMap.put(ConstantsTest.CANDIDATE_TOTAL_VOTES, BigInteger.valueOf(2));
		validator.validateCountingCircle(eCH0110, "FR-MU-9999", "7673AAF9-A4D5-11E6-ACC2-00155D28151E", "71275251-A5B3-11E6-ACC2-00155D28151E",
				"F0713B3E-A5A8-11E6-ACC2-00155D28151E", dataMap);

		// Check "Pepito" writeIns in FR-MU-9999
		// FamilyName -> Pepito
		// CallName -> -
		// Votes from 71275251-A5B3-11E6-ACC2-00155D28151E -> 1
		validator.validateWriteIns(eCH0110, "FR-MU-9999", "7673AAF9-A4D5-11E6-ACC2-00155D28151E", true, "Pepito", "Pepito", "-", BigInteger.ONE,
				"71275251-A5B3-11E6-ACC2-00155D28151E");
	}
}
