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

@DisplayName("A longVoteCastReturnCodesAllowListsResponsePayload")
class LongVoteCastReturnCodesAllowListsResponsePayloadTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final HashService hashService = HashService.getInstance();
	private static final int NODE_ID = 1;
	private static final String electionEventId = CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase();
	private static LongVoteCastReturnCodesAllowListsResponsePayload longVoteCastReturnCodesAllowListsResponsePayload;
	private static CryptoPrimitivesPayloadSignature signature;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {

		// Create payload.
		longVoteCastReturnCodesAllowListsResponsePayload = new LongVoteCastReturnCodesAllowListsResponsePayload(NODE_ID, electionEventId);

		byte[] payloadHash = hashService.recursiveHash(longVoteCastReturnCodesAllowListsResponsePayload);
		final X509Certificate certificate = SerializationUtils.generateTestCertificate();
		signature = new CryptoPrimitivesPayloadSignature(payloadHash, new X509Certificate[] { certificate });
		longVoteCastReturnCodesAllowListsResponsePayload.setSignature(signature);

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		rootNode.set("nodeId", mapper.readTree(mapper.writeValueAsString(NODE_ID)));
		rootNode.set("electionEventId", mapper.readTree(mapper.writeValueAsString(electionEventId)));
		rootNode.set("signature", mapper.readTree(mapper.writeValueAsString(signature)));
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(longVoteCastReturnCodesAllowListsResponsePayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected result")
	void deserializePayload() throws IOException {
		final LongVoteCastReturnCodesAllowListsResponsePayload deserializedPayload = mapper.readValue(rootNode.toString(),
				LongVoteCastReturnCodesAllowListsResponsePayload.class);
		assertEquals(longVoteCastReturnCodesAllowListsResponsePayload, deserializedPayload);
		assertEquals(NODE_ID, longVoteCastReturnCodesAllowListsResponsePayload.getNodeId());
		assertEquals(electionEventId, longVoteCastReturnCodesAllowListsResponsePayload.getElectionEventId());
		assertEquals(signature, longVoteCastReturnCodesAllowListsResponsePayload.getSignature());
	}

	@Test
	@DisplayName("serialized then deserialized gives original object")
	void cycle() throws IOException {
		final LongVoteCastReturnCodesAllowListsResponsePayload deserializedPayload = mapper.readValue(
				mapper.writeValueAsString(longVoteCastReturnCodesAllowListsResponsePayload), LongVoteCastReturnCodesAllowListsResponsePayload.class);

		assertEquals(longVoteCastReturnCodesAllowListsResponsePayload, deserializedPayload);
	}

	@Test
	@DisplayName("constructed with invalid fields throws an exception")
	void testInvalidElectionEventContext() {
		assertAll(
				() -> assertThrows(NullPointerException.class, () -> new LongVoteCastReturnCodesAllowListsResponsePayload(NODE_ID, null, signature)),
				() -> assertThrows(FailedValidationException.class,
						() -> new LongVoteCastReturnCodesAllowListsResponsePayload(NODE_ID, "invalidElectionEventId", signature)),
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListsResponsePayload(NODE_ID, electionEventId, null)),

				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowListsResponsePayload(NODE_ID, null)),
				() -> assertThrows(FailedValidationException.class,
						() -> new LongVoteCastReturnCodesAllowListsResponsePayload(NODE_ID, "invalidElectionEventId")));
	}

	@Test
	@DisplayName("equals give expected result")
	void testEquality() {
		final LongVoteCastReturnCodesAllowListsResponsePayload same = new LongVoteCastReturnCodesAllowListsResponsePayload(NODE_ID, electionEventId,
				signature);
		final LongVoteCastReturnCodesAllowListsResponsePayload different = new LongVoteCastReturnCodesAllowListsResponsePayload(NODE_ID,
				CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase(), signature);

		assertAll(
				() -> assertEquals(longVoteCastReturnCodesAllowListsResponsePayload, longVoteCastReturnCodesAllowListsResponsePayload),
				() -> assertEquals(longVoteCastReturnCodesAllowListsResponsePayload, same),
				() -> assertNotEquals(longVoteCastReturnCodesAllowListsResponsePayload, different),
				() -> assertNotEquals(null, longVoteCastReturnCodesAllowListsResponsePayload),
				() -> assertNotEquals(1L, longVoteCastReturnCodesAllowListsResponsePayload),
				() -> assertEquals(longVoteCastReturnCodesAllowListsResponsePayload.hashCode(), same.hashCode())
		);
	}
}
