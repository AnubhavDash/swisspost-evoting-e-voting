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
import java.security.SignatureException;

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
import ch.post.it.evoting.controlcomponents.ExactlyOnceProcessor;
import ch.post.it.evoting.controlcomponents.ExactlyOnceTask;
import ch.post.it.evoting.controlcomponents.Messages;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsResponsePayload;

@Service
public class LongVoteCastReturnCodesAllowListsProcessor {

	public static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesAllowListsProcessor.class);

	private final ObjectMapper objectMapper;
	private final RabbitTemplate rabbitTemplate;
	private final LongVoteCastReturnCodesAllowListService longVoteCastCodeAllowListService;
	private final ExactlyOnceProcessor exactlyOnceProcessor;
	private final SignatureKeystoreService<Alias> signatureKeystoreService;

	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	public LongVoteCastReturnCodesAllowListsProcessor(final ObjectMapper objectMapper, final RabbitTemplate rabbitTemplate,
			final LongVoteCastReturnCodesAllowListService longVoteCastCodeAllowListService, final ExactlyOnceProcessor exactlyOnceProcessor,
			final SignatureKeystoreService<Alias> signatureKeystoreService) {

		this.objectMapper = objectMapper;
		this.rabbitTemplate = rabbitTemplate;
		this.longVoteCastCodeAllowListService = longVoteCastCodeAllowListService;
		this.exactlyOnceProcessor = exactlyOnceProcessor;
		this.signatureKeystoreService = signatureKeystoreService;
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

		final String electionEventId = longVoteCastReturnCodesAllowListsPayload.getElectionEventId();
		LOGGER.info("Received long vote cast return codes allow lists request. [electionEventId: {}, correlationId: {}, nodeId: {}]", electionEventId,
				correlationId, nodeId);

		verifyPayloadSignature(longVoteCastReturnCodesAllowListsPayload);

		final ExactlyOnceTask exactlyOnceTask = new ExactlyOnceTask.Builder().setCorrelationId(correlationId).setContextId(electionEventId)
				.setContext(Context.CONFIGURATION_SETUP_VOTING_LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS.toString())
				.setTask(() -> createLongVoteCastReturnCodesAllowListResponse(longVoteCastReturnCodesAllowListsPayload))
				.setRequestContent(messageBytes)
				.build();
		final byte[] payloadBytes = exactlyOnceProcessor.process(exactlyOnceTask);

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, responseMessage);

		LOGGER.info("Long vote cast return codes allow lists response sent. [electionEventId: {}, nodeId: {}]", electionEventId, nodeId);
	}

	private void verifyPayloadSignature(final LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload) {
		final String electionEventId = longVoteCastReturnCodesAllowListsPayload.getElectionEventId();
		final CryptoPrimitivesPayloadSignature signature = longVoteCastReturnCodesAllowListsPayload.getSignature();

		if (signature == null) {
			throw new IllegalStateException(String.format(
					"The signature of long vote cast return codes allow lists payload is null. [electionEventId: %s, nodeId: %s]",
					electionEventId, nodeId));
		}

		try {
			boolean isSignatureValid = signatureKeystoreService.verifySignature(Alias.SDM_CONFIG, longVoteCastReturnCodesAllowListsPayload,
					ChannelSecurityContextData.longVoteCastReturnCodesAllowLists(electionEventId), signature.getSignatureContents());

			if (!isSignatureValid) {
				throw new InvalidPayloadSignatureException(LongVoteCastReturnCodesAllowListsPayload.class,
						String.format("[electionEventId: %s, nodeId: %s]", electionEventId, nodeId));
			}
		} catch (SignatureException e) {
			throw new IllegalStateException(
					String.format("Cannot verify the signature of long vote cast return codes allow lists payload. [electionEventId: %s, nodeId: %s]",
							electionEventId, nodeId), e);
		}

		LOGGER.info("Successfully verified long vote cast return codes allow lists payload signature. [electionEventId: {}, nodeId: {}]",
				electionEventId, nodeId);
	}

	private byte[] createLongVoteCastReturnCodesAllowListResponse(final LongVoteCastReturnCodesAllowListsPayload longVoteCastCodeAllowListsPayload) {
		final String electionEventId = longVoteCastCodeAllowListsPayload.getElectionEventId();

		longVoteCastCodeAllowListService.save(longVoteCastCodeAllowListsPayload.getLongVoteCastReturnCodesAllowLists());

		LOGGER.info("Saved long vote return codes code allow lists. [electionEventId: {}, nodeId: {}]", electionEventId, nodeId);

		final LongVoteCastReturnCodesAllowListsResponsePayload longVoteCastReturnCodesAllowListsResponsePayload =
				new LongVoteCastReturnCodesAllowListsResponsePayload(nodeId, electionEventId);

		try {
			final byte[] signature = signatureKeystoreService.generateSignature(longVoteCastReturnCodesAllowListsResponsePayload,
					ChannelSecurityContextData.longVoteCastReturnCodesAllowLists(electionEventId));
			longVoteCastReturnCodesAllowListsResponsePayload.setSignature(new CryptoPrimitivesPayloadSignature(signature, null));
		} catch (SignatureException e) {
			throw new IllegalStateException(
					String.format("Could not sign long vote cast return codes allow lists response payload. [electionEventId: %s, nodeId: %s]",
							electionEventId, nodeId));
		}

		LOGGER.info("Successfully signed long vote cast return codes allow lists response payload. [electionEventId: {}, nodeId: {}]",
				electionEventId, nodeId);

		try {
			return objectMapper.writeValueAsBytes(longVoteCastReturnCodesAllowListsResponsePayload);
		} catch (JsonProcessingException e) {
			throw new UncheckedIOException(
					String.format("Could not serialize long vote cast return codes allow lists response payload. [electionEventId: %s, nodeId: %s]",
							electionEventId, nodeId), e);
		}
	}

}
