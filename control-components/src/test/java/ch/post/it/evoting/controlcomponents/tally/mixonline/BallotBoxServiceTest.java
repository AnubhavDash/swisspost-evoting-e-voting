/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.reset;

import java.security.SecureRandom;
import java.util.Collections;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.test.context.ActiveProfiles;

import ch.post.it.evoting.controlcomponents.ElectionEventEntity;
import ch.post.it.evoting.controlcomponents.ElectionEventService;
import ch.post.it.evoting.controlcomponents.VerificationCardService;
import ch.post.it.evoting.controlcomponents.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponents.VerificationCardSetService;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@SpringBootTest
@ExtendWith(SystemStubsExtension.class)
@ActiveProfiles("test")
@DisplayName("BallotBoxService")
class BallotBoxServiceTest {
	private static final RandomService RANDOM_SERVICE = new RandomService();
	private static final SecureRandom RANDOM = new SecureRandom();
	private static final int ID_LENGTH = 32;
	private static final String BAD_ID = "Bad Id";

	@SystemStub
	private static EnvironmentVariables environmentVariables;

	@SpyBean
	private BallotBoxRepository ballotBoxRepository;
	@Autowired
	private BallotBoxService ballotBoxService;
	@Autowired
	private ElectionEventService electionEventService;
	@Autowired
	private VerificationCardSetService verificationCardSetService;

	// This test does not need keystore functionality
	@MockBean
	private SignatureKeystoreService<Alias> signatureKeystoreService;

	private String ballotBoxId;
	private String electionEventId;
	private String verificationCardSetId;
	private GqGroup encryptionGroup;
	private boolean testBallotBox;

	@BeforeAll
	static void setUpAll() {
		environmentVariables.set("SECURITY_LEVEL", "TESTING_ONLY");
	}

	@BeforeEach
	void setup() {
		ballotBoxId = RANDOM_SERVICE.genRandomBase16String(ID_LENGTH).toLowerCase();
		electionEventId = RANDOM_SERVICE.genRandomBase16String(ID_LENGTH).toLowerCase();
		verificationCardSetId = RANDOM_SERVICE.genRandomBase16String(ID_LENGTH).toLowerCase();
		encryptionGroup = GroupTestData.getGqGroup();
		testBallotBox = RANDOM.nextBoolean();
		reset(ballotBoxRepository);
	}

	@Test
	void testSaveWithBadArgumentThrows() {
		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity();
		assertThrows(NullPointerException.class, () -> ballotBoxService.save(null, verificationCardSetId, testBallotBox));
		assertThrows(NullPointerException.class, () -> ballotBoxService.save(ballotBoxId, null, testBallotBox));
	}

	@Test
	void testExistsWithBadArgumentThrows() {
		assertThrows(NullPointerException.class, () -> ballotBoxService.exists(null));
		assertThrows(FailedValidationException.class, () -> ballotBoxService.exists(BAD_ID));
	}

	@Test
	void testExistsWithValidArgumentDoesNotThrow() {
		final boolean existsBefore = ballotBoxService.exists(ballotBoxId);
		assertFalse(existsBefore);
		setUpElection();
		final boolean existsAfter = ballotBoxService.exists(ballotBoxId);
		assertTrue(existsAfter);
	}

	@Test
	void testGetBallotBoxWithBadArgumentThrows() {
		assertThrows(NullPointerException.class, () -> ballotBoxService.getBallotBox(null));
		assertThrows(FailedValidationException.class, () -> ballotBoxService.getBallotBox(BAD_ID));
	}

	@Test
	void testGetBallotBoxForUnsavedBallotBoxThrows() {
		assertThrows(IllegalStateException.class, () -> ballotBoxService.getBallotBox(ballotBoxId));
	}

	@Test
	void testGetBallotBoxWithValidArgumentDoesNotThrow() {
		setUpElection();
		final BallotBoxEntity expectedBallotBoxEntity = new BallotBoxEntity(ballotBoxId,
				new VerificationCardSetEntity(verificationCardSetId, new ElectionEventEntity(electionEventId, encryptionGroup)), testBallotBox);
		final BallotBoxEntity ballotBoxEntity = ballotBoxService.getBallotBox(ballotBoxId);
		assertEquals(ballotBoxId, ballotBoxEntity.getBallotBoxId());
		assertEquals(testBallotBox, ballotBoxEntity.isTestBallotBox());
	}

	@Test
	void testIsMixedWithBadArgumentThrows() {
		assertThrows(NullPointerException.class, () -> ballotBoxService.isMixed(null));
	}

	@Test
	void testIsMixedWithValidArgumentDoesNotThrow() {
		setUpElection();
		assertFalse(ballotBoxService.isMixed(ballotBoxId));
		ballotBoxService.setMixed(ballotBoxId);
		assertTrue(ballotBoxService.isMixed(ballotBoxId));
	}

	@Test
	void testSetMixedSetsMixedStateCorrectly() {
		setUpElection();
		final BallotBoxEntity ballotBoxEntity = ballotBoxService.setMixed(ballotBoxId);
		assertTrue(ballotBoxEntity.isMixed());
	}

	private void setUpElection() {
		// Save election event.
		final ElectionEventEntity savedElectionEventEntity = electionEventService.save(electionEventId, encryptionGroup);
		// Save verification card set.
		final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity(verificationCardSetId,
				savedElectionEventEntity);
		verificationCardSetEntity.setPartialChoiceReturnCodesAllowList(Collections.emptyList());
		verificationCardSetEntity.setCombinedCorrectnessInformation(new CombinedCorrectnessInformation(Collections.emptyList()));
		verificationCardSetService.save(verificationCardSetEntity);

		ballotBoxService.save(ballotBoxId, verificationCardSetId, testBallotBox);
	}
}
