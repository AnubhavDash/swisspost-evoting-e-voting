/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.sendvote;

import static ch.post.it.evoting.controlcomponents.voting.sendvote.PartialDecryptPCCService.PartialDecryptPCCInput;
import static ch.post.it.evoting.controlcomponents.voting.sendvote.PartialDecryptPCCService.PartialDecryptPCCInputBuilder;
import static ch.post.it.evoting.controlcomponents.voting.sendvote.PartialDecryptPCCService.PartialDecryptPCCOutput;
import static ch.post.it.evoting.controlcomponents.voting.sendvote.VerifyBallotCCRService.VerifyBallotCCRInput;
import static ch.post.it.evoting.controlcomponents.voting.sendvote.VerifyBallotCCRService.VerifyBallotCCRInputBuilder;

import java.io.UncheckedIOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.domain.VerificationCardPublicKeyExtendedRepository;
import ch.post.it.evoting.controlcomponents.voting.ReturnCodesNodeContext;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPublicKey;
import ch.post.it.evoting.cryptoprimitives.domain.VotingOptionsConstants;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.cryptoadapters.CryptoAdapters;
import ch.post.it.evoting.domain.voting.sendvote.EncryptedVerifiableVote;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;

/**
 * Verifies the encrypted vote's zero-knowledge proofs and partially decrypts the partial Choice Return Codes.
 */
@Service
public class PartialDecryptService {

	private static final Logger LOGGER = LoggerFactory.getLogger(PartialDecryptService.class);
	private static final int BODY_POS = 1;
	private static final String SEPARATOR = "\\.";

	private final VerifyBallotCCRService verifyBallotCCRService;
	private final PartialDecryptPCCService partialDecryptPCCService;
	private final VerificationCardPublicKeyExtendedRepository verificationCardPublicKeyExtendedRepository;

	@Value("${nodeID}")
	private int nodeId;

	public PartialDecryptService(
			final VerifyBallotCCRService verifyBallotCCRService,
			final PartialDecryptPCCService partialDecryptPCCService,
			final VerificationCardPublicKeyExtendedRepository verificationCardPublicKeyExtendedRepository) {
		this.verifyBallotCCRService = verifyBallotCCRService;
		this.partialDecryptPCCService = partialDecryptPCCService;
		this.verificationCardPublicKeyExtendedRepository = verificationCardPublicKeyExtendedRepository;
	}

