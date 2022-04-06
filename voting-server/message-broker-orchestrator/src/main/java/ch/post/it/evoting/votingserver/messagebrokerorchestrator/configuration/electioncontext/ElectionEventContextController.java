/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.configuration.electioncontext;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;

import ch.post.it.evoting.distributedprocessing.commands.Command;
import ch.post.it.evoting.distributedprocessing.commands.CommandService;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.configuration.ElectionContextResponsePayload;
import ch.post.it.evoting.domain.configuration.ElectionEventContextPayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.MessageBrokerOrchestratorApplication;

@RestController
@RequestMapping("api/v1/configuration/electioncontext")
public class ElectionEventContextController {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionEventContextController.class);

	private final ObjectMapper objectMapper;
	private final CommandService commandService;
	private final Cache<String, CompletableFuture<String>> inFlightRequests;
	private final ElectionEventContextProducer electionEventContextProducer;

	@Value("${controller.completable.future.timeout.seconds}")
	private int controllerCompletableFutureTimeout;

	public ElectionEventContextController(
			final ObjectMapper objectMapper,
			final CommandService commandService,
			final Cache<String, CompletableFuture<String>> inFlightRequests,
			final ElectionEventContextProducer electionEventContextProducer) {
		this.electionEventContextProducer = electionEventContextProducer;
		this.inFlightRequests = inFlightRequests;
		this.commandService = commandService;
		this.objectMapper = objectMapper;
	}

	@PostMapping("/electionevent/{electionEventId}")
	public List<ElectionContextResponsePayload> getElectionContextPayloads(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final ElectionEventContextPayload electionEventContextPayload)
			throws ExecutionException, InterruptedException, TimeoutException {

		checkNotNull(electionEventId, "Election event Id must not be null");
		checkNotNull(electionEventContextPayload, "Election event context payload must not be null");
		final String correlationId = UUID.randomUUID().toString();

		LOGGER.info("Processing election event context. [electionEventId: {}, correlationId: {}]", electionEventId, correlationId);

		final CompletableFuture<String> completableFuture = new CompletableFuture<>();
		inFlightRequests.put(correlationId, completableFuture);

		final Context context = Context.CONFIGURATION_ELECTION_CONTEXT;
		electionEventContextProducer.send(electionEventId, context, correlationId, electionEventContextPayload);

		completableFuture.get(controllerCompletableFutureTimeout, TimeUnit.SECONDS);
		inFlightRequests.invalidate(correlationId);

		LOGGER.info("All nodes have completed their ElectionEventContext request. [electionEventId: {}, correlationId: {}]", electionEventId,
				correlationId);

		final List<Command> allMessagesWithCorrelationId = commandService.findAllCommandsWithResponsePayload(correlationId);
		if (allMessagesWithCorrelationId.size() != MessageBrokerOrchestratorApplication.NODE_IDS.size()) {
			throw new IllegalStateException(String.format("The number of node response is invalid. [expected: %s, actual: %s]",
					MessageBrokerOrchestratorApplication.NODE_IDS.size(), allMessagesWithCorrelationId.size()));
		}

		return allMessagesWithCorrelationId.stream()
				.map(Command::getResponsePayload)
				.map(this::deserializePayload)
				.collect(Collectors.toList());
	}

	private ElectionContextResponsePayload deserializePayload(final byte[] payload) {
		try {
			return objectMapper.readValue(payload, ElectionContextResponsePayload.class);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}