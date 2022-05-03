/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration.setupvoting;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.Arrays;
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

@DisplayName("A longVoteCastReturnCodesAllowList")
class LongVoteCastReturnCodesAllowListTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final String verificationCardSetId = CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase();
	private static LongVoteCastReturnCodesAllowList longVoteCastReturnCodesAllowList;
	private static final List<String> allowList = Arrays.asList("firstElement", "secondElement", "thirdElement");
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {

		// Create allow list.
		longVoteCastReturnCodesAllowList = new LongVoteCastReturnCodesAllowList(verificationCardSetId, allowList);

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		rootNode.set("verificationCardSetId", mapper.readTree(mapper.writeValueAsString(verificationCardSetId)));
		rootNode.set("allowList", mapper.readTree(mapper.writeValueAsString(allowList)));
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(longVoteCastReturnCodesAllowList);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected result")
	void deserializePayload() throws IOException {
		final LongVoteCastReturnCodesAllowList deserializedPayload = mapper.readValue(rootNode.toString(), LongVoteCastReturnCodesAllowList.class);
		assertEquals(longVoteCastReturnCodesAllowList, deserializedPayload);
		assertEquals(verificationCardSetId, longVoteCastReturnCodesAllowList.getVerificationCardSetId());
	}

	@Test
	@DisplayName("serialized then deserialized gives original object")
	void cycle() throws IOException {
		final LongVoteCastReturnCodesAllowList deserializedPayload =
				mapper.readValue(mapper.writeValueAsString(longVoteCastReturnCodesAllowList), LongVoteCastReturnCodesAllowList.class);

		assertEquals(longVoteCastReturnCodesAllowList, deserializedPayload);
	}

	@Test
	@DisplayName("constructed with invalid fields throws an exception")
	void testInvalidElectionEventContext() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowList(null, allowList)),
				() -> assertThrows(FailedValidationException.class,
						() -> new LongVoteCastReturnCodesAllowList("invalidVerificationCardSetId", allowList)),
				() -> assertThrows(NullPointerException.class,
						() -> new LongVoteCastReturnCodesAllowList(verificationCardSetId, null))
		);
	}

	@Test
	@DisplayName("equals give expected result")
	void testEquality() {
		final LongVoteCastReturnCodesAllowList same = new LongVoteCastReturnCodesAllowList(verificationCardSetId, allowList);
		final LongVoteCastReturnCodesAllowList different = new LongVoteCastReturnCodesAllowList(
				CryptoPrimitivesService.get().genRandomBase16String(32).toLowerCase(), allowList);

		assertAll(
				() -> assertEquals(longVoteCastReturnCodesAllowList, longVoteCastReturnCodesAllowList),
				() -> assertEquals(longVoteCastReturnCodesAllowList, same),
				() -> assertNotEquals(longVoteCastReturnCodesAllowList, different),
				() -> assertNotEquals(null, longVoteCastReturnCodesAllowList),
				() -> assertNotEquals(1L, longVoteCastReturnCodesAllowList),
				() -> assertEquals(longVoteCastReturnCodesAllowList.hashCode(), same.hashCode())
		);
	}
}
