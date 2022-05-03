/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponents.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponents.VerificationCardSetService;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowList;

@Service
public class LongVoteCastReturnCodesAllowListService {

	private final VerificationCardSetService verificationCardSetService;
	private final LongVoteCastReturnCodesAllowListRepository longVoteCastReturnCodesAllowListRepository;

	public LongVoteCastReturnCodesAllowListService(final VerificationCardSetService verificationCardSetService,
			final LongVoteCastReturnCodesAllowListRepository longVoteCastReturnCodesAllowListRepository) {
		this.verificationCardSetService = verificationCardSetService;
		this.longVoteCastReturnCodesAllowListRepository = longVoteCastReturnCodesAllowListRepository;
	}

	@Transactional
	public void save(final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists) {
		checkNotNull(longVoteCastReturnCodesAllowLists);

		final List<LongVoteCastReturnCodesAllowListEntity> longVoteCastReturnCodesAllowListEntities = longVoteCastReturnCodesAllowLists.stream()
				.map(longVoteCastReturnCodesAllowList -> {
					final String verificationCardSetId = longVoteCastReturnCodesAllowList.getVerificationCardSetId();
					final VerificationCardSetEntity verificationCardSet = verificationCardSetService.getVerificationCardSet(verificationCardSetId);

					return new LongVoteCastReturnCodesAllowListEntity(verificationCardSet, longVoteCastReturnCodesAllowList.getAllowList());
				}).collect(Collectors.toList());

		longVoteCastReturnCodesAllowListRepository.saveAll(longVoteCastReturnCodesAllowListEntities);
	}

	@Transactional
	public List<String> getLongVoteCastReturnCodesAllowList(final String verificationCardSetId) {
		validateUUID(verificationCardSetId);

		final LongVoteCastReturnCodesAllowListEntity longVoteCastReturnCodesAllowListEntity =
				longVoteCastReturnCodesAllowListRepository.findByVerificationCardSetId(verificationCardSetId)
						.orElseThrow(() -> new IllegalStateException(
								String.format("Long vote cast return codes allow list entity not found. [verificationCardSetId: %s]",
										verificationCardSetId)));

		return longVoteCastReturnCodesAllowListEntity.getLongVoteCastReturnCodesAllowList();
	}
}
