/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.domain.configuration.ElectoralBoardKeyPairPayload;

/**
 * Allows saving, retrieving and finding existing electoral board key pair payloads.
 */
@Service
public class ElectoralBoardKeyPairPayloadService {
	private static final Logger LOGGER = LoggerFactory.getLogger(ElectoralBoardKeyPairPayloadService.class);

	private final ElectoralBoardKeyPairPayloadFileRepository electoralBoardKeyPairPayloadFileRepository;

	public ElectoralBoardKeyPairPayloadService(final ElectoralBoardKeyPairPayloadFileRepository electoralBoardKeyPairPayloadFileRepository) {
		this.electoralBoardKeyPairPayloadFileRepository = electoralBoardKeyPairPayloadFileRepository;
	}

	/**
	 * Saves an electoral board key pair payload in the corresponding election event folder.
	 *
	 * @param electoralBoardKeyPairPayload the election event context payload to save.
	 * @throws NullPointerException if {@code electoralBoardKeyPairPayload} is null.
	 */
	public void save(final ElectoralBoardKeyPairPayload electoralBoardKeyPairPayload) {
		checkNotNull(electoralBoardKeyPairPayload);

		final String electionEventId = electoralBoardKeyPairPayload.getElectionEventId();

		electoralBoardKeyPairPayloadFileRepository.save(electoralBoardKeyPairPayload);
		LOGGER.info("Saved electoral board key pair payload. [electionEventId: {}]", electionEventId);
	}

	/**
	 * Checks if the electoral board key pair payload is present for the given election event id.
	 *
	 * @param electionEventId the election event id to check. Must be non-null and a valid UUID.
	 * @return {@code true} if the electoral board key pair payload is present, {@code false} otherwise.
	 * @throws FailedValidationException if {@code electionEventId} is invalid.
	 */
	public boolean exist(final String electionEventId) {
		validateUUID(electionEventId);

		return electoralBoardKeyPairPayloadFileRepository.existsById(electionEventId);
	}

	/**
	 * Loads the electoral board key pair payload for the given {@code electionEventId}. The result of this method is cached.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the electoral board key pair payload for this {@code electionEventId}.
	 * @throws FailedValidationException if {@code electionEventId} is invalid.
	 * @throws IllegalStateException     if the requested electoral board key pair payload is not present.
	 */
	@Cacheable("electoralBoardKeyPairPayloads")
	public ElectoralBoardKeyPairPayload load(final String electionEventId) {
		validateUUID(electionEventId);

		final ElectoralBoardKeyPairPayload payload = electoralBoardKeyPairPayloadFileRepository.findById(electionEventId)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Requested electoral board key pair payload is not present. [electionEventId: %s]", electionEventId)));

		LOGGER.info("Loaded electoral board key pair payload. [electionEventId: {}]", electionEventId);

		return payload;
	}

}
