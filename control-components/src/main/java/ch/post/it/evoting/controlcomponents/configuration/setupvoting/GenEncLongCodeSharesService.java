/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.controlcomponents.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.integerToByteArray;
import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.integerToString;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Streams;

import ch.post.it.evoting.controlcomponents.domain.ControlComponentContext;
import ch.post.it.evoting.controlcomponents.domain.ReturnCodesMessage;
import ch.post.it.evoting.controlcomponents.domain.ReturnCodesMessageFactory;
import ch.post.it.evoting.controlcomponents.domain.VerificationCardPublicKeyExtended;
import ch.post.it.evoting.controlcomponents.domain.VerificationCardPublicKeyExtendedRepository;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.utils.KDFService;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;

@SuppressWarnings("java:S117")
@Service
public class GenEncLongCodeSharesService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GenEncLongCodeSharesService.class);
	private static final org.apache.logging.log4j.Logger SECURE_LOGGER = LogManager.getLogger("SecureLog");

	private final ZeroKnowledgeProof zeroKnowledgeProofService;
	private final KDFService kdfService;
	private final ReturnCodesMessageFactory returnCodesMessageFactory;
	private final VerificationCardPublicKeyExtendedRepository verificationCardPublicKeyExtendedRepository;
	@Value("${keys.nodeId:defCcxId}")
	private String controlComponentId;

	public GenEncLongCodeSharesService(final ZeroKnowledgeProof zeroKnowledgeProofService, final KDFService kdfService,
			final ReturnCodesMessageFactory returnCodesMessageFactory,
			final VerificationCardPublicKeyExtendedRepository verificationCardPublicKeyExtendedRepository) {
		this.zeroKnowledgeProofService = zeroKnowledgeProofService;
		this.kdfService = kdfService;
		this.returnCodesMessageFactory = returnCodesMessageFactory;
		this.verificationCardPublicKeyExtendedRepository = verificationCardPublicKeyExtendedRepository;
	}

	/**
	 * Generates the encrypted CCR_j long return code shares.
	 *
	 * @param context        the {@link GenEncLongCodeSharesContext} containing necessary ids, keys and group. Non-null.
	 * @param input          the {@link GenEncLongCodeSharesInput} input, contains the verification card id, the encrypted hashed partial choice
	 *                                           return codes and the encrypted hashed confirmation key of a specific voter. Non-null.
	 * @return output        the {@link GenEncLongCodeSharesOutput}, contains the output for each verification card.
	 * @throws NullPointerException      if any of the context or input are null.
	 */
	public GenEncLongCodeSharesOutput genEncLongCodeShares(final GenEncLongCodeSharesContext context, final GenEncLongCodeSharesInput input) {

		checkNotNull(context);
		checkNotNull(input);

		final String ee = context.getElectionEventId();
		final int j = context.getNodeID();
		final GqElement g = context.getGqGroup().getGenerator();

		LOGGER.info( "Service: nodeID: {}, ccr#: {}", context.getNodeID(), input.getReturnCodesGenerationSecretKey());

		final List<String> vc = input.getVerificationCardIDs();
		final List<ElGamalMultiRecipientPublicKey>  vc_public_keys = input.getVerificationCardPublicKeys();
		final List<ElGamalMultiRecipientCiphertext> c_pCC = input.getEncryptedHashedPartialChoiceReturnCodes();
		final List<ElGamalMultiRecipientCiphertext> c_ck = input.getEncryptedHashedConfirmationKeys();
		final int N_E = vc.size();
		final ZqElement k_prime_j = input.getReturnCodesGenerationSecretKey();
		final BigInteger q = k_prime_j.getGroup().getQ();

		final List<GqElement> voterChoiceReturnCodeGenerationPublicKeys = new ArrayList<>();
		final List<GqElement> voterVoteCastReturnCodeGenerationPublicKeys = new ArrayList<>();
		final List<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedHashedPartialChoiceReturnCodes = new ArrayList<>();
		final List<ExponentiationProof> proofsCorrectExponentiationPartialChoiceReturnCodes = new ArrayList<>();
		final List<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedHashedConfirmationKeys = new ArrayList<>();
		final List<ExponentiationProof> proofsCorrectExponentiationConfirmationKeys = new ArrayList<>();

		// Algorithm.
		for ( int id = 0; id < N_E; id++ ) {

			final byte[] PRK = integerToByteArray(k_prime_j.getValue());

			final String vc_id = vc.get(id);
			final ImmutableList<String> info    = ImmutableList.of("VoterChoiceReturnCodeGeneration", ee, vc_id);

			final ZqElement k_j_id = kdfService.KDFToZq(PRK, info, q);

			final GqElement K_j_id = g.exponentiate(k_j_id);

			final ImmutableList<String> info_CK = ImmutableList.of("VoterVoteCastReturnCodeGeneration", ee, vc_id);

			final ZqElement kc_j_id = kdfService.KDFToZq(PRK, info_CK, q);

			final GqElement Kc_j_id = g.exponentiate(kc_j_id);

			final ElGamalMultiRecipientCiphertext c_pCC_id = c_pCC.get(id);
			final ElGamalMultiRecipientCiphertext c_expPCC_j_id = c_pCC_id.exponentiate(k_j_id);

			final List<String> i_aux = Arrays.asList(ee, vc_id, "GenEncLongCodeShares", integerToString(j));

			final GroupVector<GqElement, GqGroup> basesPCC = Streams.concat(Stream.of(g), c_pCC_id.stream()).collect(toGroupVector());
			List<GqElement> exponentiations = Streams.concat(Stream.of(K_j_id), c_expPCC_j_id.stream()).collect(Collectors.toList());
			final GroupVector<GqElement, GqGroup> exponentiationsPCC = GroupVector.from(exponentiations);
			final ExponentiationProof pi_expPCC_j_id = zeroKnowledgeProofService.genExponentiationProof(basesPCC, k_j_id, exponentiationsPCC, i_aux);

			final ElGamalMultiRecipientCiphertext c_ck_id = c_ck.get(id);
			final ElGamalMultiRecipientCiphertext c_expCK_j_id = c_ck_id.exponentiate(kc_j_id);

			final GroupVector<GqElement, GqGroup> basesCK = Streams.concat(Stream.of(g), c_ck_id.stream()).collect(toGroupVector());
			exponentiations = Streams.concat(Stream.of(Kc_j_id), c_expCK_j_id.stream()).collect(Collectors.toList());
			final GroupVector<GqElement, GqGroup> exponentiationsCK = GroupVector.from(exponentiations);
			final ExponentiationProof pi_expCK_j_id = zeroKnowledgeProofService.genExponentiationProof(basesCK, kc_j_id, exponentiationsCK, i_aux);

			// Output.
			voterChoiceReturnCodeGenerationPublicKeys.add(K_j_id);
			voterVoteCastReturnCodeGenerationPublicKeys.add(Kc_j_id);
			exponentiatedEncryptedHashedPartialChoiceReturnCodes.add(c_expPCC_j_id);
			proofsCorrectExponentiationPartialChoiceReturnCodes.add(pi_expPCC_j_id);
			exponentiatedEncryptedHashedConfirmationKeys.add(c_expCK_j_id);
			proofsCorrectExponentiationConfirmationKeys.add(pi_expCK_j_id);

			// Secure log.
			logEncryptedConfirmationKeySuccessfullyExponentiated(context, vc_id);
			logEncryptedPartialChoiceCodesSuccessfullyExponentiated(context, vc_id);

			final ElGamalMultiRecipientPublicKey vc_id_public_key = vc_public_keys.get(id);

			verificationCardPublicKeyExtendedRepository.save(new VerificationCardPublicKeyExtended(ee, vc_id, context.getVerificationCardSetId(), vc_id_public_key));
		}

		return new GenEncLongCodeSharesOutput(
				voterChoiceReturnCodeGenerationPublicKeys,
				voterVoteCastReturnCodeGenerationPublicKeys,
				exponentiatedEncryptedHashedPartialChoiceReturnCodes,
				proofsCorrectExponentiationPartialChoiceReturnCodes,
		        exponentiatedEncryptedHashedConfirmationKeys,
				proofsCorrectExponentiationConfirmationKeys
		);
	}

	/**
	 * Regroups the context values needed by the GenEncLongCodeShares algorithm.
	 */
	public static class GenEncLongCodeSharesContext {
		private final String electionEventId;
		private final String verificationCardSetId;
		private final GqGroup gqGroup;
		private final int nodeID;

		public GenEncLongCodeSharesContext(final String electionEventId, final String verificationCardSetId, final GqGroup gqGroup, final int nodeID) {
			this.electionEventId = checkNotNull(electionEventId);
			this.verificationCardSetId = checkNotNull(verificationCardSetId);
			this.gqGroup = checkNotNull(gqGroup);
			this.nodeID = nodeID;

			validateUUID(electionEventId);
			validateUUID(verificationCardSetId);
		}

		public int getNodeID() {
			return nodeID;
		}

		public String getElectionEventId() {
			return electionEventId;
		}

		public String getVerificationCardSetId() {
			return verificationCardSetId;
		}

		public GqGroup getGqGroup() {
			return gqGroup;
		}
	}

	/**
	 * Regroups the input values needed by the GenEncLongCodeShares algorithm.
	 */
	public static class GenEncLongCodeSharesInput {
		private final ZqElement returnCodesGenerationSecretKey;
		private final List<String> verificationCardIDs;
		private final List<ElGamalMultiRecipientPublicKey>  verificationCardPublicKeys;
		private final List<ElGamalMultiRecipientCiphertext> encryptedHashedPartialChoiceReturnCodes;
		private final List<ElGamalMultiRecipientCiphertext> encryptedHashedConfirmationKeys;


		public GenEncLongCodeSharesInput(
				final ZqElement returnCodesGenerationSecretKey,
				final List<String> verificationCardIDs,
				final List<ElGamalMultiRecipientPublicKey> verificationCardPublicKeys,
				final List<ElGamalMultiRecipientCiphertext> encryptedHashedPartialChoiceReturnCodes,
				final List<ElGamalMultiRecipientCiphertext> encryptedHashedConfirmationKeys) {
			this.returnCodesGenerationSecretKey = checkNotNull(returnCodesGenerationSecretKey);
			this.verificationCardIDs = checkNotNull(verificationCardIDs);
			this.verificationCardPublicKeys = checkNotNull(verificationCardPublicKeys);
			this.encryptedHashedPartialChoiceReturnCodes = checkNotNull(encryptedHashedPartialChoiceReturnCodes);
			this.encryptedHashedConfirmationKeys = checkNotNull(encryptedHashedConfirmationKeys);
		}

		public ZqElement getReturnCodesGenerationSecretKey() {
			return returnCodesGenerationSecretKey;
		}

		public List<String> getVerificationCardIDs() {
			return verificationCardIDs;
		}

		public List<ElGamalMultiRecipientPublicKey> getVerificationCardPublicKeys() {
			return verificationCardPublicKeys;
		}

		public List<ElGamalMultiRecipientCiphertext> getEncryptedHashedPartialChoiceReturnCodes() {
			return encryptedHashedPartialChoiceReturnCodes;
		}

		public List<ElGamalMultiRecipientCiphertext> getEncryptedHashedConfirmationKeys() {
			return encryptedHashedConfirmationKeys;
		}
	}

	/**
	 * Regroups the output values returned by the GenEncLongCodeShares algorithm.
	 */
	public static class GenEncLongCodeSharesOutput {
		private final List<GqElement> voterChoiceReturnCodeGenerationPublicKeys = new ArrayList<>();
		private final List<GqElement> voterVoteCastReturnCodeGenerationPublicKeys = new ArrayList<>();
		private final List<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedHashedPartialChoiceReturnCodes = new ArrayList<>();
		private final List<ExponentiationProof> proofsCorrectExponentiationPartialChoiceReturnCodes = new ArrayList<>();
		private final List<ElGamalMultiRecipientCiphertext> exponentiatedEncryptedHashedConfirmationKeys = new ArrayList<>();
		private final List<ExponentiationProof> proofsCorrectExponentiationConfirmationKeys = new ArrayList<>();

		public GenEncLongCodeSharesOutput(
				final List<GqElement>  K_j_id,
				final List<GqElement>  Kc_j_id,
				final List<ElGamalMultiRecipientCiphertext>  c_expPCC_j_id,
				final List<ExponentiationProof>  pi_expPCC_j_id,
				final List<ElGamalMultiRecipientCiphertext>  c_expCK_j_id,
				final List<ExponentiationProof>  pi_expCK_j_id) {
			this.voterChoiceReturnCodeGenerationPublicKeys.addAll(checkNotNull(K_j_id));
			this.voterVoteCastReturnCodeGenerationPublicKeys.addAll(checkNotNull(Kc_j_id));
			this.exponentiatedEncryptedHashedPartialChoiceReturnCodes.addAll(checkNotNull(c_expPCC_j_id));
			this.proofsCorrectExponentiationPartialChoiceReturnCodes.addAll(checkNotNull(pi_expPCC_j_id));
			this.exponentiatedEncryptedHashedConfirmationKeys.addAll(checkNotNull(c_expCK_j_id));
			this.proofsCorrectExponentiationConfirmationKeys.addAll(checkNotNull(pi_expCK_j_id));
		}

		public final List<GqElement> getVoterChoiceReturnCodeGenerationPublicKeys() {
			return ImmutableList.copyOf(voterChoiceReturnCodeGenerationPublicKeys);
		}

		public final List<GqElement> getVoterVoteCastReturnCodeGenerationPublicKeys() {
			return ImmutableList.copyOf(voterVoteCastReturnCodeGenerationPublicKeys);
		}

		public final List<ElGamalMultiRecipientCiphertext> getExponentiatedEncryptedHashedPartialChoiceReturnCodes() {
			return exponentiatedEncryptedHashedPartialChoiceReturnCodes;
		}

		public final List<ExponentiationProof> getProofsCorrectExponentiationPartialChoiceReturnCodes() {
			return ImmutableList.copyOf(proofsCorrectExponentiationPartialChoiceReturnCodes);
		}

		public final List<ElGamalMultiRecipientCiphertext> getExponentiatedEncryptedHashedConfirmationKeys() {
			return exponentiatedEncryptedHashedConfirmationKeys;
		}

		public final List<ExponentiationProof> getProofsCorrectExponentiationConfirmationKeys() {
			return ImmutableList.copyOf(proofsCorrectExponentiationConfirmationKeys);
		}
	}

	private void logEncryptedConfirmationKeySuccessfullyExponentiated(final GenEncLongCodeSharesContext context, final String verificationCardId) {
		final ControlComponentContext ccContext = new ControlComponentContext(context.getElectionEventId(), context.getVerificationCardSetId(), controlComponentId);
		final ReturnCodesMessage message = returnCodesMessageFactory.buildEncryptedConfirmationKeyExponentiationLogMessage(ccContext, verificationCardId);

		SECURE_LOGGER.info(message);
	}

	private void logEncryptedPartialChoiceCodesSuccessfullyExponentiated(final GenEncLongCodeSharesContext context, final String verificationCardId) {
		final ControlComponentContext ccContext = new ControlComponentContext(context.getElectionEventId(), context.getVerificationCardSetId(), controlComponentId);
		final ReturnCodesMessage message = returnCodesMessageFactory.buildEncryptedPartialChoiceReturnCodeExponentiationLogMessage(ccContext, verificationCardId);

		SECURE_LOGGER.info(message);
	}
}
