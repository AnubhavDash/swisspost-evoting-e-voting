/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.json.JsonObject;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.util.ReflectionTestUtils;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.commons.PathResolver;
import ch.post.it.evoting.securedatamanager.commons.PrefixPathResolver;
import ch.post.it.evoting.securedatamanager.config.commons.utils.JsonUtils;
import ch.post.it.evoting.securedatamanager.config.shares.shares.exception.SharesException;
import ch.post.it.evoting.securedatamanager.config.shares.shares.handler.CreateSharesHandler;
import ch.post.it.evoting.securedatamanager.config.shares.shares.handler.StatelessReadSharesHandler;
import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.infrastructure.electoralauthority.ElectoralAuthorityRepository;

@ExtendWith(MockitoExtension.class)
@SpringJUnitConfig(ElectoralAuthorityServiceTestSpringConfig.class)
class ElectoralAuthorityServiceTest {

	private static final ControlComponentKeysAccessorService controlComponentKeysAccessorService = new ControlComponentKeysAccessorService();

	private static final String ELECTION_EVENT_ID = "0b149cfdaad04b04b990c3b1d4ca7639";
	private static final String ELECTORAL_AUTHORITY_ID = "16e020d934594544a6e17d1e410da513";
	private static final String PIN = "222222";
	private static final String PUK = PIN;
	private static final String TEST_MEMBER_0 = "John";
	private static final String TEST_MEMBER_1 = "Peter";
	private static final String RESOURCES_DIR = "src/test/resources/";
	private static final String ELECTORAL_AUTHORITY_REPOSITORY_PATH = "/electoralAuthorityRepository.json";
	private static final String ELECTORAL_AUTHORITY_JSON_WITHOUT_STATUS = "{" + //
			"    \"id\": \"16e020d934594544a6e17d1e410da513\"," + //
			"    \"defaultTitle\": \"Electoral authority\"," + //
			"    \"defaultDescription\": \"A  sample EA\"," + //
			"    \"alias\": \"EA1\"," + //
			"    \"electionEvent\": {" + //
			"        \"id\": \"0b149cfdaad04b04b990c3b1d4ca7639\"" + //
			"    }," + //
			"    \"minimumThreshold\": \"2\"," + //
			"    \"electoralBoard\": [" + //
			"        \"" + TEST_MEMBER_0 + "\"," + //
			"        \"" + TEST_MEMBER_1 + "\"" + //
			"    ]" + //
			"}"; //

	private static JsonObject electoralAuthorityRepositoryJson;

	@Autowired
	private ElectoralAuthorityService electoralAuthorityService;

	@Autowired
	private ElectoralAuthorityRepository electoralAuthorityRepositoryMock;

	@Autowired
	private CreateSharesHandler createSharesHandlerMock;

	@Autowired
	private StatelessReadSharesHandler statelessReadSharesHandlerMock;

	@BeforeAll
	static void setUp() throws IOException, URISyntaxException {
		final Path repoPath = Paths.get(ElectoralAuthorityServiceTest.class.getResource(ELECTORAL_AUTHORITY_REPOSITORY_PATH).toURI());

		electoralAuthorityRepositoryJson = JsonUtils.getJsonObject(new String(Files.readAllBytes(repoPath), StandardCharsets.UTF_8));
	}

	@BeforeEach
	void init() {
		electoralAuthorityService.init();
	}

	@Test
	void notSignAnElectoralAuthorityWithoutStatus() throws IOException, GeneralCryptoLibException, ResourceNotFoundException {

		when(electoralAuthorityRepositoryMock.find(anyString())).thenReturn(ELECTORAL_AUTHORITY_JSON_WITHOUT_STATUS);

		assertFalse(electoralAuthorityService.sign(ELECTION_EVENT_ID, ELECTORAL_AUTHORITY_ID, SigningTestData.PRIVATE_KEY_PEM));
	}

	@Test
	void downloadMixingKeys() throws SharesException {

		final PathResolver resourcesPathResolver = new PrefixPathResolver(Paths.get(RESOURCES_DIR).toAbsolutePath().toString());

		when(electoralAuthorityRepositoryMock.find(anyString())).thenReturn(electoralAuthorityRepositoryJson.toString());
		when(statelessReadSharesHandlerMock.getSmartcardLabel()).thenReturn(getLabelForMember(TEST_MEMBER_0));

		final Map<String, CreateSharesHandler> createSharesHandlerElGamalMap = new HashMap<>();
		createSharesHandlerElGamalMap.put(ELECTORAL_AUTHORITY_ID, createSharesHandlerMock);

		ReflectionTestUtils.setField(electoralAuthorityService, "puk", PUK);
		ReflectionTestUtils.setField(electoralAuthorityService, "createSharesHandlerElGamalMap", createSharesHandlerElGamalMap);
		ReflectionTestUtils.setField(electoralAuthorityService, "hashService", new HashService());
		ReflectionTestUtils.setField(electoralAuthorityService, "pathResolver", resourcesPathResolver);
		ReflectionTestUtils.setField(electoralAuthorityService, "statelessReadSharesHandler", statelessReadSharesHandlerMock);

		ReflectionTestUtils.setField(controlComponentKeysAccessorService, "electoralAuthorityRepository", electoralAuthorityRepositoryMock);

		assertDoesNotThrow(() -> electoralAuthorityService.writeShare(ELECTION_EVENT_ID, ELECTORAL_AUTHORITY_ID, 0, PIN));
	}

	private String getLabelForMember(final String member) {
		final String hashValue = getHashValueForMember(member);

		return hashValue.substring(0, Math.min(hashValue.length(), Constants.SMART_CARD_LABEL_MAX_LENGTH));
	}

	private String getHashValueForMember(final String member) {

		try {
			final MessageDigest mdEnc = MessageDigest.getInstance(Constants.MESSAGE_DIGEST_ALGORITHM);
			final byte[] memberByteArray = member.getBytes(StandardCharsets.UTF_8);

			mdEnc.update(memberByteArray, 0, memberByteArray.length);

			return Base64.getEncoder().encodeToString(mdEnc.digest());
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("No such algorithm exception when getting hash for member: " + member, e);
		}

	}
}
