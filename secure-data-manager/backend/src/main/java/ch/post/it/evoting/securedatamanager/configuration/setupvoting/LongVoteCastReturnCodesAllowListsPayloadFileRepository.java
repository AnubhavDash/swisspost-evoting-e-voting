/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

/**
 * Allows performing operations with the long vote cast return codes allow lists payload. The vote cast return codes allow lists payload is
 * persisted/retrieved to/from the file system of the SDM, in its workspace.
 */
@Repository
public class LongVoteCastReturnCodesAllowListsPayloadFileRepository {
	@VisibleForTesting
	static final String PAYLOAD_FILE_NAME = "longVoteCastReturnCodesAllowListsPayload.json";

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesAllowListsPayloadFileRepository.class);

	private final ObjectMapper objectMapper;
	private final PathResolver pathResolver;

	public LongVoteCastReturnCodesAllowListsPayloadFileRepository(final ObjectMapper objectMapper, final PathResolver pathResolver) {
		this.objectMapper = objectMapper;
		this.pathResolver = pathResolver;
	}

	/**
	 * Persists a long vote cast return codes allow lists payload to the file system.
	 *
	 * @param longVoteCastReturnCodesAllowListsPayload the vote cast return codes allow lists payload to persist. Must be non-null.
	 * @return the path where the vote cast return codes allow lists payload has been successfully persisted.
	 * @throws NullPointerException if {@code longVoteCastReturnCodesAllowListsPayload} is null.
	 * @throws UncheckedIOException if the serialization of the vote cast return codes allow lists payload fails.
	 */
	public Path save(final LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload) {
		checkNotNull(longVoteCastReturnCodesAllowListsPayload);

		final String electionEventId = longVoteCastReturnCodesAllowListsPayload.getElectionEventId();

		final Path electionEventPath = pathResolver.resolveElectionEventPath(electionEventId);
		final Path payloadPath = electionEventPath.resolve(PAYLOAD_FILE_NAME);

		try {
			final byte[] payloadBytes = objectMapper.writeValueAsBytes(longVoteCastReturnCodesAllowListsPayload);

			final Path writePath = Files.write(payloadPath, payloadBytes);
			LOGGER.debug("Successfully persisted vote cast return codes allow lists payload. [electionEventId: {}, path: {}]", electionEventId,
					payloadPath);

			return writePath;
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to serialize vote cast return codes allow lists payload. [electionEventId: %s, path: %s]", electionEventId,
							payloadPath), e);
		}
	}

	/**
	 * Checks if the long vote cast return codes allow lists payload file exists for the given {@code electionEventId}.
	 *
	 * @param electionEventId the election event id to check. Must be non-null and a valid UUID.
	 * @return {@code true} if the vote cast return codes allow lists payload file exists, {@code false} otherwise.
	 * @throws FailedValidationException if {@code electionEventId} is null or not a valid UUID.
	 */
	public boolean existsById(final String electionEventId) {
		validateUUID(electionEventId);

		final Path electionEventPath = pathResolver.resolveElectionEventPath(electionEventId);
		final Path payloadPath = electionEventPath.resolve(PAYLOAD_FILE_NAME);
		LOGGER.debug("Checking vote cast return codes allow lists payload file existence. [electionEventId: {}, path: {}]", electionEventId,
				payloadPath);

		return Files.exists(payloadPath);
	}

	/**
	 * Retrieves from the file system a long vote cast return codes allow lists payload by election event id.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @return the vote cast return codes allow lists payload with the given id or {@link Optional#empty} if none found.
	 * @throws FailedValidationException if {@code electionEventId} is null or not a valid UUID.
	 * @throws UncheckedIOException      if the deserialization of the vote cast return codes allow lists payload fails.
	 */
	public Optional<LongVoteCastReturnCodesAllowListsPayload> findById(final String electionEventId) {
		validateUUID(electionEventId);

		final Path resolveElectionEventPath = pathResolver.resolveElectionEventPath(electionEventId);
		final Path payloadPath = resolveElectionEventPath.resolve(PAYLOAD_FILE_NAME);

		if (!Files.exists(payloadPath)) {
			LOGGER.debug("Requested vote cast return codes allow lists payload does not exist. [electionEventId: {}, path: {}]", electionEventId,
					payloadPath);
			return Optional.empty();
		}

		try {
			return Optional.of(objectMapper.readValue(payloadPath.toFile(), LongVoteCastReturnCodesAllowListsPayload.class));
		} catch (final IOException e) {
			throw new UncheckedIOException(
					String.format("Failed to deserialize vote cast return codes allow lists payload. [electionEventId: %s, path: %s]",
							electionEventId, payloadPath), e);
		}
	}

}
