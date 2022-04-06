/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.votingserver.messagebrokerorchestrator.configuration.setupvoting;

import static ch.post.it.evoting.domain.SharedQueue.GEN_KEYS_CCR_REQUEST_PATTERN;

import java.io.UncheckedIOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.distributedprocessing.commands.CommandId;
import ch.post.it.evoting.distributedprocessing.commands.CommandService;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.configuration.ControlComponentKeyGenerationRequestPayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.MessageBrokerOrchestratorApplication;

@Component
public class KeyGenerationProducer {

	private static final Logger LOGGER = LoggerFactory.getLogger(KeyGenerationProducer.class);

	private static final String RABBITMQ_EXCHANGE = "evoting-exchange";

	private final RabbitTemplate rabbitTemplate;
	private final ObjectMapper objectMapper;
	private final CommandService commandService;

	public KeyGenerationProducer(final RabbitTemplate rabbitTemplate, final ObjectMapper objectMapper, final CommandService commandService) {
		this.rabbitTemplate = rabbitTemplate;
		this.objectMapper = objectMapper;
		this.commandService = commandService;
	}

	void send(final String contextId, final Context context, final String correlationId,
			final ControlComponentKeyGenerationRequestPayload controlComponentKeyGenerationRequestPayload) {

		if (commandService.isRequestForContextIdAndContextAlreadyPresent(contextId, context.toString())) {
			LOGGER.warn("Request already sent [contextId: {}, context: {}]", contextId, context);
		}

		MessageBrokerOrchestratorApplication.NODE_IDS
				.forEach(nodeId -> {
					byte[] payload;
					try {
						payload = objectMapper.writeValueAsBytes(controlComponentKeyGenerationRequestPayload);

						final CommandId commandId =
								new CommandId.Builder()
										.contextId(contextId)
										.context(context.toString())
										.correlationId(correlationId)
										.nodeId(nodeId).build();

						commandService.saveRequest(commandId, payload);
					} catch (final JsonProcessingException e) {
						throw new UncheckedIOException(e);
					}
					final MessageProperties messageProperties = new MessageProperties();
					messageProperties.setCorrelationId(correlationId);
					final Message message = new Message(payload, messageProperties);
					rabbitTemplate.send(RABBITMQ_EXCHANGE, GEN_KEYS_CCR_REQUEST_PATTERN + nodeId, message);
					LOGGER.debug("Message sent. [contextId: {}, context: {}, nodeId: {}]", contextId, context, nodeId);
				});
	}
}
