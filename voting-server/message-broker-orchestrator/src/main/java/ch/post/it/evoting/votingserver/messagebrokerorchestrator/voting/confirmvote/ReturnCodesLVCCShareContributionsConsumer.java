/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.confirmvote;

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
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.voting.sendvote.LongReturnCodesShare;
import ch.post.it.evoting.domain.voting.sendvote.LongReturnCodesSharePayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.MessageBrokerOrchestratorApplication;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.aggregator.AggregatorService;

@Component
public class ReturnCodesLVCCShareContributionsConsumer {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReturnCodesLVCCShareContributionsConsumer.class);

	private final CommandService commandService;
	private final ObjectMapper objectMapper;
	private final AggregatorService aggregatorService;

	public ReturnCodesLVCCShareContributionsConsumer(final CommandService commandService, final ObjectMapper objectMapper,
			final AggregatorService aggregatorService) {
		this.commandService = commandService;
		this.objectMapper = objectMapper;
		this.aggregatorService = aggregatorService;
	}

	@Transactional
	@RabbitListener(queues = "#{queueNameResolver.get(\"CREATE_LVCC_SHARE_RESPONSE\")}")
	public void consumer(final Message message) throws IOException {

		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id should not be null");

		final byte[] encodedResponse = message.getBody();
		final LongReturnCodesSharePayload longReturnCodesSharePayload = objectMapper.readValue(encodedResponse, LongReturnCodesSharePayload.class);

		final LongReturnCodesShare longReturnCodesShare = longReturnCodesSharePayload.getLongReturnCodesShare();
		final ContextIds contextIds = new ContextIds(longReturnCodesShare.getElectionEventId(), longReturnCodesShare.getVerificationCardSetId(),
				longReturnCodesShare.getVerificationCardId());

		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();
		final Integer nodeId = longReturnCodesShare.getNodeId();

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));

		LOGGER.info("Received LVCC share calculation response [contextId: {}, correlationId: {}, nodeId: {}]", contextId, correlationId, nodeId);

		final CommandId commandId = new CommandId.Builder()
				.contextId(contextId)
				.context(Context.VOTING_RETURN_CODES_CREATE_LVCC_SHARE.toString())
				.correlationId(correlationId)
				.nodeId(nodeId)
				.build();
		commandService.saveResponse(commandId, encodedResponse);

		aggregatorService.notifyPartialResponseReceived(correlationId, contextId);
	}
}
