/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.CryptoPrimitives;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.SerializationUtils;

class ElectionEventContextPayloadTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final HashService hashService = HashService.getInstance();
	private static ElectionEventContextPayload electionEventContextPayload;
	private static ObjectNode rootNode;
	private final static GqGroup encryptionGroup = SerializationUtils.getGqGroup();
	private static final CryptoPrimitives cryptoPrimitives = CryptoPrimitivesService.get();

	@BeforeAll
	static void setupAll() {

		// Create payload.
		final String electionEventId = cryptoPrimitives.genRandomBase16String(32).toLowerCase();
		List<VerificationCardSetContext> verificationCardSetContexts = new ArrayList<>();

		List<ControlComponentPublicKeys> combinedControlComponentPublicKeys = new ArrayList<>();

		IntStream.rangeClosed(1, 2).forEach((i) -> {
					verificationCardSetContexts.add(generatedVerificationCardSetContext());
				}
		);

		IntStream.rangeClosed(1, 4).forEach((nodeId) -> {
					combinedControlComponentPublicKeys.add(generateCombinedControlComponentPublicKeys(nodeId));
				}
		);

		ElGamalMultiRecipientPublicKey electoralBoardPublicKey = SerializationUtils.getPublicKey();

		List<ElGamalMultiRecipientPublicKey> ccrChoiceReturnCodePublicKeys = combinedControlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::getCcrChoiceReturnCodesEncryptionPublicKey).collect(Collectors.toList());

		ElGamalMultiRecipientPublicKey choiceReturnCodesPublicKey = IntStream.range(0, ccrChoiceReturnCodePublicKeys.get(0).size())
				.mapToObj(index -> {
					GqElement elementOne = ccrChoiceReturnCodePublicKeys.get(0).get(index);
					GqElement elementTwo = ccrChoiceReturnCodePublicKeys.get(1).get(index);
					GqElement elementThree = ccrChoiceReturnCodePublicKeys.get(2).get(index);
					GqElement elementFour = ccrChoiceReturnCodePublicKeys.get(3).get(index);
					return elementOne.multiply(elementTwo).multiply(elementThree).multiply(elementFour);
				}).collect(Collectors.collectingAndThen(Collectors.toList(), ElGamalMultiRecipientPublicKey::new));

		List<ElGamalMultiRecipientPublicKey> ccmElectionPublicKeys = combinedControlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::getCcmElectionPublicKey).collect(Collectors.toList());

		ElGamalMultiRecipientPublicKey electionPublicKey = IntStream.range(0, ccmElectionPublicKeys.get(0).size()).mapToObj(index -> {
			GqElement elementOne = ccmElectionPublicKeys.get(0).get(index);
			GqElement elementTwo = ccmElectionPublicKeys.get(1).get(index);
			GqElement elementThree = ccmElectionPublicKeys.get(2).get(index);
			return elementOne.multiply(elementTwo).multiply(elementThree).multiply(electoralBoardPublicKey.get(index));
		}).collect(Collectors.collectingAndThen(Collectors.toList(), ElGamalMultiRecipientPublicKey::new));

		ElectionEventContext electionEventContext = new ElectionEventContext(electionEventId, verificationCardSetContexts,
				combinedControlComponentPublicKeys, electoralBoardPublicKey, electionPublicKey, choiceReturnCodesPublicKey);

		electionEventContextPayload = new ElectionEventContextPayload(encryptionGroup, electionEventContext);

		byte[] payloadHash = hashService.recursiveHash(electionEventContextPayload);

		final X509Certificate certificate = SerializationUtils.generateTestCertificate();
		final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(payloadHash, new X509Certificate[] { certificate });
		electionEventContextPayload.setSignature(signature);

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		final JsonNode encryptionGroupNode = SerializationUtils.createEncryptionGroupNode(encryptionGroup);
		rootNode.set("encryptionGroup", encryptionGroupNode);

		final ObjectNode electionEventContextNode = mapper.createObjectNode();
		electionEventContextNode.put("electionEventId", electionEventId);

		final ObjectNode verificationCardSetContextsNode = mapper.createObjectNode();
		ArrayNode verificationCardSetContextsNodes = mapper.createArrayNode();
		for (VerificationCardSetContext verificationCardSetContext : verificationCardSetContexts) {
			ObjectNode verificationCardSetContextNode = mapper.createObjectNode();
			verificationCardSetContextNode.put("verificationCardSetId", verificationCardSetContext.getVerificationCardSetId());
			verificationCardSetContextNode.put("ballotBoxId", verificationCardSetContext.getBallotBoxId());
			verificationCardSetContextsNodes.add(verificationCardSetContextNode);
		}
		electionEventContextNode.set("verificationCardSetContexts", verificationCardSetContextsNodes);

		ArrayNode combinedControlComponentPublicKeysNodes = mapper.createArrayNode();

		for (ControlComponentPublicKeys combinedControlComponentPublicKey : combinedControlComponentPublicKeys) {
			ObjectNode combinedControlComponentPublicKeyNode = mapper.createObjectNode();
			combinedControlComponentPublicKeyNode.put("nodeId", combinedControlComponentPublicKey.getNodeId());

			ElGamalMultiRecipientPublicKey ccrChoiceReturnCodesEncryptionPublicKey = combinedControlComponentPublicKey.getCcrChoiceReturnCodesEncryptionPublicKey();
			ArrayNode ccrChoiceReturnCodesEncryptionPublicKeyElements = mapper.createArrayNode();
			for (GqElement element : ccrChoiceReturnCodesEncryptionPublicKey.getKeyElements()) {
				ccrChoiceReturnCodesEncryptionPublicKeyElements.add("0x" + element.toHashableForm());
			}

			ElGamalMultiRecipientPublicKey ccmElectionPublicKey = combinedControlComponentPublicKey.getCcmElectionPublicKey();
			ArrayNode ccmElectionPublicKeyElements = mapper.createArrayNode();
			for (GqElement element : ccmElectionPublicKey.getKeyElements()) {
				ccmElectionPublicKeyElements.add("0x" + element.toHashableForm());
			}

			combinedControlComponentPublicKeyNode.set("ccrChoiceReturnCodesEncryptionPublicKey", ccrChoiceReturnCodesEncryptionPublicKeyElements);
			combinedControlComponentPublicKeyNode.set("ccmElectionPublicKey", ccmElectionPublicKeyElements);
			combinedControlComponentPublicKeysNodes.add(combinedControlComponentPublicKeyNode);
		}

		electionEventContextNode.set("combinedControlComponentPublicKeys", combinedControlComponentPublicKeysNodes);

		ArrayNode electoralBoardPublicKeyNodeElements = mapper.createArrayNode();
		for (GqElement element : electoralBoardPublicKey.getKeyElements()) {
			electoralBoardPublicKeyNodeElements.add("0x" + element.toHashableForm());
		}
		electionEventContextNode.set("electoralBoardPublicKey", electoralBoardPublicKeyNodeElements);

		ArrayNode electionPublicKeyNodeElements = mapper.createArrayNode();
		for (GqElement element : electionPublicKey.getKeyElements()) {
			electionPublicKeyNodeElements.add("0x" + element.toHashableForm());
		}
		electionEventContextNode.set("electionPublicKey", electionPublicKeyNodeElements);

		ArrayNode choiceReturnCodesPublicKeyNodeElements = mapper.createArrayNode();
		for (GqElement element : choiceReturnCodesPublicKey.getKeyElements()) {
			choiceReturnCodesPublicKeyNodeElements.add("0x" + element.toHashableForm());
		}
		electionEventContextNode.set("choiceReturnCodesPublicKey", choiceReturnCodesPublicKeyNodeElements);

		rootNode.set("electionEventContext", electionEventContextNode);

		final JsonNode signatureNode = SerializationUtils.createSignatureNode(signature);
		rootNode.set("signature", signatureNode);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(electionEventContextPayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws IOException {
		final ElectionEventContextPayload deserializedPayload = mapper.readValue(rootNode.toString(), ElectionEventContextPayload.class);
		assertEquals(electionEventContextPayload, deserializedPayload);
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws IOException {
		final ElectionEventContextPayload deserializedPayload = mapper
				.readValue(mapper.writeValueAsString(electionEventContextPayload), ElectionEventContextPayload.class);

		assertEquals(electionEventContextPayload, deserializedPayload);
	}

	private static ControlComponentPublicKeys generateCombinedControlComponentPublicKeys(int nodeId) {
		ElGamalMultiRecipientPublicKey ccrChoiceReturnCodesEncryptionPublicKey = SerializationUtils.getPublicKey();
		ElGamalMultiRecipientPublicKey ccmElectionPublicKey = SerializationUtils.getPublicKey();
		return new ControlComponentPublicKeys(nodeId, ccrChoiceReturnCodesEncryptionPublicKey, ccmElectionPublicKey);
	}

	private static VerificationCardSetContext generatedVerificationCardSetContext() {
		String verificationCardSetId = cryptoPrimitives.genRandomBase16String(32);
		String ballotBoxId = cryptoPrimitives.genRandomBase16String(32);
		return new VerificationCardSetContext(verificationCardSetId, ballotBoxId);
	}

	@Test
	@DisplayName("test ElectionEventContext constructor validation")
	void testInvalidElectionEventContext() {
		VerificationCardSetContext verificationCardSetContextOne = new VerificationCardSetContext("verificationCardSetId1", "ballotBoxId1");
		VerificationCardSetContext verificationCardSetContextTwo = new VerificationCardSetContext("verificationCardSetId1", "ballotBoxId2");
		VerificationCardSetContext verificationCardSetContextThree = new VerificationCardSetContext("verificationCardSetId2", "ballotBoxId1");
		VerificationCardSetContext verificationCardSetContextFour = new VerificationCardSetContext("verificationCardSetId2", "ballotBoxId4");

		final String electionEventId = cryptoPrimitives.genRandomBase16String(32).toLowerCase();

		List<VerificationCardSetContext> duplicateVerificationCardSetIds = new ArrayList<>();

		List<ControlComponentPublicKeys> emptyCombinedContoleComponentPublicKeys = new ArrayList();
		ElGamalMultiRecipientPublicKey testElectoralBoardPublicKey = SerializationUtils.getPublicKey();
		ElGamalMultiRecipientPublicKey testElectionPublicKey = SerializationUtils.getPublicKey();
		ElGamalMultiRecipientPublicKey testChoiceReturnCodesPublicKey = SerializationUtils.getPublicKey();
		final IllegalArgumentException emptyIllegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, duplicateVerificationCardSetIds, emptyCombinedContoleComponentPublicKeys,
						testElectoralBoardPublicKey, testElectionPublicKey, testChoiceReturnCodesPublicKey));
		assertEquals("VerificationCardSetContexts cannot be empty.", emptyIllegalArgumentException.getMessage());

		duplicateVerificationCardSetIds.add(verificationCardSetContextOne);
		duplicateVerificationCardSetIds.add(verificationCardSetContextTwo);

		final IllegalArgumentException duplicateVerificationCardSetIdsIllegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, duplicateVerificationCardSetIds, emptyCombinedContoleComponentPublicKeys,
						testElectoralBoardPublicKey, testElectionPublicKey, testChoiceReturnCodesPublicKey));
		assertEquals("VerificationCardSetContexts cannot contain duplicate VerificationCardSetIds.",
				duplicateVerificationCardSetIdsIllegalArgumentException.getMessage());

		List<VerificationCardSetContext> duplicateBallotBoxIds = new ArrayList<>();
		duplicateBallotBoxIds.add(verificationCardSetContextOne);
		duplicateBallotBoxIds.add(verificationCardSetContextThree);

		final IllegalArgumentException duplicateBallotBoxIdsIllegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, duplicateBallotBoxIds, emptyCombinedContoleComponentPublicKeys,
						testElectoralBoardPublicKey, testElectionPublicKey, testChoiceReturnCodesPublicKey));
		assertEquals("VerificationCardSetContexts cannot contain duplicate BallotBoxIds.",
				duplicateBallotBoxIdsIllegalArgumentException.getMessage());

		List<VerificationCardSetContext> correctVerificationCardSetContexts = new ArrayList<>();
		correctVerificationCardSetContexts.add(verificationCardSetContextOne);
		correctVerificationCardSetContexts.add(verificationCardSetContextFour);

		List<ControlComponentPublicKeys> controlComponentPublicKeys = new ArrayList<>();
		final IllegalArgumentException emptyCombinedControlComponentPublicKeysIllegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, correctVerificationCardSetContexts, controlComponentPublicKeys,
						testElectoralBoardPublicKey, testElectionPublicKey, testChoiceReturnCodesPublicKey));

		assertEquals("CombinedControlComponentPublicKeys cannot be empty.",
				emptyCombinedControlComponentPublicKeysIllegalArgumentException.getMessage());

		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(null, correctVerificationCardSetContexts, emptyCombinedContoleComponentPublicKeys,
						testElectoralBoardPublicKey, testElectionPublicKey, testChoiceReturnCodesPublicKey));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, null, emptyCombinedContoleComponentPublicKeys, testElectoralBoardPublicKey,
						testElectionPublicKey, testChoiceReturnCodesPublicKey));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, correctVerificationCardSetContexts, null, testElectoralBoardPublicKey,
						testElectionPublicKey, testChoiceReturnCodesPublicKey));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, correctVerificationCardSetContexts, emptyCombinedContoleComponentPublicKeys, null,
						testElectionPublicKey, testChoiceReturnCodesPublicKey));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, correctVerificationCardSetContexts, emptyCombinedContoleComponentPublicKeys,
						testElectoralBoardPublicKey, null, testChoiceReturnCodesPublicKey));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, correctVerificationCardSetContexts, emptyCombinedContoleComponentPublicKeys,
						testElectoralBoardPublicKey, testElectionPublicKey, null));

	}
}