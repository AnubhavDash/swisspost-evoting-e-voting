/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;

/**
 * Allows saving, retrieving and finding existing long vote cast return codes allow lists payloads.
 */
@Service
public class LongVoteCastReturnCodesAllowListsPayloadService {
	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesAllowListsPayloadService.class);

	private final LongVoteCastReturnCodesAllowListsPayloadFileRepository longVoteCastReturnCodesAllowListsPayloadFileRepository;

	public LongVoteCastReturnCodesAllowListsPayloadService(
			final LongVoteCastReturnCodesAllowListsPayloadFileRepository longVoteCastReturnCodesAllowListsPayloadFileRepository) {
		this.longVoteCastReturnCodesAllowListsPayloadFileRepository = longVoteCastReturnCodesAllowListsPayloadFileRepository;
	}

	/**
	 * Saves a long vote cast return codes allow lists payload in the corresponding election event folder.
	 *
	 * @param longVoteCastReturnCodesAllowListsPayload the election event context payload to save.
	 * @throws NullPointerException if {@code longVoteCastReturnCodesAllowListsPayload} is null.
	 */
	public void save(final LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload) {
		checkNotNull(longVoteCastReturnCodesAllowListsPayload);

		final String electionEventId = longVoteCastReturnCodesAllowListsPayload.getElectionEventId();

		longVoteCastReturnCodesAllowListsPayloadFileRepository.save(longVoteCastReturnCodesAllowListsPayload);
		LOGGER.info("Saved long vote cast return codes allow lists payload. [electionEventId: {}]", electionEventId);
	}

	/**
	 * Checks if the long vote cast return codes allow lists payload is present for the given election event id.
	 *
	 * @param electionEventId the election event id to check. Must be non-null and a valid UUID.
	 * @return {@code true} if the vote cast return codes allow lists payload is present, {@code false} otherwise.
	 * @throws FailedValidationException if {@code electionEventId} is invalid.
	 */
	public boolean exist(final String electionEventId) {
		validateUUID(electionEventId);

		return longVoteCastReturnCodesAllowListsPayloadFileRepository.existsById(electionEventId);
	}

	/**
	 * Loads the long vote cast return codes allow lists payload for the given {@code electionEventId}.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the vote cast return codes allow lists payload for this {@code electionEventId} as {@link Optional}.
	 * @throws FailedValidationException if {@code electionEventId} is invalid.
	 */
	public Optional<LongVoteCastReturnCodesAllowListsPayload> load(final String electionEventId) {
		validateUUID(electionEventId);

		return longVoteCastReturnCodesAllowListsPayloadFileRepository.findById(electionEventId);
	}

}
