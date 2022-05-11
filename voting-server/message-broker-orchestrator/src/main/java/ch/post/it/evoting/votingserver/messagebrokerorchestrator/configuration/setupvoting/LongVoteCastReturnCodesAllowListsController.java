/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static ch.post.it.evoting.domain.SharedQueue.LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_REQUEST_PATTERN;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsResponsePayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.BroadcastCommand;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.voting.BroadcastCommandProducer;

@RestController
@RequestMapping("/api/v1/configuration/setupvoting")
public class LongVoteCastReturnCodesAllowListsController {
	private static final Logger LOGGER = LoggerFactory.getLogger(LongVoteCastReturnCodesAllowListsController.class);

	private final ObjectMapper objectMapper;
	private final BroadcastCommandProducer broadcastCommandProducer;

	public LongVoteCastReturnCodesAllowListsController(final ObjectMapper objectMapper, final BroadcastCommandProducer broadcastCommandProducer) {
		this.objectMapper = objectMapper;
		this.broadcastCommandProducer = broadcastCommandProducer;
	}

	@PostMapping("/longvotecastreturncodesallowlists/electionevent/{electionEventId}")
	public void uploadLongVoteCastReturnCodesAllowLists(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload)
			throws ExecutionException, InterruptedException, TimeoutException {

		validateUUID(electionEventId);
		final String correlationId = UUID.randomUUID().toString();

		LOGGER.info("Uploading long vote cast return codes allow lists... [contextId: {}, correlationId: {}]", electionEventId, correlationId);

		final BroadcastCommand<LongVoteCastReturnCodesAllowListsResponsePayload> broadcastCommand = new BroadcastCommand.Builder<LongVoteCastReturnCodesAllowListsResponsePayload>()
				.contextId(electionEventId)
				.context(Context.CONFIGURATION_SETUP_VOTING_LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS)
				.payload(longVoteCastReturnCodesAllowListsPayload)
				.pattern(LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_REQUEST_PATTERN)
				.deserialization(this::deserializePayload)
				.build();

		broadcastCommandProducer.sendMessagesAwaitingNotification(broadcastCommand);

		LOGGER.info("Successfully uploaded long vote cast return codes allow lists. [contextId: {}, correlationId: {}]", electionEventId,
				correlationId);
	}

	private LongVoteCastReturnCodesAllowListsResponsePayload deserializePayload(final byte[] payload) {
		try {
			return objectMapper.readValue(payload, LongVoteCastReturnCodesAllowListsResponsePayload.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
