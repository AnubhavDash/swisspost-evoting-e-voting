/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.securitylevel.SecurityLevel;
import ch.post.it.evoting.cryptoprimitives.securitylevel.SecurityLevelConfig;
import ch.post.it.evoting.domain.configuration.ElectionContextResponsePayload;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;
import ch.post.it.evoting.domain.configuration.ElectionEventContextPayload;
import ch.post.it.evoting.domain.election.VoteVerificationContextData;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.DuplicateEntryException;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.ResourceNotFoundException;
import ch.post.it.evoting.votingserver.voteverification.domain.common.VotingClientPublicKeys;
import ch.post.it.evoting.votingserver.voteverification.domain.model.content.VerificationContent;
import ch.post.it.evoting.votingserver.voteverification.domain.model.content.VerificationContentRepository;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventContextEntity;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventContextRepository;
import ch.post.it.evoting.votingserver.voteverification.infrastructure.remote.MessageBrokerOrchestratorClient;

import retrofit2.Call;
import retrofit2.Response;

@DisplayName("ElectionEventContextServiceTest")
class ElectionEventContextServiceTest {

	private static final ObjectMapper objectMapper = mock(ObjectMapper.class);
	private static final ElectionEventContextRepository electionEventContextRepository = mock(ElectionEventContextRepository.class);
	private static final VerificationContentRepository verificationContentRepository = mock(VerificationContentRepository.class);
	private static final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient = mock(MessageBrokerOrchestratorClient.class);

	private static ElectionEventContextService electionEventContextService;
	private static ElectionEventContextPayload electionEventContextPayload;
	private static List<ElectionContextResponsePayload> electionContextResponsePayloads;
	private static ElectionEventContext electionEventContext;
	private static String tenantId;
	private static String electionEventId;
	private static String verificationCardSetId;

	@BeforeAll
	static void setUpAll() throws IOException, ResourceNotFoundException {
		final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
		final URL electionContextPayloadUrl = ElectionEventContextServiceTest.class.getResource(
				"/electionEventContextServiceTest/election-event-context-payload.json");
		final URL electionContextResponsePayloadUrl = ElectionEventContextServiceTest.class.getResource(
				"/electionEventContextServiceTest/election-context-response-payloads.json");
		try (MockedStatic<SecurityLevelConfig> mockedSecurityLevel = mockStatic(SecurityLevelConfig.class)) {
			mockedSecurityLevel.when(SecurityLevelConfig::getSystemSecurityLevel).thenReturn(SecurityLevel.TESTING_ONLY);
			electionEventContextPayload = mapper.readValue(electionContextPayloadUrl, ElectionEventContextPayload.class);
			electionContextResponsePayloads = Arrays.asList(
					mapper.readValue(electionContextResponsePayloadUrl, ElectionContextResponsePayload[].class));
		}
		electionEventContext = electionEventContextPayload.getElectionEventContext();
		electionEventId = electionEventContextPayload.getElectionEventContext().getElectionEventId();
		tenantId = "100";
		verificationCardSetId = electionEventContext.getVerificationCardSetContexts().get(0).getVerificationCardSetId();
		electionEventContextService = new ElectionEventContextService(mapper, electionEventContextRepository, verificationContentRepository,
				messageBrokerOrchestratorClient);

		final ElectionEventContextEntity electionEventContextEntity = new ElectionEventContextEntity();
		electionEventContextEntity.setElectionEventId(electionEventId);
		electionEventContextEntity.setElectionPublicKey(mapper.writeValueAsBytes(electionEventContext.getElectionPublicKey()));
		electionEventContextEntity.setChoiceReturnCodesEncryptionPublicKey(
				mapper.writeValueAsBytes(electionEventContext.getChoiceReturnCodesEncryptionPublicKey()));
		when(electionEventContextRepository.findByElectionEventId(electionEventId)).thenReturn(electionEventContextEntity);

		final URL voteVerificationContextDataUrl = ElectionEventContextServiceTest.class.getResource(
				"/electionEventContextServiceTest/voteVerificationContextData.json");
		final VoteVerificationContextData voteVerificationContextData = mapper.readValue(voteVerificationContextDataUrl,
				VoteVerificationContextData.class);
		final VerificationContent verificationContent = new VerificationContent();
		verificationContent.setJson(mapper.writeValueAsString(voteVerificationContextData));
		when(verificationContentRepository.findByTenantIdElectionEventIdVerificationCardSetId(any(), any(),
				any())).thenReturn(verificationContent);
	}

	@Test
	@DisplayName("Saving with null parameters throws NullPointerException")
	void savingNullThrows() {
		assertThrows(NullPointerException.class, () -> electionEventContextService.saveElectionEventContext(null));
	}

