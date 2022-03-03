/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.sendvote;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.distributedprocessing.commands.CommandId;
import ch.post.it.evoting.distributedprocessing.commands.CommandService;
import ch.post.it.evoting.domain.returncodes.Context;
import ch.post.it.evoting.domain.returncodes.ContextIds;
import ch.post.it.evoting.domain.returncodes.LongReturnCodesShare;
import ch.post.it.evoting.domain.returncodes.LongReturnCodesSharePayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.aggregator.AggregatorService;

@Component
public class ReturnCodesLCCShareContributionsConsumer {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesLCCShareContributionsConsumer.class);

	private final CommandService commandService;
	private final ObjectMapper objectMapper;
	private final AggregatorService aggregatorService;

	public ReturnCodesLCCShareContributionsConsumer(final CommandService commandService, final ObjectMapper objectMapper,
			final AggregatorService aggregatorService) {
		this.commandService = commandService;
		this.objectMapper = objectMapper;
		this.aggregatorService = aggregatorService;
	}

	@Transactional
	@RabbitListener(queues = "#{queueNameResolver.get(\"CREATE_LCC_SHARE_RESPONSE\")}")
	public void consumer(final Message message) throws IOException {

		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id should not be null");

		final byte[] encodedResponse = message.getBody();
		final LongReturnCodesSharePayload longReturnCodesSharePayload = objectMapper.readValue(encodedResponse,
				LongReturnCodesSharePayload.class);

		final LongReturnCodesShare longReturnCodesShare = longReturnCodesSharePayload.getLongReturnCodesShare();
		final ContextIds contextIds = new ContextIds(longReturnCodesShare.getElectionEventId(), longReturnCodesShare.getVerificationCardSetId(),
				longReturnCodesShare.getVerificationCardId());

		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();
		final Integer nodeId = longReturnCodesShare.getNodeId();

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));

		LOGGER.info("Received LCC share calculation response [contextId: {}, correlationId: {}, nodeId: {}]", contextId, correlationId, nodeId);

		final CommandId commandId = new CommandId()
				.setContextId(contextId)
				.setContext(Context.VOTING_RETURN_CODES_CREATE_LCC_SHARE.toString())
				.setCorrelationId(correlationId)
				.setNodeId(nodeId)
				.createCommandId();
		commandService.saveResponse(commandId, encodedResponse);

		aggregatorService.notifyPartialResponseReceived(correlationId, contextId);
	}
}
