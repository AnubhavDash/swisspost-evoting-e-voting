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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SignatureException;
import java.security.cert.X509Certificate;
import java.util.Arrays;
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
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.SerializationUtils;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowList;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsResponsePayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;
import ch.post.it.evoting.securedatamanager.services.infrastructure.clients.MessageBrokerOrchestratorClient;

import retrofit2.Call;
import retrofit2.Response;

@DisplayName("A LongVoteCastReturnCodesAllowListsUploadService")
@ExtendWith(MockitoExtension.class)
class LongVoteCastReturnCodesAllowListsUploadServiceTest {

	private static final String ELECTION_EVENT_ID = "e3e3c2fd8a16489291c5c24e7b74b26e";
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
	void uploadHappyPath() throws IOException, SignatureException {

		final List<LongVoteCastReturnCodesAllowListsResponsePayload> responsePayloads = Arrays.asList(
				validLongVoteCastReturnCodesAllowListsResponsePayload(1),
				validLongVoteCastReturnCodesAllowListsResponsePayload(2),
				validLongVoteCastReturnCodesAllowListsResponsePayload(3),
				validLongVoteCastReturnCodesAllowListsResponsePayload(4));

		@SuppressWarnings("unchecked")
		final Call<List<LongVoteCastReturnCodesAllowListsResponsePayload>> responseBody = mock(Call.class);
		when(responseBody.execute()).thenReturn(Response.success(responsePayloads));

		final MessageBrokerOrchestratorClient messageBrokerOrchestratorClientMock = mock(MessageBrokerOrchestratorClient.class);
		when(messageBrokerOrchestratorClientMock.uploadLongVoteCastReturnCodesAllowLists(any(), any())).thenReturn(responseBody);

		@SuppressWarnings("unchecked")
		final SignatureKeystoreService<Alias> signatureKeystoreServiceMock = mock(SignatureKeystoreService.class);
		when(signatureKeystoreServiceMock.verifySignature(any(), any(), any(), any())).thenReturn(true);

		final LongVoteCastReturnCodesAllowListsUploadService longVoteCastReturnCodesAllowListsUploadService = new LongVoteCastReturnCodesAllowListsUploadService(
				longVoteCastReturnCodesAllowListsPayloadService, messageBrokerOrchestratorClientMock, signatureKeystoreServiceMock);

		assertDoesNotThrow(() -> longVoteCastReturnCodesAllowListsUploadService.upload(ELECTION_EVENT_ID));
		verify(signatureKeystoreServiceMock, times(4)).verifySignature(any(), any(), any(), any());
	}

	@DisplayName("uploading throws upon missing response.")
	@Test
	void uploadMissingResponseThrows() throws IOException {

		final List<LongVoteCastReturnCodesAllowListsResponsePayload> responsePayloads = Arrays.asList(
				validLongVoteCastReturnCodesAllowListsResponsePayload(1),
				validLongVoteCastReturnCodesAllowListsResponsePayload(2),
				validLongVoteCastReturnCodesAllowListsResponsePayload(3));

		@SuppressWarnings("unchecked")
		final Call<List<LongVoteCastReturnCodesAllowListsResponsePayload>> responseBody = mock(Call.class);
		when(responseBody.execute()).thenReturn(Response.success(responsePayloads));

		final MessageBrokerOrchestratorClient messageBrokerOrchestratorClientMock = mock(MessageBrokerOrchestratorClient.class);
		when(messageBrokerOrchestratorClientMock.uploadLongVoteCastReturnCodesAllowLists(any(), any())).thenReturn(responseBody);

		@SuppressWarnings("unchecked")
		final SignatureKeystoreService<Alias> signatureKeystoreServiceMock = mock(SignatureKeystoreService.class);

		final LongVoteCastReturnCodesAllowListsUploadService longVoteCastReturnCodesAllowListsUploadService = new LongVoteCastReturnCodesAllowListsUploadService(
				longVoteCastReturnCodesAllowListsPayloadService, messageBrokerOrchestratorClientMock, signatureKeystoreServiceMock);

		final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
				() -> longVoteCastReturnCodesAllowListsUploadService.upload(ELECTION_EVENT_ID));

