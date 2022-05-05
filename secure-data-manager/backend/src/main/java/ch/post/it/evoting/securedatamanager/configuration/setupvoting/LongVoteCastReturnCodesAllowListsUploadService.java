/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static ch.post.it.evoting.securedatamanager.commons.Constants.NODE_IDS;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.SignatureException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsResponsePayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.clients.MessageBrokerOrchestratorClient;

@Service
public class LongVoteCastReturnCodesAllowListsUploadService {

	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesAllowListsUploadService.class);

	private final LongVoteCastReturnCodesAllowListsPayloadService longVoteCastReturnCodesAllowListsPayloadService;
	private final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient;
	private final SignatureKeystoreService<Alias> signatureKeystoreService;

	public LongVoteCastReturnCodesAllowListsUploadService(
			final LongVoteCastReturnCodesAllowListsPayloadService longVoteCastReturnCodesAllowListsPayloadService,
			final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient,
			@Qualifier("keystoreServiceSdmConfig")
			final SignatureKeystoreService<Alias> signatureKeystoreService) {
		this.longVoteCastReturnCodesAllowListsPayloadService = longVoteCastReturnCodesAllowListsPayloadService;
		this.messageBrokerOrchestratorClient = messageBrokerOrchestratorClient;
		this.signatureKeystoreService = signatureKeystoreService;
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

		final List<LongVoteCastReturnCodesAllowListsResponsePayload> longVoteCastReturnCodesAllowListResponsePayloads =
				uploadLongVoteCastReturnCodesAllowListsPayload(optionalLongVoteCastReturnCodesAllowListsPayload.get());

		// Ensure we received all payloads corresponding to the node ids.
		final Set<Integer> payloadsNodeIds = longVoteCastReturnCodesAllowListResponsePayloads.stream()
				.map(LongVoteCastReturnCodesAllowListsResponsePayload::getNodeId)
				.collect(Collectors.toSet());
		if (!new HashSet<>(NODE_IDS).equals(payloadsNodeIds)) {
			throw new IllegalStateException(
					String.format("Invalid number of long vote cast return codes allow list response payloads. [required node ids: %s, found: %s]",
							NODE_IDS, payloadsNodeIds));
		}

		verifyPayloadsSignature(electionEventId, longVoteCastReturnCodesAllowListResponsePayloads);

		LOGGER.info("Successfully uploaded long vote cast return codes allow lists payload. [electionEventId: {}]", electionEventId);
	}

	private void verifyPayloadsSignature(final String electionEventId,
			final List<LongVoteCastReturnCodesAllowListsResponsePayload> longVoteCastReturnCodesAllowListResponsePayloads) {
		for (final LongVoteCastReturnCodesAllowListsResponsePayload payload : longVoteCastReturnCodesAllowListResponsePayloads) {
			final int nodeId = payload.getNodeId();

			try {
				final boolean isSignatureValid = signatureKeystoreService.verifySignature(Alias.getControlComponentByNodeId(nodeId), payload,
						ChannelSecurityContextData.longVoteCastReturnCodesAllowLists(electionEventId), payload.getSignature().getSignatureContents());

				if (!isSignatureValid) {
					throw new InvalidPayloadSignatureException(LongVoteCastReturnCodesAllowListsResponsePayload.class,
							String.format("[electionEventId: %s, nodeId: %s]", electionEventId, nodeId));
				}
			} catch (SignatureException e) {
				throw new IllegalStateException(
						String.format(
								"Cannot verify the signature of long vote cast return codes allow list response payload. [electionEventId: %s, nodeId: %s]",
								electionEventId, nodeId));
			}

			LOGGER.info("Successfully verified long vote cast return codes allow list response payload signature. [electionEventId: {}, nodeId: {}]",
					electionEventId, nodeId);
		}
	}

	private List<LongVoteCastReturnCodesAllowListsResponsePayload> uploadLongVoteCastReturnCodesAllowListsPayload(
			final LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload) {
		final String electionEventId = longVoteCastReturnCodesAllowListsPayload.getElectionEventId();

		final retrofit2.Response<List<LongVoteCastReturnCodesAllowListsResponsePayload>> response;
		try {
			response = messageBrokerOrchestratorClient.uploadLongVoteCastReturnCodesAllowLists(electionEventId,
					longVoteCastReturnCodesAllowListsPayload).execute();
		} catch (IOException e) {
			throw new UncheckedIOException("Failed to communicate with message broker orchestrator.", e);
		}

		if (!response.isSuccessful()) {
			throw new IllegalStateException(
					String.format("Request for uploading long vote cast return codes allow lists failed. [electionEventId: %s]", electionEventId));
		}

		final List<LongVoteCastReturnCodesAllowListsResponsePayload> longVoteCastReturnCodesAllowListsResponsePayloads = response.body();
		if (longVoteCastReturnCodesAllowListsResponsePayloads == null) {
			throw new IllegalStateException(
					String.format("Response body of uploading long vote cast return codes allow lists is absent. [electionEventId: %s]",
							electionEventId));
		}

		return longVoteCastReturnCodesAllowListsResponsePayloads;
	}

}
