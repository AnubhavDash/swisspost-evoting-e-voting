/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.clients.MessageBrokerOrchestratorClient;

@Service
public class LongVoteCastReturnCodesAllowListsUploadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesAllowListsUploadService.class);

	private final LongVoteCastReturnCodesAllowListsPayloadService longVoteCastReturnCodesAllowListsPayloadService;
	private final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient;

	public LongVoteCastReturnCodesAllowListsUploadService(
			final LongVoteCastReturnCodesAllowListsPayloadService longVoteCastReturnCodesAllowListsPayloadService,
			final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient) {
		this.longVoteCastReturnCodesAllowListsPayloadService = longVoteCastReturnCodesAllowListsPayloadService;
		this.messageBrokerOrchestratorClient = messageBrokerOrchestratorClient;
	}

	/**
	 * Uploads the long vote cast return codes allow lists payload corresponding to the given election event id to the control components through the
	 * message broker orchestrator. If the election event id is empty, the upload is not done.
	 *
	 * @param electionEventId the election event id. Must be non-null. If the election event id is not empty, it must be a valid UUID.
	 */
	public void upload(final String electionEventId) {
		checkNotNull(electionEventId);
		if (StringUtils.isBlank(electionEventId)) {
			LOGGER.info(
					"Blank election event id input for long vote cast return codes allow lists payload upload request. Returning without uploading.");
			return;
		}
		validateUUID(electionEventId);

		LOGGER.info("Uploading long vote cast return codes allow lists payload... [electionEventId: {}]", electionEventId);

		final Optional<LongVoteCastReturnCodesAllowListsPayload> optionalLongVoteCastReturnCodesAllowListsPayload =
				longVoteCastReturnCodesAllowListsPayloadService.load(electionEventId);

		if (!optionalLongVoteCastReturnCodesAllowListsPayload.isPresent()) {
			LOGGER.info(
					"Long vote cast return codes allow lists payload is not present for election event id. Returning without uploading. [electionEventId: {}].",
					electionEventId);
			return;
		}

		final boolean isUploaded = uploadLongVoteCastReturnCodesAllowListsPayload(optionalLongVoteCastReturnCodesAllowListsPayload.get());

		if (!isUploaded) {
			throw new IllegalStateException(
					String.format("Request for uploading long vote cast return codes allow lists failed. [electionEventId: %s]", electionEventId));
		}

		LOGGER.info("Successfully uploaded long vote cast return codes allow lists payload. [electionEventId: {}]", electionEventId);
	}

	private boolean uploadLongVoteCastReturnCodesAllowListsPayload(
			final LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload) {
		final String electionEventId = longVoteCastReturnCodesAllowListsPayload.getElectionEventId();

		final retrofit2.Response<Void> response;
		try {
			response = messageBrokerOrchestratorClient.uploadLongVoteCastReturnCodesAllowLists(electionEventId,
					longVoteCastReturnCodesAllowListsPayload).execute();
		} catch (IOException e) {
			throw new UncheckedIOException("Failed to communicate with message broker orchestrator.", e);
		}

		return response.isSuccessful();
	}

}