	@Test
	@DisplayName("Saving an already saved election event context throws DuplicateEntryException")
	void savingDuplicateThrows() throws DuplicateEntryException {
		when(electionEventContextRepository.save(any())).thenThrow(DuplicateEntryException.class);
		assertThrows(DuplicateEntryException.class, () -> electionEventContextService.saveElectionEventContext(electionEventContextPayload));
	}

	@Test
	@DisplayName("Failed serialization of an election event context throws UncheckedIOException")
	void savingElectionEventContextFailedToSerializeThrows() throws JsonProcessingException {
		electionEventContextService = new ElectionEventContextService(objectMapper, electionEventContextRepository, verificationContentRepository,
				messageBrokerOrchestratorClient);
		when(objectMapper.writeValueAsBytes(any())).thenThrow(JsonProcessingException.class);
		final UncheckedIOException exception = assertThrows(UncheckedIOException.class,
				() -> electionEventContextService.saveElectionEventContext(electionEventContextPayload));
		assertEquals("Failed to serialize election event context.", exception.getMessage());
	}

	@Test
	@DisplayName("Saving a valid election event context does not throw")
	void savingValidElectionEventContextDoesNotThrow() throws IOException, DuplicateEntryException {
		final Response<List<ElectionContextResponsePayload>> electionContextResponsePayloadsSuccess = Response.success(
				electionContextResponsePayloads);
		final Call<List<ElectionContextResponsePayload>> callMockElectionContextResponsePayloads = (Call<List<ElectionContextResponsePayload>>) mock(
				Call.class);
		when(callMockElectionContextResponsePayloads.execute()).thenReturn(electionContextResponsePayloadsSuccess);
		when(messageBrokerOrchestratorClient.saveElectionEventContext(any(), any())).thenReturn(callMockElectionContextResponsePayloads);

		final List<ElectionContextResponsePayload> result = assertDoesNotThrow(
				() -> electionEventContextService.saveElectionEventContext(electionEventContextPayload));

		verify(electionEventContextRepository, times(1)).save(any());
		verify(messageBrokerOrchestratorClient, times(1)).saveElectionEventContext(any(), any());
		assertEquals(electionContextResponsePayloads, result);
	}

	@Test
	@DisplayName("Retrieving the voting client public keys with invalid IDs throws")
	void retrievingInvalidIdsThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> electionEventContextService.getVotingClientPublicKeys(null, electionEventId, verificationCardSetId)),
				() -> assertThrows(NullPointerException.class,
						() -> electionEventContextService.getVotingClientPublicKeys(tenantId, null, verificationCardSetId)),
				() -> assertThrows(FailedValidationException.class,
						() -> electionEventContextService.getVotingClientPublicKeys(tenantId, "invalid electionEventId", verificationCardSetId)),
				() -> assertThrows(NullPointerException.class,
						() -> electionEventContextService.getVotingClientPublicKeys(tenantId, electionEventId, null)),
				() -> assertThrows(FailedValidationException.class,
						() -> electionEventContextService.getVotingClientPublicKeys(tenantId, electionEventId, "invalid verificationCardSetId"))
		);
	}

	@Test
	@DisplayName("Retrieving not saved election event context throws")
	void retrievingNotSavedElectionEventContextThrows() throws ResourceNotFoundException {
		when(electionEventContextRepository.findByElectionEventId(electionEventId)).thenThrow(ResourceNotFoundException.class);
		assertThrows(ResourceNotFoundException.class,
				() -> electionEventContextService.getVotingClientPublicKeys(tenantId, electionEventId, verificationCardSetId));
	}

	@Test
	@DisplayName("Retrieving the voting client public keys for a saved election event context does not throw")
	void retrievingSavedElectionEventContextDoesNotThrow() throws ResourceNotFoundException, JsonProcessingException {
		final VotingClientPublicKeys expected = new VotingClientPublicKeys(electionEventContextPayload.getEncryptionGroup(),
				electionEventContext.getElectionPublicKey(), electionEventContext.getChoiceReturnCodesEncryptionPublicKey());

		final VotingClientPublicKeys result;
		try (MockedStatic<SecurityLevelConfig> mockedSecurityLevel = mockStatic(SecurityLevelConfig.class)) {
			mockedSecurityLevel.when(SecurityLevelConfig::getSystemSecurityLevel).thenReturn(SecurityLevel.TESTING_ONLY);
			result = assertDoesNotThrow(
					() -> electionEventContextService.getVotingClientPublicKeys(tenantId, electionEventId, verificationCardSetId));
		}
		verify(electionEventContextRepository, times(1)).findByElectionEventId(any());
		assertEquals(expected.getEncryptionParameters(), result.getEncryptionParameters());
		assertEquals(expected.getElectionPublicKey().getKeyElements(), result.getElectionPublicKey().getKeyElements());
		assertEquals(expected.getChoiceReturnCodesEncryptionPublicKey().getKeyElements(),
				result.getChoiceReturnCodesEncryptionPublicKey().getKeyElements());
	}
}