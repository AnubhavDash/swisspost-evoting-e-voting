/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.service;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigInteger;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.configuration.ElectionContextResponsePayload;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;
import ch.post.it.evoting.domain.configuration.ElectionEventContextPayload;
import ch.post.it.evoting.domain.election.EncryptionParameters;
import ch.post.it.evoting.domain.election.VoteVerificationContextData;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.DuplicateEntryException;
import ch.post.it.evoting.votingserver.commons.beans.exceptions.ResourceNotFoundException;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitConsumer;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitException;
import ch.post.it.evoting.votingserver.voteverification.domain.common.VotingClientPublicKeys;
import ch.post.it.evoting.votingserver.voteverification.domain.model.content.VerificationContent;
import ch.post.it.evoting.votingserver.voteverification.domain.model.content.VerificationContentRepository;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventContextEntity;
import ch.post.it.evoting.votingserver.voteverification.domain.model.electioncontext.ElectionEventContextRepository;
import ch.post.it.evoting.votingserver.voteverification.infrastructure.remote.MessageBrokerOrchestratorClient;

/**
 * Saves the election event context - in interaction with the control components. Retrieves the voting client public keys.
 */
@Stateless
public class ElectionEventContextService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ElectionEventContextService.class);

	private static final String GROUP = "group";

	private final ObjectMapper objectMapper;
	private final ElectionEventContextRepository electionEventContextRepository;
	private final VerificationContentRepository verificationContentRepository;
	private final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient;

	@Inject
	ElectionEventContextService(final ObjectMapper objectMapper,
			final ElectionEventContextRepository electionEventContextRepository,
			final VerificationContentRepository verificationContentRepository,
			final MessageBrokerOrchestratorClient messageBrokerOrchestratorClient) {
		this.objectMapper = objectMapper;
		this.electionEventContextRepository = electionEventContextRepository;
		this.verificationContentRepository = verificationContentRepository;
		this.messageBrokerOrchestratorClient = messageBrokerOrchestratorClient;
	}

	/**
	 * Saves the election event context.
	 *
	 * @param electionEventContextPayload the request payload.
	 * @return the ElectionContextResponsePayloads of all the control components.
	 * @throws DuplicateEntryException if the election event context is already saved in the database.
	 * @throws UncheckedIOException    if an error occurs while serializing the election event context.
	 * @throws RetrofitException       if an error occurs while saving from the message broker orchestrator.
	 */
	public List<ElectionContextResponsePayload> saveElectionEventContext(final ElectionEventContextPayload electionEventContextPayload)
			throws DuplicateEntryException, RetrofitException {
		checkNotNull(electionEventContextPayload);

		final String electionEventId = electionEventContextPayload.getElectionEventContext().getElectionEventId();

		// save election event context in vote verification
		electionEventContextRepository.save(getElectionEventContextEntity(electionEventContextPayload.getElectionEventContext()));
		LOGGER.info("Election event context successfully saved in vote verification. [electionEventId: {}]", electionEventId);

		// save election event context in control components
		List<ElectionContextResponsePayload> electionContextResponsePayloads = RetrofitConsumer.processResponse(
				messageBrokerOrchestratorClient.saveElectionEventContext(electionEventId, electionEventContextPayload));
		LOGGER.info("Election event context successfully saved in control components. [electionEventId: {}]", electionEventId);

		return electionContextResponsePayloads;
	}

	/**
	 * Retrieves the election event context for a given election event id and recovers the voting client public keys using the given tenant id,
	 * election event id and verification card set id.
	 *
	 * @param tenantId              the tenant id.
	 * @param electionEventId       the election event id.
	 * @param verificationCardSetId the verification card set id.
	 * @return the voting client public keys.
	 * @throws ResourceNotFoundException if
	 *                                   <ul>
	 *                                   	<li>There is no election event context with the given election event id.</li>
	 *                                   	<li>There is no verification content with the given tenant id, election event id and verification card set id.</li>
	 *                                   </ul>
	 * @throws JsonProcessingException   if the vote verification context data could not be deserialized.
	 */
	public VotingClientPublicKeys getVotingClientPublicKeys(final String tenantId, final String electionEventId,
			final String verificationCardSetId) throws ResourceNotFoundException, JsonProcessingException {
		checkNotNull(tenantId);
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		// retrieve the election event context
		final ElectionEventContextEntity electionEventContextEntity;
		try {
			electionEventContextEntity = electionEventContextRepository.findByElectionEventId(electionEventId);
			LOGGER.info("Election event context found. [electionEventId: {}]", electionEventId);
		} catch (final ResourceNotFoundException e) {
			LOGGER.error("Election event context not found. [electionEventId: {}]", electionEventId);
			throw e;
		}

		// retrieve group
		final VerificationContent verificationContent;
		try {
			verificationContent = verificationContentRepository.findByTenantIdElectionEventIdVerificationCardSetId(tenantId, electionEventId,
					verificationCardSetId);
			LOGGER.info("Verification content found. [tenantId: {}, electionEventId: {}, verificationCardSetId: {}]", tenantId, electionEventId,
					verificationCardSetId);
		} catch (final ResourceNotFoundException e) {
			LOGGER.error("Verification content not found. [tenantId: {}, electionEventId: {}, verificationCardSetId: {}]", tenantId, electionEventId,
					verificationCardSetId);
			throw e;
		}
		final VoteVerificationContextData voteVerificationContextData = objectMapper.readValue(verificationContent.getJson(),
				VoteVerificationContextData.class);
		final EncryptionParameters encryptionParameters = voteVerificationContextData.getEncryptionParameters();
		final BigInteger p = new BigInteger(encryptionParameters.getP());
		final BigInteger q = new BigInteger(encryptionParameters.getQ());
		final BigInteger g = new BigInteger(encryptionParameters.getG());
		final GqGroup gqGroup = new GqGroup(p, q, g);
		LOGGER.info("Successfully retrieved the group.");

		// deserialize the voting client public keys
		final ElGamalMultiRecipientPublicKey electionPublicKey;
		final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;
		try {
			electionPublicKey = objectMapper.reader()
					.withAttribute(GROUP, gqGroup)
					.readValue(electionEventContextEntity.getElectionPublicKey(), ElGamalMultiRecipientPublicKey.class);
			choiceReturnCodesEncryptionPublicKey = objectMapper.reader()
					.withAttribute(GROUP, gqGroup)
					.readValue(electionEventContextEntity.getChoiceReturnCodesEncryptionPublicKey(), ElGamalMultiRecipientPublicKey.class);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to deserialize the voting client public keys. [electionEventId: %s]",
					electionEventContextEntity.getElectionEventId()), e);
		}

		LOGGER.info("Voting client public keys recovered. [electionEventId: {}]", electionEventId);
		return new VotingClientPublicKeys(gqGroup, electionPublicKey, choiceReturnCodesEncryptionPublicKey);
	}

	private ElectionEventContextEntity getElectionEventContextEntity(final ElectionEventContext electionEventContext) {
		final ElectionEventContextEntity electionEventContextEntity = new ElectionEventContextEntity();
		electionEventContextEntity.setElectionEventId(electionEventContext.getElectionEventId());
		electionEventContextEntity.setStartTime(electionEventContext.getStartTime());
		electionEventContextEntity.setFinishTime(electionEventContext.getFinishTime());

		final byte[] serializedCombinedControlComponentPublicKeys;
		final byte[] serializedElectoralBoardPublicKey;
		final byte[] serializedElectionPublicKey;
		final byte[] serializedChoiceReturnCodesPublicKey;
		try {
			serializedCombinedControlComponentPublicKeys = objectMapper.writeValueAsBytes(
					electionEventContext.getCombinedControlComponentPublicKeys());
			serializedElectoralBoardPublicKey = objectMapper.writeValueAsBytes(electionEventContext.getElectoralBoardPublicKey());
			serializedElectionPublicKey = objectMapper.writeValueAsBytes(electionEventContext.getElectionPublicKey());
			serializedChoiceReturnCodesPublicKey = objectMapper.writeValueAsBytes(electionEventContext.getChoiceReturnCodesEncryptionPublicKey());

		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException("Failed to serialize election event context.", e);
		}
		electionEventContextEntity.setCombinedControlComponentPublicKeys(serializedCombinedControlComponentPublicKeys);
		electionEventContextEntity.setElectoralBoardPublicKey(serializedElectoralBoardPublicKey);
		electionEventContextEntity.setElectionPublicKey(serializedElectionPublicKey);
		electionEventContextEntity.setChoiceReturnCodesEncryptionPublicKey(serializedChoiceReturnCodesPublicKey);

		return electionEventContextEntity;
	}
}
