/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.messagebrokerorchestrator.configuration.setupvoting;

import static ch.post.it.evoting.domain.SharedQueue.LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_RESPONSE_PATTERN;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.test.web.reactive.server.WebTestClient;

import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowList;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsResponsePayload;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.BroadcastIntegrationTestService;
import ch.post.it.evoting.votingserver.messagebrokerorchestrator.IntegrationTestSupport;

@DisplayName("A LongVoteCastReturnCodesAllowListsController")
class LongVoteCastReturnCodesAllowListsControllerIT extends IntegrationTestSupport {

	@Autowired
	BroadcastIntegrationTestService broadcastIntegrationTestService;

	@Autowired
	private WebTestClient webTestClient;

	@AfterEach
	void cleanUp() {
		broadcastIntegrationTestService.cleanUpMessageBrokerOrchestrator();
	}

	@Test
	@DisplayName("processing a request behaves as expected.")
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
					.expectStatus().isOk();
			webClientCountDownLatch.countDown();
		});

		broadcastIntegrationTestService.awaitBroadcastRequestsSaved(context, electionEventId, 10, SECONDS);

		broadcastIntegrationTestService.respondWith(LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_REQUEST_PATTERN, LONG_VOTE_CAST_RETURN_CODES_ALLOW_LISTS_RESPONSE_PATTERN,
				nodeId -> new LongVoteCastReturnCodesAllowListsResponsePayload(nodeId,
				electionEventId));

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