	/**
	 * Verifies the {@link EncryptedVerifiableVote} in the VerifyBallotCCR_j algorithm and then partially decrypts the encrypted partial Choice Return
	 * Codes with the CCR_j Choice Return Codes encryption secret key in the PartialDecryptPCC_j algorithm.
	 *
	 * @param encryptedVerifiableVote the object containing the encrypted vote and the corresponding zero-knowledge proofs.
	 * @return the partially decrypted encrypted Partial Choice Return Codes as a {@link PartiallyDecryptedEncryptedPCC}.
	 */
	PartiallyDecryptedEncryptedPCC performPartialDecrypt(final EncryptedVerifiableVote encryptedVerifiableVote) {

		final ContextIds contextIds = encryptedVerifiableVote.getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();
		final GqGroup gqGroup = encryptedVerifiableVote.getEncryptedVote().getGroup();

		LOGGER.debug("Starting partial decryption of partial Choice Return Codes. [contextIds: {}]", contextIds);

		// Verify the encrypted vote's zero-knowledge proofs.
		final ReturnCodesNodeContext context = new ReturnCodesNodeContext(nodeId, electionEventId, verificationCardSetId, gqGroup);

		final GqElement verificationCardPublicKey =
				verificationCardPublicKeyExtendedRepository.findById(electionEventId, verificationCardId, verificationCardSetId)
						.orElseThrow(() -> new IllegalArgumentException(
								String.format("No key found for id. [electionEventId: %s, verificationCardId: %s, verificationCardSetId: %s]",
										electionEventId, verificationCardId, verificationCardSetId)))
						.getVerificationCardPublicKey()
						.get(0);

		final GqElement identityGqElement = GqElement.GqElementFactory.fromValue(BigInteger.ONE, gqGroup);
		final ElGamalMultiRecipientPublicKey identityPublicKey = Stream.generate(() -> identityGqElement)
				.limit(VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS)
				.collect(Collectors.collectingAndThen(Collectors.toList(), ElGamalMultiRecipientPublicKey::new));

		final ZqElement zeroZqElement = ZqElement.create(BigInteger.ZERO, ZqGroup.sameOrderAs(gqGroup));
		final ElGamalMultiRecipientPrivateKey zeroPrivateKey = Stream.generate(() -> zeroZqElement)
				.limit(VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS)
				.collect(Collectors.collectingAndThen(Collectors.toList(), ElGamalMultiRecipientPrivateKey::new));

		final VerifyBallotCCRInput input = new VerifyBallotCCRInputBuilder()
				.setVerificationCardId(verificationCardId)
				.setEncryptedVote(encryptedVerifiableVote.getEncryptedVote())
				.setExponentiatedEncryptedVote(encryptedVerifiableVote.getExponentiatedEncryptedVote())
				.setEncryptedPartialChoiceReturnCodes(encryptedVerifiableVote.getEncryptedPartialChoiceReturnCodes())
				.setVerificationCardPublicKey(verificationCardPublicKey)
				.setElectionPublicKey(getElectionPublicKey(encryptedVerifiableVote.getElectionPublicKey()))
				.setChoiceReturnCodesEncryptionPublicKey(identityPublicKey)
				.setExponentiationProof(encryptedVerifiableVote.getExponentiationProof())
				.setPlaintextEqualityProof(encryptedVerifiableVote.getPlaintextEqualityProof())
				.build();

		if (!verifyBallotCCRService.verifyBallotCCR(context, input)) {
			LOGGER.error("The client's encrypted vote zero-knowledge proofs are invalid. [contextIds: {}]", contextIds);
			throw new IllegalArgumentException("The client's encrypted vote zero-knowledge proofs are invalid.");
		}

		LOGGER.debug("The client's encrypted vote zero-knowledge proofs are valid. [contextIds: {}]", contextIds);

		// Perform partial decryption of the encrypted partial Choice Return codes.
		final PartialDecryptPCCInput partialDecryptPCCInput = new PartialDecryptPCCInputBuilder()
				.setVerificationCardId(verificationCardId)
				.setEncryptedVote(encryptedVerifiableVote.getEncryptedVote())
				.setExponentiatedEncryptedVote(encryptedVerifiableVote.getExponentiatedEncryptedVote())
				.setEncryptedPartialChoiceReturnCodes(encryptedVerifiableVote.getEncryptedPartialChoiceReturnCodes())
				.setCcrjChoiceReturnCodesEncryptionPublicKey(identityPublicKey)
				.setCcrjChoiceReturnCodesEncryptionSecretKey(zeroPrivateKey)
				.createPartialDecryptPCCInput();
		final PartialDecryptPCCOutput partialDecryptPCCOutput = partialDecryptPCCService.partialDecryptPCC(context, partialDecryptPCCInput);

		LOGGER.info("Successfully partially decrypted the encrypted partial Choice Return Codes. [contextIds: {}]", contextIds);

		final GroupVector<GqElement, GqGroup> exponentiatedGammas = partialDecryptPCCOutput.getExponentiatedGammas();
		final GroupVector<ExponentiationProof, ZqGroup> exponentiationProofs = partialDecryptPCCOutput.getExponentiationProofs();

		return new PartiallyDecryptedEncryptedPCC(contextIds, nodeId, exponentiatedGammas, exponentiationProofs);
	}

	/**
	 * Currently, we do not verify the signature of the jwt because we don't have the admin board public key. This will be removed once the CCs have
	 * the election public key in their database.
	 */
	private ElGamalMultiRecipientPublicKey getElectionPublicKey(final String electionPublicKeyJwt) {

		final String bodyBase64 = electionPublicKeyJwt.split(SEPARATOR)[BODY_POS];
		final String bodyString = new String(Base64.getDecoder().decode(bodyBase64), StandardCharsets.UTF_8);

		final ObjectMapper objectMapper = new ObjectMapper();
		final JsonNode jsonNode;
		try {
			jsonNode = objectMapper.readTree(bodyString);
		} catch (JsonProcessingException e) {
			throw new UncheckedIOException("Could not retrieve election public key node", e);
		}
		final String encodedElectionPublicKey = jsonNode.get("objectToSign").get("publicKey").asText();

		final ElGamalPublicKey electionPublicKey;
		try {
			electionPublicKey = ElGamalPublicKey.fromJson(
					new String(Base64.getDecoder().decode(encodedElectionPublicKey), StandardCharsets.UTF_8));
		} catch (GeneralCryptoLibException e) {
			throw new IllegalStateException("Could not deserialize election public key", e);
		}

		return CryptoAdapters.convert(electionPublicKey);
	}

}
