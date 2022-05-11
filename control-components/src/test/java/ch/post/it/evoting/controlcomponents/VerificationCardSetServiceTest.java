/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;

import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.election.CorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowList;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@ExtendWith(SystemStubsExtension.class)
@DisplayName("A verificationCardSetService")
class VerificationCardSetServiceTest extends WithKeyStoreTest {
	private static final RandomService randomService = new RandomService();
	private static final int ID_LENGTH = 32;

	private static final List<String> verificationCardSetIds = IntStream.range(0, 5)
			.mapToObj(index -> randomService.genRandomBase16String(ID_LENGTH).toLowerCase())
			.collect(Collectors.toList());
	private static final String verificationCardSetId = randomService.genRandomBase16String(ID_LENGTH).toLowerCase();

	@SystemStub
	private static EnvironmentVariables environmentVariables;

	@Autowired
	private VerificationCardSetService verificationCardSetService;

	@BeforeAll
	static void setUpElection(
			@Autowired
			final ElectionEventService electionEventService,
			@Autowired
			final VerificationCardSetRepository verificationCardSetRepository) {
		environmentVariables.set("SECURITY_LEVEL", "TESTING_ONLY");

		final String electionEventId = randomService.genRandomBase16String(ID_LENGTH).toLowerCase();
		final GqGroup encryptionGroup = GroupTestData.getGqGroup();

		// Save election event.
		final ElectionEventEntity savedElectionEventEntity = electionEventService.save(electionEventId, encryptionGroup);

		// Save verification card sets
		final List<VerificationCardSetEntity> verificationCardSetEntities = verificationCardSetIds.stream().map(verificationCardSetId -> {
			final VerificationCardSetEntity verificationCardSetEntity =
					new VerificationCardSetEntity(verificationCardSetId, savedElectionEventEntity);
			verificationCardSetEntity.setPartialChoiceReturnCodesAllowList(Collections.singletonList(verificationCardSetId));
			verificationCardSetEntity.setCombinedCorrectnessInformation(
					new CombinedCorrectnessInformation(Collections.singletonList(new CorrectnessInformation(verificationCardSetId, 1, 1))));
			return verificationCardSetEntity;
		}).collect(Collectors.toList());

		final VerificationCardSetEntity verificationCardSetEntity =
				new VerificationCardSetEntity(verificationCardSetId, savedElectionEventEntity);
		verificationCardSetEntity.setPartialChoiceReturnCodesAllowList(Collections.singletonList(verificationCardSetId));
		verificationCardSetEntity.setCombinedCorrectnessInformation(
				new CombinedCorrectnessInformation(Collections.singletonList(new CorrectnessInformation(verificationCardSetId, 1, 1))));
		verificationCardSetEntity.setLongVoteCastReturnCodesAllowList(Collections.emptyList());
		verificationCardSetEntities.add(verificationCardSetEntity);

		verificationCardSetRepository.saveAll(verificationCardSetEntities);
	}

	@AfterAll
	static void cleanUpAll(
			@Autowired
			final TestDatabaseCleanUpService testDatabaseCleanUpService) {

		testDatabaseCleanUpService.cleanUp();
	}

	@DisplayName("setting a long vote cast return codes allow lists behaves as expected.")
	@Test
	void happyPathTest() {
		final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists = verificationCardSetIds.stream()
				.map(verificationCardSetId -> new LongVoteCastReturnCodesAllowList(verificationCardSetId,
						Collections.singletonList(verificationCardSetId)))
				.collect(Collectors.toList());

		verificationCardSetService.setLongVoteCastReturnCodesAllowLists(longVoteCastReturnCodesAllowLists);

		for (final String verificationCardSetId : verificationCardSetIds) {
			assertEquals(Collections.singletonList(verificationCardSetId),
					verificationCardSetService.getVerificationCardSet(verificationCardSetId).getLongVoteCastReturnCodesAllowList());
		}
	}

	@DisplayName("setting a null long vote cast return codes allow lists throws.")
	@Test
	void nullInputValidationTest() {
		assertThrows(NullPointerException.class, () -> verificationCardSetService.setLongVoteCastReturnCodesAllowLists(null));
	}

	@DisplayName("setting a long vote cast return codes allow list with non-matching verification card set ids throws.")
	@Test
	void nonMatchingVerificationCardSetThrows() {
		final String verificationCardSetId = randomService.genRandomBase16String(ID_LENGTH).toLowerCase();

		final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists = Collections.singletonList(
				new LongVoteCastReturnCodesAllowList(verificationCardSetId, Collections.emptyList()));

		final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
				() -> verificationCardSetService.setLongVoteCastReturnCodesAllowLists(longVoteCastReturnCodesAllowLists));

		assertEquals(String.format("Found non-matching verification card set ids. [difference: [%s]]", verificationCardSetId),
				illegalStateException.getMessage());

	}

	@DisplayName("setting a long vote cast return codes allow list on a verification card set already containing throws.")
	@Test
	void alreadyExistsInputValidationTest() {
		final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists = Collections.singletonList(
				new LongVoteCastReturnCodesAllowList(verificationCardSetId, Collections.emptyList()));

		final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
				() -> verificationCardSetService.setLongVoteCastReturnCodesAllowLists(longVoteCastReturnCodesAllowLists));

		assertEquals(String.format("Long vote cast return codes allow list already exists for verification card set. [verificationCardSetId: %s]",
				verificationCardSetId), illegalStateException.getMessage());
	}

}
