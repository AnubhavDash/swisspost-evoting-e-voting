/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.domain.SerializationUtils;

@DisplayName("A longVoteCastReturnCodesAllowListsPayload")
class LongVoteCastReturnCodesAllowListsPayloadTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final HashService hashService = HashService.getInstance();
	private static final String electionEventId = CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase();
	private static final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists = Collections.singletonList(
			new LongVoteCastReturnCodesAllowList(CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase(),
					Collections.singletonList("singleElement")));
	private static LongVoteCastReturnCodesAllowListsPayload longVoteCastReturnCodesAllowListsPayload;
	private static CryptoPrimitivesPayloadSignature signature;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {

		// Create payload.
		longVoteCastReturnCodesAllowListsPayload = new LongVoteCastReturnCodesAllowListsPayload(electionEventId,
				longVoteCastReturnCodesAllowLists);

		byte[] payloadHash = hashService.recursiveHash(longVoteCastReturnCodesAllowListsPayload);
		final X509Certificate certificate = SerializationUtils.generateTestCertificate();
		signature = new CryptoPrimitivesPayloadSignature(payloadHash, new X509Certificate[] { certificate });
		longVoteCastReturnCodesAllowListsPayload.setSignature(signature);

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		rootNode.set("electionEventId", mapper.readTree(mapper.writeValueAsString(electionEventId)));
		rootNode.set("longVoteCastReturnCodesAllowLists", mapper.readTree(mapper.writeValueAsString(longVoteCastReturnCodesAllowLists)));
		rootNode.set("signature", mapper.readTree(mapper.writeValueAsString(signature)));
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(longVoteCastReturnCodesAllowListsPayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected result")
	void deserializePayload() throws IOException {
		final LongVoteCastReturnCodesAllowListsPayload deserializedPayload = mapper.readValue(rootNode.toString(),
				LongVoteCastReturnCodesAllowListsPayload.class);
		assertEquals(longVoteCastReturnCodesAllowListsPayload, deserializedPayload);
		assertEquals(electionEventId, longVoteCastReturnCodesAllowListsPayload.getElectionEventId());
		assertEquals(longVoteCastReturnCodesAllowLists, longVoteCastReturnCodesAllowListsPayload.getLongVoteCastReturnCodesAllowLists());
		assertEquals(signature, longVoteCastReturnCodesAllowListsPayload.getSignature());
	}

	@Test
	@DisplayName("serialized then deserialized gives original object")
	void cycle() throws IOException {
		final LongVoteCastReturnCodesAllowListsPayload deserializedPayload = mapper.readValue(
				mapper.writeValueAsString(longVoteCastReturnCodesAllowListsPayload), LongVoteCastReturnCodesAllowListsPayload.class);

		assertEquals(longVoteCastReturnCodesAllowListsPayload, deserializedPayload);
	}

	@Test
	@DisplayName("constructed with invalid fields throws an exception")
	void testInvalidElectionEventContext() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListsPayload(null, longVoteCastReturnCodesAllowLists, signature)),
				() -> assertThrows(FailedValidationException.class,
						() -> new LongVoteCastReturnCodesAllowListsPayload("invalidElectionEventId", longVoteCastReturnCodesAllowLists, signature)),
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListsPayload(electionEventId, null, signature)),
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListsPayload(electionEventId, longVoteCastReturnCodesAllowLists, null)),

				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListsPayload(null, longVoteCastReturnCodesAllowLists)),
				() -> assertThrows(FailedValidationException.class,
						() -> new LongVoteCastReturnCodesAllowListsPayload("invalidElectionEventId", longVoteCastReturnCodesAllowLists)),
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListsPayload(electionEventId, null)));
	}

	@Test
	@DisplayName("equals give expected result")
	void testEquality() {
		final LongVoteCastReturnCodesAllowListsPayload same = new LongVoteCastReturnCodesAllowListsPayload(electionEventId,
				longVoteCastReturnCodesAllowLists, signature);
		final LongVoteCastReturnCodesAllowListsPayload different = new LongVoteCastReturnCodesAllowListsPayload(
				CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase(),
				longVoteCastReturnCodesAllowLists, signature);

		assertAll(
				() -> assertEquals(longVoteCastReturnCodesAllowListsPayload, longVoteCastReturnCodesAllowListsPayload),
				() -> assertEquals(longVoteCastReturnCodesAllowListsPayload, same),
				() -> assertNotEquals(longVoteCastReturnCodesAllowListsPayload, different),
				() -> assertNotEquals(null, longVoteCastReturnCodesAllowListsPayload),
				() -> assertNotEquals(1L, longVoteCastReturnCodesAllowListsPayload),
				() -> assertEquals(longVoteCastReturnCodesAllowListsPayload.hashCode(), same.hashCode())
		);
	}
}
