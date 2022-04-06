/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.votingserver.messagebrokerorchestrator.configuration.setupvoting;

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
import ch.post.it.evoting.domain.configuration.ControlComponentKeyGenerationRequestPayload;
import ch.post.it.evoting.domain.configuration.ControlComponentPublicKeysPayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.MessageBrokerOrchestratorApplication;

@RestController
@RequestMapping("/api/v1/configuration/setupvoting")
public class KeyGenerationController {

	private static final Logger LOGGER = LoggerFactory.getLogger(KeyGenerationController.class);

	private final ObjectMapper objectMapper;
	private final CommandService commandService;
	private final Cache<String, CompletableFuture<String>> inFlightRequests;
	private final KeyGenerationProducer controlComponentKeyGenerationProducer;

	@Value("${controller.completable.future.timeout.seconds}")
	private int controllerCompletableFutureTimeout;

	public KeyGenerationController(
			final ObjectMapper objectMapper,
			final CommandService commandService,
			final Cache<String, CompletableFuture<String>> inFlightRequests,
			final KeyGenerationProducer controlComponentKeyGenerationProducer) {
		this.controlComponentKeyGenerationProducer = controlComponentKeyGenerationProducer;
		this.inFlightRequests = inFlightRequests;
		this.commandService = commandService;
		this.objectMapper = objectMapper;
	}

	@PostMapping("/keygeneration/electionevent/{electionEventId}")
	public List<ControlComponentPublicKeysPayload> getKeyGenerations(
			@PathVariable
			final String electionEventId,
			@RequestBody
			final ControlComponentKeyGenerationRequestPayload controlComponentKeyGenerationRequestPayload)
			throws ExecutionException, InterruptedException, TimeoutException {

		checkNotNull(electionEventId, "Election event Id must not be null");
		checkNotNull(controlComponentKeyGenerationRequestPayload, "Key generation payload must not be null");
		final String correlationId = UUID.randomUUID().toString();

		final String contextId = electionEventId;
		LOGGER.info("Processing Key Generation calculation. [contextId: {}, correlationId: {}]", contextId, correlationId);

		final CompletableFuture<String> completableFuture = new CompletableFuture<>();
		inFlightRequests.put(correlationId, completableFuture);

		final Context context = Context.CONFIGURATION_RETURN_CODES_GEN_KEYS_CCR;
		controlComponentKeyGenerationProducer.send(contextId, context, correlationId, controlComponentKeyGenerationRequestPayload);

		completableFuture.get(controllerCompletableFutureTimeout, TimeUnit.SECONDS);
		inFlightRequests.invalidate(correlationId);

		LOGGER.info("All nodes have completed their Key Generation calculations. [contextId: {}, correlationId: {}]", contextId, correlationId);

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

	private ControlComponentPublicKeysPayload deserializePayload(final byte[] payload) {
		try {
			return objectMapper.readValue(payload, ControlComponentPublicKeysPayload.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
