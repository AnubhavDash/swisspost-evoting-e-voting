/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.configuration.setupvoting;

import static ch.post.it.evoting.domain.SharedQueue.LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_RESPONSE_PATTERN;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.testcontainers.shaded.org.awaitility.Awaitility.await;

import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import javax.transaction.Transactional;

import org.hamcrest.Matchers;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.distributedprocessing.commands.Command;
import ch.post.it.evoting.distributedprocessing.commands.CommandRepository;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowList;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsResponsePayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.IntegrationTestSupport;

@DisplayName("A LongVoteCastReturnCodesAllowListsController")
class LongVoteCastReturnCodesAllowListsControllerIT extends IntegrationTestSupport {

	private static ObjectMapper domainMapper;

	@Autowired
	private WebTestClient webTestClient;

	@Autowired
	private CommandRepository commandRepository;

	@Autowired
	private RabbitTemplate rabbitTemplate;

	@BeforeAll
	public static void setup() {
		domainMapper = DomainObjectMapper.getNewInstance();
	}

	@Test
	@DisplayName("processing a request behaves as expected.")
	@Transactional
	void process() throws InterruptedException {
		final Context context = Context.CONFIGURATION_SETUP_VOTING_LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS;
		final CountDownLatch webClientCountDownLatch = new CountDownLatch(1);
		final LongVoteCastReturnCodesAllowListsPayload payload = getLongVoteCastReturnCodesAllowListsPayload();
		final ExecutorService executorService = Executors.newFixedThreadPool(1, new CustomizableThreadFactory("http-pool-"));

		//send request to controller
		executorService.execute(() -> {
			webTestClient.post()
					.uri(uriBuilder -> uriBuilder
							.path("/api/v1/configuration/setupvoting/longvotecastreturncodesallowlists/electionevent/")
							.pathSegment(electionEventId)
							.build(1L))
					.accept(MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML)
					.bodyValue(payload)
					.exchange()
					.expectStatus().isOk()
					.expectBody()
					.jsonPath("$..electionEventId").hasJsonPath()
					.jsonPath("$..nodeId").value(Matchers.hasSize(4));
			webClientCountDownLatch.countDown();
		});

		await().atMost(10, SECONDS).until(() -> commandRepository.existsByContextIdAndContext(electionEventId, context.toString()));

		final Optional<Command> optionalCommand = commandRepository.findByContextIdAndContextAndNodeId(electionEventId, context.toString(), 1);
		assertTrue(optionalCommand.isPresent());

		final Command command = optionalCommand.get();
		final String correlationId = command.getCorrelationId();

		IntStream.rangeClosed(1, 4).forEach((nodeId) -> {
			final String requestQueue = LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_REQUEST_PATTERN + nodeId;
			rabbitTemplate.receive(requestQueue, 5000);

			final LongVoteCastReturnCodesAllowListsResponsePayload responseCCPayload = new LongVoteCastReturnCodesAllowListsResponsePayload(nodeId,
					electionEventId, new CryptoPrimitivesPayloadSignature("".getBytes(StandardCharsets.UTF_8), new X509Certificate[] {}));

			final MessageProperties messageProperties = new MessageProperties();
			messageProperties.setCorrelationId(correlationId);
			try {
				final byte[] payloadBytes = domainMapper.writeValueAsBytes(responseCCPayload);
				final Message message = new Message(payloadBytes, messageProperties);
				final String responseQueue = LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_RESPONSE_PATTERN + nodeId;
				rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, message);
			} catch (JsonProcessingException e) {
				throw new UncheckedIOException(e);
			}
		});

		assertTrue(webClientCountDownLatch.await(10, SECONDS));
	}

	@NotNull
	private LongVoteCastReturnCodesAllowListsPayload getLongVoteCastReturnCodesAllowListsPayload() {
		return new LongVoteCastReturnCodesAllowListsPayload(
				electionEventId,
				Arrays.asList(
						new LongVoteCastReturnCodesAllowList(CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase(),
								Arrays.asList("1", "2")),
						new LongVoteCastReturnCodesAllowList(CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase(),
								Arrays.asList("3", "4"))),
				new CryptoPrimitivesPayloadSignature("".getBytes(StandardCharsets.UTF_8), new X509Certificate[] {}));
	}
}
