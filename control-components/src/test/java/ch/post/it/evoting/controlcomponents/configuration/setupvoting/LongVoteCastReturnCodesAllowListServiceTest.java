/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.controlcomponents.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponents.VerificationCardSetService;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowList;

@DisplayName("A longVoteCastReturnCodesAllowListService")
class LongVoteCastReturnCodesAllowListServiceTest {

	private static final LongVoteCastReturnCodesAllowListRepository longVoteCastReturnCodesAllowListRepositoryMock =
			mock(LongVoteCastReturnCodesAllowListRepository.class);
	private static final VerificationCardSetService verificationCardSetServiceMock = mock(VerificationCardSetService.class);

	private static LongVoteCastReturnCodesAllowListService longVoteCastReturnCodesAllowListService;

	private static final List<String> verificationCardSetIds = Arrays.asList(CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase(),
			CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase(),
			CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase());
	private static final List<String> allowList = Collections.singletonList("singleElement");

	private static List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists;

	@BeforeAll
	static void setUpAll() {
		when(longVoteCastReturnCodesAllowListRepositoryMock.saveAll(any())).thenReturn(Collections.emptyList());
		when(longVoteCastReturnCodesAllowListRepositoryMock.findByVerificationCardSetId(any())).thenReturn(
				Optional.of(new LongVoteCastReturnCodesAllowListEntity(new VerificationCardSetEntity(), allowList)));
		when(verificationCardSetServiceMock.getVerificationCardSet(any())).thenReturn(new VerificationCardSetEntity());

		longVoteCastReturnCodesAllowListService =
				new LongVoteCastReturnCodesAllowListService(verificationCardSetServiceMock, longVoteCastReturnCodesAllowListRepositoryMock);

		longVoteCastReturnCodesAllowLists = verificationCardSetIds.stream()
				.map(verificationCardSetId -> new LongVoteCastReturnCodesAllowList(verificationCardSetId, allowList))
				.collect(Collectors.toList());
	}

	@Test
	@DisplayName("saving with invalid parameter throws.")
	void saveWithException() {
		assertThrows(NullPointerException.class, () -> longVoteCastReturnCodesAllowListService.save(null));
	}

	@Test
	@DisplayName("getting LongVoteCastReturnCodesAllowList with invalid parameter throws.")
	void getWithException() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> longVoteCastReturnCodesAllowListService.getLongVoteCastReturnCodesAllowList(null)),
				() -> assertThrows(FailedValidationException.class,
						() -> longVoteCastReturnCodesAllowListService.getLongVoteCastReturnCodesAllowList("invalidVerificationCardSetId"))
		);
	}

	@Test
	@DisplayName("saving with valid longVoteCastReturnCodesAllowLists does not throw.")
	void validLongVoteCastReturnCodesAllowListsDoesNotThrow() {
		longVoteCastReturnCodesAllowListService.save(longVoteCastReturnCodesAllowLists);

		verify(longVoteCastReturnCodesAllowListRepositoryMock, times(1)).saveAll(any());
		assertTrue(verificationCardSetIds.stream().allMatch(verificationCardSetId -> allowList.equals(
				longVoteCastReturnCodesAllowListService.getLongVoteCastReturnCodesAllowList(verificationCardSetId))));
	}
}
