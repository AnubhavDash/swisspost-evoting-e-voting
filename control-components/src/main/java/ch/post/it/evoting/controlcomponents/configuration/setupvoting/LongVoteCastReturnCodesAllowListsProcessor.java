/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.setupvoting;

import static ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static ch.post.it.evoting.domain.SharedQueue.LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_RESPONSE_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.KeyManagementException;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap;
import ch.post.it.evoting.controlcomponents.CryptolibPayloadSignatureService;
import ch.post.it.evoting.controlcomponents.ExactlyOnceProcessor;
import ch.post.it.evoting.controlcomponents.ExactlyOnceTask;
import ch.post.it.evoting.controlcomponents.Messages;
import ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeys;
import ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeysService;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsResponsePayload;
import ch.post.it.evoting.domain.election.model.messaging.PayloadSignatureException;

@Service
public class LongVoteCastReturnCodesAllowListsProcessor {

	public static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesAllowListsProcessor.class);

	private final ObjectMapper objectMapper;
	private final RabbitTemplate rabbitTemplate;
	private final LongVoteCastReturnCodesAllowListService longVoteCastCodeAllowListService;
	private final ExactlyOnceProcessor exactlyOnceProcessor;
	private final ElectionSigningKeysService electionSigningKeysService;
	private final CryptolibPayloadSignatureService payloadSignatureService;

	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	public LongVoteCastReturnCodesAllowListsProcessor(final ObjectMapper objectMapper, final RabbitTemplate rabbitTemplate,
			final LongVoteCastReturnCodesAllowListService longVoteCastCodeAllowListService, final ExactlyOnceProcessor exactlyOnceProcessor,
			final ElectionSigningKeysService electionSigningKeysService, final CryptolibPayloadSignatureService payloadSignatureService) {

		this.objectMapper = objectMapper;
		this.rabbitTemplate = rabbitTemplate;
		this.longVoteCastCodeAllowListService = longVoteCastCodeAllowListService;
		this.exactlyOnceProcessor = exactlyOnceProcessor;
		this.electionSigningKeysService = electionSigningKeysService;
		this.payloadSignatureService = payloadSignatureService;
	}

	@PostConstruct
	public void initQueue() {
		responseQueue = String.format("%s%s", LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_RESPONSE_PATTERN, nodeId);
	}

	@RabbitListener(queues = LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_REQUEST_PATTERN + "${nodeID}", id =
			ControlComponentsApplicationBootstrap.CHOICE_CODES_CONTAINER_PREFIX
					+ ".setup-voting.longVoteCastReturnCodesAllowList.request.queue", autoStartup = "false")
	public void onMessage(final Message message) throws IOException {
		checkNotNull(message);
		checkNotNull(message.getMessageProperties());

		final String correlationId = checkNotNull(message.getMessageProperties().getCorrelationId());
		final byte[] messageBytes = checkNotNull(message.getBody());

		final LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload = objectMapper.readValue(messageBytes,
				LongVoteCastReturnCodesAllowListsPayload.class);

		verifyPayloadSignature(longVoteCastReturnCodesAllowListsPayload);

		final String electionEventId = longVoteCastReturnCodesAllowListsPayload.getElectionEventId();
		LOGGER.info("Received long vote cast return codes allow list request. [electionEventId: {}, correlationId: {}, nodeId: {}]", electionEventId,
				correlationId, nodeId);

		final ExactlyOnceTask exactlyOnceTask = new ExactlyOnceTask.Builder().setCorrelationId(correlationId).setContextId(electionEventId)
				.setContext(Context.CONFIGURATION_SETUP_VOTING_LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS.toString())
				.setTask(() -> createLongVoteCastReturnCodesAllowListResponse(longVoteCastReturnCodesAllowListsPayload))
				.setRequestContent(messageBytes)
				.build();
		final byte[] payloadBytes = exactlyOnceProcessor.process(exactlyOnceTask);

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, responseMessage);

		LOGGER.info("Long vote cast return codes allow lists response sent. [electionEventId: {}]", electionEventId);
	}

	private void verifyPayloadSignature(final LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload) {
		final CryptoPrimitivesPayloadSignature signature = longVoteCastReturnCodesAllowListsPayload.getSignature();
		if (signature == null) {
			final String electionEventId = longVoteCastReturnCodesAllowListsPayload.getElectionEventId();
			throw new InvalidPayloadSignatureException(LongVoteCastReturnCodesAllowListsPayload.class,
					String.format("[electionEventId: %s]", electionEventId));
		}
	}

	private byte[] createLongVoteCastReturnCodesAllowListResponse(final LongVoteCastReturnCodesAllowListsPayload longVoteCastCodeAllowListsPayload) {
		final String electionEventId = longVoteCastCodeAllowListsPayload.getElectionEventId();

		longVoteCastCodeAllowListService.save(longVoteCastCodeAllowListsPayload.getLongVoteCastReturnCodesAllowLists());

		LOGGER.info("Saved long vote return codes code allow lists. [electionEventId: {}]", electionEventId);

		final ElectionSigningKeys electionSigningKeys;
		try {
			electionSigningKeys = electionSigningKeysService.getElectionSigningKeys(electionEventId);
		} catch (KeyManagementException e) {
			throw new IllegalStateException(String.format("Could not retrieve election signing keys. [electionEventId: %s]", electionEventId));
		}

		final PrivateKey signingKey = electionSigningKeys.privateKey();
		final X509Certificate[] certificateChain = electionSigningKeys.certificateChain();

		final LongVoteCastReturnCodesAllowListsResponsePayload signedLongVoteCastReturnCodesAllowListsResponsePayload;
		try {
			signedLongVoteCastReturnCodesAllowListsResponsePayload = payloadSignatureService.sign(
					new LongVoteCastReturnCodesAllowListsResponsePayload(nodeId, electionEventId), signingKey, certificateChain);
		} catch (final PayloadSignatureException e) {
			throw new IllegalStateException(
					String.format("Could not sign long vote cast return codes allow lists response payload. [electionEventId: %s]",
							electionEventId));
		}

		LOGGER.info("Successfully signed long vote cast return codes allow lists response payload. [electionEventId: {}]", electionEventId);

		try {
			return objectMapper.writeValueAsBytes(signedLongVoteCastReturnCodesAllowListsResponsePayload);
		} catch (JsonProcessingException e) {
			throw new UncheckedIOException(
					String.format("Could not serialize long vote cast return codes allow lists response payload. [electionEventId: %s]",
							electionEventId), e);
		}
	}

}