		assertEquals(
				"Invalid number of long vote cast return codes allow list response payloads. [required node ids: [1, 2, 3, 4], found: [1, 2, 3]]",
				illegalStateException.getMessage());
	}

	@DisplayName("uploading throws upon duplicated response.")
	@Test
	void uploadDuplicatedResponseThrows() throws IOException {

		final List<LongVoteCastReturnCodesAllowListsResponsePayload> responsePayloads = Arrays.asList(
				validLongVoteCastReturnCodesAllowListsResponsePayload(1),
				validLongVoteCastReturnCodesAllowListsResponsePayload(2),
				validLongVoteCastReturnCodesAllowListsResponsePayload(3),
				validLongVoteCastReturnCodesAllowListsResponsePayload(3));

		@SuppressWarnings("unchecked")
		final Call<List<LongVoteCastReturnCodesAllowListsResponsePayload>> responseBody = mock(Call.class);
		when(responseBody.execute()).thenReturn(Response.success(responsePayloads));

		final MessageBrokerOrchestratorClient messageBrokerOrchestratorClientMock = mock(MessageBrokerOrchestratorClient.class);
		when(messageBrokerOrchestratorClientMock.uploadLongVoteCastReturnCodesAllowLists(any(), any())).thenReturn(responseBody);

		@SuppressWarnings("unchecked")
		final SignatureKeystoreService<Alias> signatureKeystoreServiceMock = mock(SignatureKeystoreService.class);

		final LongVoteCastReturnCodesAllowListsUploadService longVoteCastReturnCodesAllowListsUploadService = new LongVoteCastReturnCodesAllowListsUploadService(
				longVoteCastReturnCodesAllowListsPayloadService, messageBrokerOrchestratorClientMock, signatureKeystoreServiceMock);

		final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
				() -> longVoteCastReturnCodesAllowListsUploadService.upload(ELECTION_EVENT_ID));

		assertEquals(
				"Invalid number of long vote cast return codes allow list response payloads. [required node ids: [1, 2, 3, 4], found: [1, 2, 3]]",
				illegalStateException.getMessage());
	}

	@DisplayName("uploading throws upon null response body.")
	@Test
	void uploadReturnsNullBodyThrows() throws IOException {

		@SuppressWarnings("unchecked")
		final Call<List<LongVoteCastReturnCodesAllowListsResponsePayload>> responseBody = mock(Call.class);
		when(responseBody.execute()).thenReturn(Response.success(null));

		final MessageBrokerOrchestratorClient messageBrokerOrchestratorClientMock = mock(MessageBrokerOrchestratorClient.class);
		when(messageBrokerOrchestratorClientMock.uploadLongVoteCastReturnCodesAllowLists(any(), any())).thenReturn(responseBody);

		@SuppressWarnings("unchecked")
		final SignatureKeystoreService<Alias> signatureKeystoreServiceMock = mock(SignatureKeystoreService.class);

		final LongVoteCastReturnCodesAllowListsUploadService longVoteCastReturnCodesAllowListsUploadService = new LongVoteCastReturnCodesAllowListsUploadService(
				longVoteCastReturnCodesAllowListsPayloadService, messageBrokerOrchestratorClientMock, signatureKeystoreServiceMock);

		final IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
				() -> longVoteCastReturnCodesAllowListsUploadService.upload(ELECTION_EVENT_ID));

		assertEquals(String.format("Response body of uploading long vote cast return codes allow lists is absent. [electionEventId: %s]",
				ELECTION_EVENT_ID), illegalStateException.getMessage());
	}

	@DisplayName("provided with different election event id behaves as expected.")
	@Test
	void differentElectionEventId() {

		@SuppressWarnings("unchecked")
		final LongVoteCastReturnCodesAllowListsUploadService longVoteCastReturnCodesAllowListsUploadService = new LongVoteCastReturnCodesAllowListsUploadService(
				mock(LongVoteCastReturnCodesAllowListsPayloadService.class), mock(MessageBrokerOrchestratorClient.class),
				mock(SignatureKeystoreService.class));

		assertAll(() -> assertThrows(NullPointerException.class, () -> longVoteCastReturnCodesAllowListsUploadService.upload(null)),
				() -> assertDoesNotThrow(() -> longVoteCastReturnCodesAllowListsUploadService.upload("")),
				() -> assertDoesNotThrow(() -> longVoteCastReturnCodesAllowListsUploadService.upload(" ")),
				() -> assertThrows(FailedValidationException.class, () -> longVoteCastReturnCodesAllowListsUploadService.upload("invalid")));
	}

	private static LongVoteCastReturnCodesAllowListsResponsePayload validLongVoteCastReturnCodesAllowListsResponsePayload(final int nodeId) {
		final LongVoteCastReturnCodesAllowListsResponsePayload longVoteCastReturnCodesAllowListsResponsePayload =
				new LongVoteCastReturnCodesAllowListsResponsePayload(nodeId, ELECTION_EVENT_ID);

		longVoteCastReturnCodesAllowListsResponsePayload.setSignature(
				new CryptoPrimitivesPayloadSignature(hashService.recursiveHash(longVoteCastReturnCodesAllowListsResponsePayload),
						new X509Certificate[] { SerializationUtils.generateTestCertificate() }));

		return longVoteCastReturnCodesAllowListsResponsePayload;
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
