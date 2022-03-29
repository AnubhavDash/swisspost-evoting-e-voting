/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.sendvote;

import static ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap.RABBITMQ_EXCHANGE;
import static ch.post.it.evoting.domain.SharedQueue.PARTIAL_DECRYPT_PCC_REQUEST_PATTERN;
import static ch.post.it.evoting.domain.SharedQueue.PARTIAL_DECRYPT_PCC_RESPONSE_PATTERN;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Arrays;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.ControlComponentsApplicationBootstrap;
import ch.post.it.evoting.controlcomponents.CryptolibPayloadSignatureService;
import ch.post.it.evoting.controlcomponents.ExactlyOnceProcessor;
import ch.post.it.evoting.controlcomponents.ExactlyOnceTask;
import ch.post.it.evoting.controlcomponents.Messages;
import ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeysService;
import ch.post.it.evoting.controlcomponents.keymanagement.KeysManager;
import ch.post.it.evoting.controlcomponents.voting.EncryptedVerifiableVoteService;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.Context;
import ch.post.it.evoting.domain.ContextIds;
import ch.post.it.evoting.domain.election.model.messaging.PayloadSignatureException;
import ch.post.it.evoting.domain.voting.sendvote.EncryptedVerifiableVote;
import ch.post.it.evoting.domain.voting.sendvote.EncryptedVerifiableVotePayload;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCC;
import ch.post.it.evoting.domain.voting.sendvote.PartiallyDecryptedEncryptedPCCPayload;

/**
 * Consumes the messages asking for the partial decryption of the encrypted Partial Choice Return Codes.
 */
