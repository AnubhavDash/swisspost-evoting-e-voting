/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.cert.X509Certificate;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.SerializationUtils;
import ch.post.it.evoting.domain.configuration.ElectoralBoardKeyPairPayload;
import ch.post.it.evoting.securedatamanager.services.infrastructure.PathResolver;

import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@ExtendWith(SystemStubsExtension.class)
@DisplayName("An ElectoralBoardKeyPairPayloadService")
class ElectoralBoardKeyPairPayloadServiceTest {

	private static final String ELECTION_EVENT_ID = "df384f4747a0819718c22cc57ed8183d";
	private static final String WRONG_ELECTION_EVENT_ID = "414bd34dcf6e4de4b771a92fa3849d3d";
	private static final String MISSING_ELECTION_EVENT_PAYLOAD = "614bd34dcf6e4de4b771a92fa3849d3d";
	private static final String INVALID_ID = "invalidId";

	private static ObjectMapper objectMapper;
	private static PathResolver pathResolver;
	private static ElectoralBoardKeyPairPayloadService electoralBoardKeyPairPayloadService;

	@SystemStub
	private static EnvironmentVariables environmentVariables;

	@BeforeAll
	static void setUpAll() throws URISyntaxException {

		environmentVariables.set("SECURITY_LEVEL", "TESTING_ONLY");

		objectMapper = DomainObjectMapper.getNewInstance();
		final Path path = Paths.get(ElectoralBoardKeyPairPayloadServiceTest.class.getResource("/ElectoralBoardKeyPairPayloadServiceTest/").toURI());
		final PathResolver pathResolver = new PathResolver(path.toString());

		final ElectoralBoardKeyPairPayloadFileRepository electoralBoardKeyPairPayloadFileRepository =
				new ElectoralBoardKeyPairPayloadFileRepository(objectMapper, pathResolver);

		electoralBoardKeyPairPayloadService = new ElectoralBoardKeyPairPayloadService(electoralBoardKeyPairPayloadFileRepository);
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private ElectoralBoardKeyPairPayloadService electoralBoardKeyPairPayloadServiceTemp;

		private ElectoralBoardKeyPairPayload electoralBoardKeyPairPayload;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			Files.createDirectories(tempDir.resolve("sdm/config").resolve(ELECTION_EVENT_ID).resolve("OFFLINE"));

			pathResolver = new PathResolver(tempDir.toString());
			final ElectoralBoardKeyPairPayloadFileRepository electoralBoardKeyPairPayloadFileRepositoryTemp = new ElectoralBoardKeyPairPayloadFileRepository(
					objectMapper, pathResolver);

			electoralBoardKeyPairPayloadServiceTemp = new ElectoralBoardKeyPairPayloadService(electoralBoardKeyPairPayloadFileRepositoryTemp);
		}

		@BeforeEach
		void setUp() {
			// Create payload.
			electoralBoardKeyPairPayload = getValidElectoralBoardKeyPairPayload();
		}

		@Test
		@DisplayName("a valid payload does not throw")
		void saveValidPayload() {
			assertDoesNotThrow(() -> electoralBoardKeyPairPayloadServiceTemp.save(electoralBoardKeyPairPayload));

			assertTrue(Files.exists(
					pathResolver.resolveOfflinePath(ELECTION_EVENT_ID).resolve(ElectoralBoardKeyPairPayloadFileRepository.PAYLOAD_FILE_NAME)));
		}

		@Test
		@DisplayName("a null payload throws NullPointerException")
		void saveNullPayload() {
			assertThrows(NullPointerException.class, () -> electoralBoardKeyPairPayloadServiceTemp.save(null));
		}

		private ElectoralBoardKeyPairPayload getValidElectoralBoardKeyPairPayload() {
			final GqGroup encryptionGroup = SerializationUtils.getGqGroup();
			final ElGamalMultiRecipientPrivateKey electoralBoardPrivateKey = SerializationUtils.getPrivateKey();
			final GqElement generator = SerializationUtils.getGqGroup().getGenerator();
			final ElGamalMultiRecipientKeyPair electoralBoarKeyPair = ElGamalMultiRecipientKeyPair.from(electoralBoardPrivateKey, generator);

			final ElectoralBoardKeyPairPayload electoralBoardKeyPairPayload =
					new ElectoralBoardKeyPairPayload(encryptionGroup, ELECTION_EVENT_ID, electoralBoarKeyPair);

			final byte[] payloadHash = HashService.getInstance().recursiveHash(electoralBoardKeyPairPayload);
			final X509Certificate certificate = SerializationUtils.generateTestCertificate();
			final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(payloadHash,
					new X509Certificate[] { certificate });
			electoralBoardKeyPairPayload.setSignature(signature);

			return electoralBoardKeyPairPayload;
		}
	}

	@Nested
	@DisplayName("calling exist")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class ExistTest {

		@Test
		@DisplayName("for valid election event returns true")
		void existValidElectionEvent() {
			assertTrue(electoralBoardKeyPairPayloadService.exist(ELECTION_EVENT_ID));
		}

		@Test
		@DisplayName("for invalid election event id throws FailedValidationException")
		void existInvalidElectionEvent() {
			assertThrows(FailedValidationException.class, () -> electoralBoardKeyPairPayloadService.exist(INVALID_ID));
		}

		@Test
		@DisplayName("for non existing election event returns false")
		void existNonExistingElectionEvent() {
			assertFalse(electoralBoardKeyPairPayloadService.exist(WRONG_ELECTION_EVENT_ID));
		}

	}

	@Nested
	@DisplayName("loading")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class LoadTest {

		@Test
		@DisplayName("existing election event returns expected electoral board key pair payload")
		void loadExistingElectionEvent() {
			final ElectoralBoardKeyPairPayload electoralBoardKeyPairPayload = electoralBoardKeyPairPayloadService.load(ELECTION_EVENT_ID);

			assertNotNull(electoralBoardKeyPairPayload);
		}

		@Test
		@DisplayName("invalid election event id throws FailedValidationException")
		void loadInvalidElectionEventId() {
			assertThrows(FailedValidationException.class, () -> electoralBoardKeyPairPayloadService.load(INVALID_ID));
		}

		@Test
		@DisplayName("existing election event with missing payload throws IllegalStateException")
		void loadMissingPayload() {
			final IllegalStateException exception = assertThrows(IllegalStateException.class,
					() -> electoralBoardKeyPairPayloadService.load(MISSING_ELECTION_EVENT_PAYLOAD));

			final String errorMessage = String.format("Requested electoral board key pair payload is not present. [electionEventId: %s]",
					MISSING_ELECTION_EVENT_PAYLOAD);
			assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
		}

	}

}
