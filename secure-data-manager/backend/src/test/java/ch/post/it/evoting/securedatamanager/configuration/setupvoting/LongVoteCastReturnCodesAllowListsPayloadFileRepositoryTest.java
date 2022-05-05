/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.securedatamanager.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayloadFileRepository.PAYLOAD_FILE_NAME;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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

@DisplayName("A LongVoteCastReturnCodesAllowListsPayloadFileRepository")
class LongVoteCastReturnCodesAllowListsPayloadFileRepositoryTest {

	private static final String NON_EXISTING_ELECTION_EVENT_ID = "414bd34dcf6e4de4b771a92fa3849d3d";
	private static final String EXISTING_ELECTION_EVENT_ID = "a4b65058255041658506196e826f7a86";
	private static final String CORRUPTED_ELECTION_EVENT_ID = "514bd34dcf6e4de4b771a92fa3849d3d";
	private static final CryptoPrimitives cryptoPrimitives = CryptoPrimitivesService.get();
	private static final HashService hashService = HashService.getInstance();

	private static final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists = Collections.singletonList(
			new LongVoteCastReturnCodesAllowList(cryptoPrimitives.genRandomBase16String(32).toLowerCase(),
					Arrays.asList("A", "B", "C")));

	private static PathResolver pathResolver;
	private static ObjectMapper objectMapper;
	private static LongVoteCastReturnCodesAllowListsPayloadFileRepository longVoteCastReturnCodesAllowListsPayloadFileRepository;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws IOException {
		objectMapper = DomainObjectMapper.getNewInstance();

		Files.createDirectories(tempDir.resolve("sdm/config").resolve(EXISTING_ELECTION_EVENT_ID));
		Files.createDirectories(tempDir.resolve("sdm/config").resolve(CORRUPTED_ELECTION_EVENT_ID));
		pathResolver = new PathResolver(tempDir.toString());

		longVoteCastReturnCodesAllowListsPayloadFileRepository =
				new LongVoteCastReturnCodesAllowListsPayloadFileRepository(objectMapper, pathResolver);

		final LongVoteCastReturnCodesAllowListsPayloadFileRepository repository =
				new LongVoteCastReturnCodesAllowListsPayloadFileRepository(objectMapper, pathResolver);
		repository.save(validLongVoteCastReturnCodesAllowListsPayload());
		repository.save(corruptedLongVoteCastReturnCodesAllowListsPayload());
	}

	@Nested
	@DisplayName("saving")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class SaveTest {

		private LongVoteCastReturnCodesAllowListsPayloadFileRepository longVoteCastReturnCodesAllowListsPayloadFileRepositoryTemp;

		private LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload;

		@BeforeAll
		void setUpAll(
				@TempDir
				final Path tempDir) throws IOException {

			Files.createDirectories(tempDir.resolve("sdm/config").resolve(EXISTING_ELECTION_EVENT_ID));

			final PathResolver pathResolver = new PathResolver(tempDir.toString());
			longVoteCastReturnCodesAllowListsPayloadFileRepositoryTemp = new LongVoteCastReturnCodesAllowListsPayloadFileRepository(objectMapper,
					pathResolver);
		}

		@BeforeEach
		void setUp() {
			longVoteCastReturnCodesAllowListsPayload = validLongVoteCastReturnCodesAllowListsPayload();
		}

		@Test
		@DisplayName("valid vote cast return codes allow lists payload creates file")
		void save() {
			final Path savedPath = longVoteCastReturnCodesAllowListsPayloadFileRepositoryTemp.save(longVoteCastReturnCodesAllowListsPayload);

			assertTrue(Files.exists(savedPath));
		}

		@Test
		@DisplayName("null vote cast return codes allow lists payload throws NullPointerException")
		void saveNullLongVoteCastReturnCodesAllowLists() {
			assertThrows(NullPointerException.class, () -> longVoteCastReturnCodesAllowListsPayloadFileRepositoryTemp.save(null));
		}

		@Test
		@DisplayName("invalid path throws UncheckedIOException")
		void invalidPath() {
			final PathResolver pathResolver = new PathResolver("invalidPath");
			final LongVoteCastReturnCodesAllowListsPayloadFileRepository repository = new LongVoteCastReturnCodesAllowListsPayloadFileRepository(
					DomainObjectMapper.getNewInstance(),
					pathResolver);

			final UncheckedIOException exception = assertThrows(UncheckedIOException.class, () -> repository.save(
					longVoteCastReturnCodesAllowListsPayload));

			final Path LongVoteCastReturnCodesAllowListsPath = pathResolver.resolveElectionEventPath(EXISTING_ELECTION_EVENT_ID)
					.resolve(PAYLOAD_FILE_NAME);
			final String errorMessage = String.format(
					"Failed to serialize vote cast return codes allow lists payload. [electionEventId: %s, path: %s]", EXISTING_ELECTION_EVENT_ID,
					LongVoteCastReturnCodesAllowListsPath);

			assertEquals(errorMessage, exception.getMessage());
		}

	}