@Service
public class PartialDecryptProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(PartialDecryptProcessor.class);

	private final KeysManager keysManager;
	private final RabbitTemplate rabbitTemplate;
	private final PartialDecryptService partialDecryptService;
	private final ElectionSigningKeysService electionSigningKeysService;
	private final CryptolibPayloadSignatureService cryptolibPayloadSignatureService;
	private final ObjectMapper objectMapper;
	private final ExactlyOnceProcessor exactlyOnceProcessor;
	private final EncryptedVerifiableVoteService encryptedVerifiableVoteService;

	private String responseQueue;

	@Value("${nodeID}")
	private int nodeId;

	public PartialDecryptProcessor(
			final KeysManager keysManager,
			final ObjectMapper objectMapper,
			final RabbitTemplate rabbitTemplate,
			final PartialDecryptService partialDecryptService,
			final ElectionSigningKeysService electionSigningKeysService,
			final CryptolibPayloadSignatureService cryptolibPayloadSignatureService,
			final EncryptedVerifiableVoteService encryptedVerifiableVoteService,
			final ExactlyOnceProcessor exactlyOnceProcessor) {
		this.objectMapper = objectMapper;
		this.keysManager = keysManager;
		this.rabbitTemplate = rabbitTemplate;
		this.partialDecryptService = partialDecryptService;
		this.electionSigningKeysService = electionSigningKeysService;
		this.cryptolibPayloadSignatureService = cryptolibPayloadSignatureService;
		this.exactlyOnceProcessor = exactlyOnceProcessor;
		this.encryptedVerifiableVoteService = encryptedVerifiableVoteService;
	}

	@PostConstruct
	public void initQueue() {
		responseQueue = String.format("%s%s", PARTIAL_DECRYPT_PCC_RESPONSE_PATTERN, nodeId);
	}

	@RabbitListener(queues = PARTIAL_DECRYPT_PCC_REQUEST_PATTERN + "${nodeID}", id =
			ControlComponentsApplicationBootstrap.CHOICE_CODES_CONTAINER_PREFIX
					+ ".verification.decryption.request.queue", autoStartup = "false")
	public void onMessage(final Message message) throws IOException {

		final String correlationId = message.getMessageProperties().getCorrelationId();
		checkNotNull(correlationId, "Correlation Id must not be null.");

		// Deserialize message.
		final byte[] messageBytes = message.getBody();
		final EncryptedVerifiableVotePayload encryptedVerifiableVotePayload = objectMapper.readValue(messageBytes,
				EncryptedVerifiableVotePayload.class);

		// Verify payload signature and consistency.
		verifyPayload(encryptedVerifiableVotePayload);

		// Construct request command.
		final ContextIds contextIds = encryptedVerifiableVotePayload.getEncryptedVerifiableVote().getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();
		final String verificationCardId = contextIds.getVerificationCardId();

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
		LOGGER.info("Received partial decrypt request. [contextId: {}, correlationId: {}, nodeId: {}]", contextId, correlationId, nodeId);

		// Perform the partial decryption and create response payload.
		final ExactlyOnceTask partiallyDecryptInput = new ExactlyOnceTask.Builder()
				.setCorrelationId(correlationId)
				.setContextId(contextId)
				.setContext(Context.VOTING_RETURN_CODES_PARTIAL_DECRYPT_PCC.toString())
				.setTask(() -> generatePartiallyDecryptedEncryptedPayload(encryptedVerifiableVotePayload))
				.setRequestContent(messageBytes)
				.build();
		final byte[] payloadBytes = exactlyOnceProcessor.process(partiallyDecryptInput);

		final Message responseMessage = Messages.createMessage(correlationId, payloadBytes);

		rabbitTemplate.send(RABBITMQ_EXCHANGE, responseQueue, responseMessage);
		LOGGER.info("Partial decryption response sent. [contextIds: {}]", contextIds);
	}

	private void verifyPayload(final EncryptedVerifiableVotePayload encryptedVerifiableVotePayload) {

		final ContextIds contextIds = encryptedVerifiableVotePayload.getEncryptedVerifiableVote().getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final String verificationCardSetId = contextIds.getVerificationCardSetId();

		// Verify signature.
		// Currently, the EncryptedVerifiableVote is not signed (empty signature) because the voting-server does not have a signing key.
		final CryptoPrimitivesPayloadSignature signature = encryptedVerifiableVotePayload.getSignature();
		if (signature == null) {
			throw new IllegalArgumentException(
					String.format("The EncryptedVerifiableVotePayload signature is invalid. [contextIds: %s]", contextIds));
		}

		// Verify consistency.
		final ElGamalEncryptionParameters encryptionParameters;
		try {
			encryptionParameters = keysManager.getEncryptionParameters(electionEventId, verificationCardSetId);
		} catch (KeyManagementException e) {
			throw new IllegalStateException(String.format("Could not retrieve encryption parameters. [electionEventId: %s, verificationCardSetId: %s]",
					electionEventId, verificationCardSetId));
		}
		final GqGroup ccGqGroup = new GqGroup(encryptionParameters.getP(), encryptionParameters.getQ(), encryptionParameters.getG());

		if (!encryptedVerifiableVotePayload.getEncryptionGroup().equals(ccGqGroup)) {
			throw new IllegalArgumentException(
					String.format("The payload's group is different from the control-component's group. [contextIds: %s]", contextIds));
		}
	}

	private byte[] generatePartiallyDecryptedEncryptedPayload(
			final EncryptedVerifiableVotePayload encryptedVerifiableVotePayload) {
		final EncryptedVerifiableVote encryptedVerifiableVote = encryptedVerifiableVotePayload.getEncryptedVerifiableVote();
		final ContextIds contextIds = encryptedVerifiableVote.getContextIds();
		final String electionEventId = contextIds.getElectionEventId();
		final GqGroup gqGroup = encryptedVerifiableVote.getEncryptedVote().getGroup();

		encryptedVerifiableVoteService.save(encryptedVerifiableVote);

		// Perform partial decryption.
		final PartiallyDecryptedEncryptedPCC partiallyDecryptedEncryptedPCC = partialDecryptService.performPartialDecrypt(encryptedVerifiableVote);

		// Create and sign response payload.
		final PartiallyDecryptedEncryptedPCCPayload payload = new PartiallyDecryptedEncryptedPCCPayload(gqGroup, partiallyDecryptedEncryptedPCC,
				encryptedVerifiableVotePayload.getRequestId());

		final PrivateKey signingKey;
		final X509Certificate[] certificateChain;
		try {
			signingKey = electionSigningKeysService.getElectionSigningPrivateKey(electionEventId);
			certificateChain = electionSigningKeysService.getElectionSigningCertificateChain(electionEventId);
		} catch (KeyManagementException e) {
			throw new IllegalStateException("Could not retrieve election signing private key and certificate chain", e);
		}

		final PartiallyDecryptedEncryptedPCCPayload signedPayload;
		try {
			signedPayload = cryptolibPayloadSignatureService.sign(payload, signingKey, certificateChain);
		} catch (PayloadSignatureException e) {
			throw new IllegalStateException("Could not sign payload.", e);
		}
		LOGGER.info("Successfully signed partially decrypted encrypted pcc payload. [contextIds: {}]", contextIds);

		try {
			return objectMapper.writeValueAsBytes(signedPayload);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("Could not serialize partially decrypted encrypted PCC payload", e);
		}
	}

}
