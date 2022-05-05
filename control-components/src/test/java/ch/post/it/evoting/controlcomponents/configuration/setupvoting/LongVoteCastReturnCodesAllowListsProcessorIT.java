/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.SignatureException;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.test.annotation.DirtiesContext;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.ElectionEventEntity;
import ch.post.it.evoting.controlcomponents.ElectionEventService;
import ch.post.it.evoting.controlcomponents.KeystoreRepository;
import ch.post.it.evoting.controlcomponents.TestDatabaseCleanUpService;
import ch.post.it.evoting.controlcomponents.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponents.VerificationCardSetService;
import ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeysService;
import ch.post.it.evoting.controlcomponents.voting.VotingIntegrationTestBase;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.domain.election.CombinedCorrectnessInformation;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowList;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsResponsePayload;

@DisplayName("A LongVoteCastReturnCodesAllowListsProcessor consuming")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class LongVoteCastReturnCodesAllowListsProcessorIT extends VotingIntegrationTestBase {

	private static final List<String> verificationCardSetIds = Arrays.asList(CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase(),
			CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase(),
			CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase());

	private static LongVoteCastReturnCodesAllowListsPayload signedLongVoteCastReturnCodesAllowListsPayload;

	@Autowired
	private RabbitTemplate rabbitTemplate;

	@Autowired
	private ObjectMapper objectMapper;

	@SpyBean
	private LongVoteCastReturnCodesAllowListsProcessor longVoteCastReturnCodesAllowListsProcessor;

	@SpyBean
	private LongVoteCastReturnCodesAllowListService longVoteCastReturnCodesAllowListService;

	@BeforeAll
	static void setUpAll(
			@Autowired
			final ElectionEventService electionEventService,
			@Autowired
			final VerificationCardSetService verificationCardSetService,
			@Autowired
			final ElectionSigningKeysService electionSigningKeysService,
			@Autowired
			final KeystoreRepository repository,
			@Autowired
			final HashService hashService) throws KeyManagementException, SignatureException, IOException {

		// Save election event.
		final ElectionEventEntity electionEventEntity = electionEventService.save(electionEventId, GroupTestData.getGqGroup());

		// Save verification card sets.
		for (final String verificationCardSetId : verificationCardSetIds) {
			final VerificationCardSetEntity verificationCardSetEntity = new VerificationCardSetEntity(verificationCardSetId, electionEventEntity);
			verificationCardSetEntity.setPartialChoiceReturnCodesAllowList(Collections.emptyList());
			verificationCardSetEntity.setCombinedCorrectnessInformation(new CombinedCorrectnessInformation(Collections.emptyList()));
			verificationCardSetService.save(verificationCardSetEntity);
		}

		// Request payload.
		final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists = verificationCardSetIds.stream()
				.map(e -> new LongVoteCastReturnCodesAllowList(e, Collections.singletonList("singleElement")))
				.collect(Collectors.toList());
		signedLongVoteCastReturnCodesAllowListsPayload =
				new LongVoteCastReturnCodesAllowListsPayload(electionEventId, longVoteCastReturnCodesAllowLists);
		final SignatureKeystoreService<Alias> sdmSignatureKeystoreService = new SignatureKeystoreService<>(repository.getKeyStore(), "JKS",
				repository.getKeystorePassword(), Alias.SDM_CONFIG, hashService);
		final byte[] signature = sdmSignatureKeystoreService.generateSignature(signedLongVoteCastReturnCodesAllowListsPayload,
				ChannelSecurityContextData.longVoteCastReturnCodesAllowLists(electionEventId));
		signedLongVoteCastReturnCodesAllowListsPayload.setSignature(new CryptoPrimitivesPayloadSignature(signature, null));

		final ZonedDateTime validFrom = ZonedDateTime.now();
		final ZonedDateTime validTo = validFrom.plusSeconds(1);

		electionSigningKeysService.createElectionSigningKeys(electionEventId, validFrom, validTo);
	}

	@AfterAll
	static void cleanUp(
			@Autowired
			final TestDatabaseCleanUpService testDatabaseCleanUpService) {

		testDatabaseCleanUpService.cleanUp();
	}

	@Test
	@DisplayName("a longVoteCastReturnCodesAllowListsPayload saves the lists in the database and returns a response.")
	void request() throws IOException {

		final byte[] longVoteCastReturnCodesAllowListsPayloadBytes = objectMapper.writeValueAsBytes(signedLongVoteCastReturnCodesAllowListsPayload);

		final MessageProperties messageProperties = new MessageProperties();
		final String correlationId = UUID.randomUUID().toString();
		messageProperties.setCorrelationId(correlationId);

		// Sends a request to the processor.
		final Message message = new Message(longVoteCastReturnCodesAllowListsPayloadBytes, messageProperties);
		rabbitTemplate.send(RABBITMQ_EXCHANGE, LONG_VOTE_CAST_RETURN_CODES_LIST_REQUEST_QUEUE, message);

		// Collects the response of the processor.
		final Message responseMessage = rabbitTemplate.receive(LONG_VOTE_CAST_RETURN_CODES_LIST_RESPONSE_QUEUE, 5000);

		assertNotNull(responseMessage);
		assertEquals(correlationId, responseMessage.getMessageProperties().getCorrelationId());

		verify(longVoteCastReturnCodesAllowListsProcessor, after(5000).times(1)).onMessage(any());
		verify(longVoteCastReturnCodesAllowListService, times(1)).save(any());

		for (final String verificationCardSetId : verificationCardSetIds) {
			assertNotNull(longVoteCastReturnCodesAllowListService.getLongVoteCastReturnCodesAllowList(verificationCardSetId));
		}

		final LongVoteCastReturnCodesAllowListsResponsePayload longVoteCastReturnCodesAllowListsResponsePayload =
				objectMapper.readValue(responseMessage.getBody(), LongVoteCastReturnCodesAllowListsResponsePayload.class);

		assertEquals(1, longVoteCastReturnCodesAllowListsResponsePayload.getNodeId());
		assertEquals(electionEventId, longVoteCastReturnCodesAllowListsResponsePayload.getElectionEventId());
		assertNotNull(longVoteCastReturnCodesAllowListsResponsePayload.getSignature());
	}
}
