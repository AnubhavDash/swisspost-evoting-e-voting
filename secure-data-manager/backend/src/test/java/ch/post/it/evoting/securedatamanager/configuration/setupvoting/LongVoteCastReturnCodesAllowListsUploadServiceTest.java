/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.CryptoPrimitives;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.domain.SerializationUtils;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowList;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;
import ch.post.it.evoting.securedatamanager.services.infrastructure.clients.MessageBrokerOrchestratorClient;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

@DisplayName("A LongVoteCastReturnCodesAllowListsUploadService")
@ExtendWith(MockitoExtension.class)
class LongVoteCastReturnCodesAllowListsUploadServiceTest {

	private static final String ELECTION_EVENT_ID = CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase();
	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
	private static final CryptoPrimitives cryptoPrimitives = CryptoPrimitivesService.get();
	private static final HashService hashService = HashService.getInstance();
	private static LongVoteCastReturnCodesAllowListsPayloadService longVoteCastReturnCodesAllowListsPayloadService;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws IOException {

		Files.createDirectories(tempDir.resolve("sdm/config").resolve(ELECTION_EVENT_ID));
		final PathResolver pathResolver = new PathResolver(tempDir.toString());

		final LongVoteCastReturnCodesAllowListsPayloadFileRepository longVoteCastReturnCodesAllowListsPayloadFileRepository = new LongVoteCastReturnCodesAllowListsPayloadFileRepository(
				objectMapper, pathResolver);

		longVoteCastReturnCodesAllowListsPayloadService =
				new LongVoteCastReturnCodesAllowListsPayloadService(longVoteCastReturnCodesAllowListsPayloadFileRepository);

		longVoteCastReturnCodesAllowListsPayloadService.save(validLongVoteCastReturnCodesAllowListsPayload());
	}

	@DisplayName("uploads successfully and does not throw.")
	@Test
	void uploadHappyPath() throws IOException {

		@SuppressWarnings("unchecked")
		final Call<Void> responseBody = mock(Call.class);
		when(responseBody.execute()).thenReturn(Response.success(null));

		final MessageBrokerOrchestratorClient messageBrokerOrchestratorClientMock = mock(MessageBrokerOrchestratorClient.class);
		when(messageBrokerOrchestratorClientMock.uploadLongVoteCastReturnCodesAllowLists(any(), any())).thenReturn(responseBody);

		final LongVoteCastReturnCodesAllowListsUploadService longVoteCastReturnCodesAllowListsUploadService = new LongVoteCastReturnCodesAllowListsUploadService(
				longVoteCastReturnCodesAllowListsPayloadService, messageBrokerOrchestratorClientMock);

		assertDoesNotThrow(() -> longVoteCastReturnCodesAllowListsUploadService.upload(ELECTION_EVENT_ID));
	}

	@DisplayName("uploading throws upon unsuccessful response.")
	@Test
	void uploadUnsuccessfulThrows() throws IOException {

		@SuppressWarnings("unchecked")
		final Call<Void> responseBody = mock(Call.class);
		when(responseBody.execute()).thenReturn(Response.error(500, ResponseBody.create(null, new byte[0])));

		final MessageBrokerOrchestratorClient messageBrokerOrchestratorClientMock = mock(MessageBrokerOrchestratorClient.class);
		when(messageBrokerOrchestratorClientMock.uploadLongVoteCastReturnCodesAllowLists(any(), any())).thenReturn(responseBody);

		final LongVoteCastReturnCodesAllowListsUploadService longVoteCastReturnCodesAllowListsUploadService = new LongVoteCastReturnCodesAllowListsUploadService(
				longVoteCastReturnCodesAllowListsPayloadService, messageBrokerOrchestratorClientMock);

		final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
				() -> longVoteCastReturnCodesAllowListsUploadService.upload(ELECTION_EVENT_ID));

		assertEquals(String.format("Request for uploading long vote cast return codes allow lists failed. [electionEventId: %s]", ELECTION_EVENT_ID),
				illegalStateException.getMessage());
	}

	@DisplayName("provided with different election event id behaves as expected.")
	@Test
	void differentElectionEventId() {

		final LongVoteCastReturnCodesAllowListsUploadService longVoteCastReturnCodesAllowListsUploadService = new LongVoteCastReturnCodesAllowListsUploadService(
				mock(LongVoteCastReturnCodesAllowListsPayloadService.class), mock(MessageBrokerOrchestratorClient.class));

		assertAll(() -> assertThrows(NullPointerException.class, () -> longVoteCastReturnCodesAllowListsUploadService.upload(null)),
				() -> assertDoesNotThrow(() -> longVoteCastReturnCodesAllowListsUploadService.upload("")),
				() -> assertDoesNotThrow(() -> longVoteCastReturnCodesAllowListsUploadService.upload(" ")),
				() -> assertThrows(FailedValidationException.class, () -> longVoteCastReturnCodesAllowListsUploadService.upload("invalid")));
	}

	private static LongVoteCastReturnCodesAllowListsPayload validLongVoteCastReturnCodesAllowListsPayload() {
		final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists = Collections.singletonList(
				new LongVoteCastReturnCodesAllowList(cryptoPrimitives.genRandomBase16String(32).toLowerCase(),
						Collections.singletonList("A")));

		final LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload =
				new LongVoteCastReturnCodesAllowListsPayload(ELECTION_EVENT_ID, longVoteCastReturnCodesAllowLists);

		byte[] payloadHash = hashService.recursiveHash(longVoteCastReturnCodesAllowListsPayload);
		final X509Certificate certificate = SerializationUtils.generateTestCertificate();

		longVoteCastReturnCodesAllowListsPayload.setSignature(
				new CryptoPrimitivesPayloadSignature(payloadHash, new X509Certificate[] { certificate }));

		return longVoteCastReturnCodesAllowListsPayload;
	}
}