	@Nested
	@DisplayName("calling existsById")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class ExistsByIdTest {

		@Test
		@DisplayName("for existing vote cast return codes allow lists payload returns true")
		void existingLongVoteCastReturnCodesAllowLists() {
			assertTrue(longVoteCastReturnCodesAllowListsPayloadFileRepository.existsById(EXISTING_ELECTION_EVENT_ID));
		}

		@Test
		@DisplayName("with invalid election event id throws FailedValidationException")
		void invalidElectionEventId() {
			assertThrows(FailedValidationException.class, () -> longVoteCastReturnCodesAllowListsPayloadFileRepository.existsById("invalidId"));
		}

		@Test
		@DisplayName("for non existing vote cast return codes allow lists payload returns false")
		void nonExistingLongVoteCastReturnCodesAllowLists() {
			assertFalse(longVoteCastReturnCodesAllowListsPayloadFileRepository.existsById(NON_EXISTING_ELECTION_EVENT_ID));
		}

	}

	@Nested
	@DisplayName("calling findById")
	@TestInstance(TestInstance.Lifecycle.PER_CLASS)
	class FindByIdTest {

		@Test
		@DisplayName("for existing vote cast return codes allow lists payload returns it")
		void existingLongVoteCastReturnCodesAllowLists() {
			assertTrue(longVoteCastReturnCodesAllowListsPayloadFileRepository.findById(EXISTING_ELECTION_EVENT_ID).isPresent());
		}

		@Test
		@DisplayName("for non existing vote cast return codes allow lists payload return empty optional")
		void nonExistingLongVoteCastReturnCodesAllowLists() {
			assertFalse(longVoteCastReturnCodesAllowListsPayloadFileRepository.findById(NON_EXISTING_ELECTION_EVENT_ID).isPresent());
		}

		@Test
		@DisplayName("for corrupted vote cast return codes allow lists payload throws UncheckedIOException")
		void corruptedLongVoteCastReturnCodesAllowLists() {
			final UncheckedIOException exception = assertThrows(UncheckedIOException.class,
					() -> longVoteCastReturnCodesAllowListsPayloadFileRepository.findById(CORRUPTED_ELECTION_EVENT_ID));

			final Path electionEventPath = pathResolver.resolveElectionEventPath(CORRUPTED_ELECTION_EVENT_ID);
			final Path LongVoteCastReturnCodesAllowListsPath = electionEventPath.resolve(PAYLOAD_FILE_NAME);
			final String errorMessage = String.format(
					"Failed to deserialize vote cast return codes allow lists payload. [electionEventId: %s, path: %s]",
					CORRUPTED_ELECTION_EVENT_ID, LongVoteCastReturnCodesAllowListsPath);

			assertEquals(errorMessage, exception.getMessage());
		}

	}

	private static LongVoteCastReturnCodesAllowListsPayload validLongVoteCastReturnCodesAllowListsPayload() {
		final LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload =
				new LongVoteCastReturnCodesAllowListsPayload(EXISTING_ELECTION_EVENT_ID, longVoteCastReturnCodesAllowLists);

		byte[] payloadHash = hashService.recursiveHash(longVoteCastReturnCodesAllowListsPayload);
		final X509Certificate certificate = SerializationUtils.generateTestCertificate();

		longVoteCastReturnCodesAllowListsPayload.setSignature(
				new CryptoPrimitivesPayloadSignature(payloadHash, new X509Certificate[] { certificate }));

		return longVoteCastReturnCodesAllowListsPayload;
	}

	private static LongVoteCastReturnCodesAllowListsPayload corruptedLongVoteCastReturnCodesAllowListsPayload() {
		return new LongVoteCastReturnCodesAllowListsPayload(CORRUPTED_ELECTION_EVENT_ID, longVoteCastReturnCodesAllowLists);
	}

}
