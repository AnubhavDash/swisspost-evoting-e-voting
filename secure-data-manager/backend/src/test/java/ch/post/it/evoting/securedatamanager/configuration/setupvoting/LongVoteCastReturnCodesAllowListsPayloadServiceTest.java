/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.securedatamanager.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayloadFileRepository.PAYLOAD_FILE_NAME;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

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

@DisplayName("A LongVoteCastReturnCodesAllowListsPayloadService")
class LongVoteCastReturnCodesAllowListsPayloadServiceTest {

	private static final String ELECTION_EVENT_ID = "a4b65058255041658506196e826f7a86";
	private static final String WRONG_ELECTION_EVENT_ID = "414bd34dcf6e4de4b771a92fa3849d3d";
	private static final String NOT_EXISTING_LVCC_ALLOW_LISTS_PAYLOAD = "614bd34dcf6e4de4b771a92fa3849d3d";
	private static final String INVALID_ID = "invalidId";
	private static final CryptoPrimitives CRYPTO_PRIMITIVES = CryptoPrimitivesService.get();
	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
	private static final HashService hashService = HashService.getInstance();
	private static final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists = Collections.singletonList(
			new LongVoteCastReturnCodesAllowList(CRYPTO_PRIMITIVES.genRandomBase16String(32).toLowerCase(),
					Collections.singletonList("singleElement")));

	private static PathResolver pathResolver;
	private static LongVoteCastReturnCodesAllowListsPayloadService longVoteCastReturnCodesAllowListsPayloadService;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws IOException {

		Files.createDirectories(tempDir.resolve("sdm/config").resolve(ELECTION_EVENT_ID));
		final PathResolver pathResolver = new PathResolver(tempDir.toString());

		final LongVoteCastReturnCodesAllowListsPayloadFileRepository longVoteCastReturnCodesAllowListsPayloadFileRepository =
				new LongVoteCastReturnCodesAllowListsPayloadFileRepository(objectMapper, pathResolver);

		longVoteCastReturnCodesAllowListsPayloadFileRepository.save(validLongVoteCastReturnCodesAllowListsPayload());

		longVoteCastReturnCodesAllowListsPayloadService = new LongVoteCastReturnCodesAllowListsPayloadService(
				longVoteCastReturnCodesAllowListsPayloadFileRepository);
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private LongVoteCastReturnCodesAllowListsPayloadService longVoteCastReturnCodesAllowListsPayloadServiceTemp;

		private LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			Files.createDirectories(tempDir.resolve("sdm/config").resolve(ELECTION_EVENT_ID));

			pathResolver = new PathResolver(tempDir.toString());
			final LongVoteCastReturnCodesAllowListsPayloadFileRepository longVoteCastReturnCodesAllowListsPayloadFileRepositoryTemp =
					new LongVoteCastReturnCodesAllowListsPayloadFileRepository(objectMapper, pathResolver);

			longVoteCastReturnCodesAllowListsPayloadServiceTemp = new LongVoteCastReturnCodesAllowListsPayloadService(
					longVoteCastReturnCodesAllowListsPayloadFileRepositoryTemp);
		}

		@BeforeEach
		void setUp() {
			// Create payload.
			longVoteCastReturnCodesAllowListsPayload = validLongVoteCastReturnCodesAllowListsPayload();
		}

		@Test
		@DisplayName("a valid payload does not throw")
		void saveValidPayload() {
			assertDoesNotThrow(() -> longVoteCastReturnCodesAllowListsPayloadServiceTemp.save(longVoteCastReturnCodesAllowListsPayload));

			assertTrue(Files.exists(
					pathResolver.resolveElectionEventPath(ELECTION_EVENT_ID).resolve(PAYLOAD_FILE_NAME)));
		}

		@Test
		@DisplayName("a null payload throws NullPointerException")
		void saveNullPayload() {
			assertThrows(NullPointerException.class, () -> longVoteCastReturnCodesAllowListsPayloadServiceTemp.save(null));
		}
	}

	@Nested
	@DisplayName("calling exist")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class ExistTest {

		@Test
		@DisplayName("for valid election event returns true")
		void existValidElectionEvent() {
			assertTrue(longVoteCastReturnCodesAllowListsPayloadService.exist(ELECTION_EVENT_ID));
		}

		@Test
		@DisplayName("for invalid election event id throws FailedValidationException")
		void existInvalidElectionEvent() {
			assertThrows(FailedValidationException.class, () -> longVoteCastReturnCodesAllowListsPayloadService.exist(INVALID_ID));
		}

		@Test
		@DisplayName("for non existing election event returns false")
		void existNonExistingElectionEvent() {
			assertFalse(longVoteCastReturnCodesAllowListsPayloadService.exist(WRONG_ELECTION_EVENT_ID));
		}

	}

	@Nested
	@DisplayName("loading")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class LoadTest {

		@Test
		@DisplayName("existing election event returns expected long vote cast return codes allow lists payload")
		void loadExistingElectionEvent() {

			final Optional<LongVoteCastReturnCodesAllowListsPayload> optionalLongVoteCastReturnCodesAllowListsPayload =
					longVoteCastReturnCodesAllowListsPayloadService.load(ELECTION_EVENT_ID);

			assertTrue(optionalLongVoteCastReturnCodesAllowListsPayload.isPresent());
			assertNotNull(optionalLongVoteCastReturnCodesAllowListsPayload.get());
		}

		@Test
		@DisplayName("invalid election event id throws FailedValidationException")
		void loadInvalidElectionEventId() {
			assertThrows(FailedValidationException.class, () -> longVoteCastReturnCodesAllowListsPayloadService.load(INVALID_ID));
		}

		@Test
		@DisplayName("existing election event with missing payload does not throw and returns an empty optional")
		void loadMissingPayload() {

			final Optional<LongVoteCastReturnCodesAllowListsPayload> optionalLongVoteCastReturnCodesAllowListsPayload =
					longVoteCastReturnCodesAllowListsPayloadService.load(NOT_EXISTING_LVCC_ALLOW_LISTS_PAYLOAD);

			assertFalse(optionalLongVoteCastReturnCodesAllowListsPayload.isPresent());
		}

	}

	private static LongVoteCastReturnCodesAllowListsPayload validLongVoteCastReturnCodesAllowListsPayload() {
		final LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload =
				new LongVoteCastReturnCodesAllowListsPayload(ELECTION_EVENT_ID, longVoteCastReturnCodesAllowLists);

		byte[] payloadHash = hashService.recursiveHash(longVoteCastReturnCodesAllowListsPayload);
		final X509Certificate certificate = SerializationUtils.generateTestCertificate();

		longVoteCastReturnCodesAllowListsPayload.setSignature(
				new CryptoPrimitivesPayloadSignature(payloadHash, new X509Certificate[] { certificate }));

		return longVoteCastReturnCodesAllowListsPayload;
	}

}
