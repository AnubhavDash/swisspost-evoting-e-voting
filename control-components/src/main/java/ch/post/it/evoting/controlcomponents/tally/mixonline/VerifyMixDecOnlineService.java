/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static ch.post.it.evoting.cryptoprimitives.utils.ConversionService.integerToString;
import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.domain.mixnet.exceptions.FailedValidationException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.Mixnet;
import ch.post.it.evoting.cryptoprimitives.mixnet.ShuffleArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.domain.configuration.ControlComponentPublicKeys;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;

/**
 * Implements the VerifyMixDecOnline_j algorithm.
 */
@Service
class VerifyMixDecOnlineService {

	private static final String MIX_DEC_ONLINE = "MixDecOnline";

	private final Mixnet mixnetService;
	private final ElGamal elGamalService;
	private final ZeroKnowledgeProof zeroKnowledgeProofService;

	VerifyMixDecOnlineService(
			final Mixnet mixnetService,
			final ElGamal elGamalService,
			final ZeroKnowledgeProof zeroKnowledgeProofService) {
		this.mixnetService = mixnetService;
		this.elGamalService = elGamalService;
		this.zeroKnowledgeProofService = zeroKnowledgeProofService;
	}

	/**
	 * Verifies the preceding control components' mixing and decryption proofs. This is not done by the very first control component.
	 *
	 * @param context the {@link VerifyMixDecOnlineContext} containing the needed ids.
	 * @param input   the {@link VerifyMixDecOnlineInput} containing the needed inputs.
	 * @return {@code true} all preceding shuffle and decryption proofs are verified, {@code false} otherwise.
	 * @throws NullPointerException     if any parameter is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>There are less than two votes.</li>
	 *                                      <li>The ciphertexts element size does not match the number of allowed write-ins + 1.</li>
	 *                                      <li>The ciphertexts element size is not smaller or equal to the election public key size.</li>
	 *                                      <li>There is not the expected number of verifiable shuffles.</li>
	 *                                      <li>There is not the expected number of verifiable decryptions.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	boolean verifyMixDecOnline(final VerifyMixDecOnlineContext context, final VerifyMixDecOnlineInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Requires.
		final int N_c_hat = input.getInitialCiphertexts().size();
		checkArgument(N_c_hat >= 2, "There must be at least two votes.");

		final int l = input.getInitialCiphertexts().getElementSize();
		final int delta_hat = context.getNumberOfAllowedWriteInsPlusOne();
		checkArgument(l == delta_hat, "The ciphertexts size must be the number of allowed write-ins + 1. [l: %s, delta_hat: %s]", l, delta_hat);

		final int delta = input.getElectionEventContext().getElectionPublicKey().size();
		// Ciphertext size positivity ensured by ElGamalCiphertext.
		checkArgument(l <= delta, "The ciphertexts size must be smaller or equal to the election public key size.");
		// Public keys consistency ensured by ElectionEventContext.

		// Size checks.
		final int j = context.getNodeId();
		final int verifiableShufflesSize = input.getPrecedingVerifiableShuffledVotes().size();
		checkArgument(verifiableShufflesSize == j - 1, "Wrong number of verifiable shuffles. [expected: %s, actual: %s]", j - 1,
				verifiableShufflesSize);
		final int verifiableDecryptionsSize = input.getPrecedingVerifiableDecryptedVotes().size();
		checkArgument(verifiableDecryptionsSize == j - 1, "Wrong number of verifiable decryptions. [expected: %s, actual: %s]",
				j - 1, verifiableDecryptionsSize);

		// Variables.
		final ElectionEventContext electionEventContext = input.getElectionEventContext();
		final ElGamalMultiRecipientPublicKey EL_pk = electionEventContext.getElectionPublicKey();
		final List<ControlComponentPublicKeys> combinedControlComponentPublicKeys = electionEventContext.getCombinedControlComponentPublicKeys();
		final List<ElGamalMultiRecipientPublicKey> ccmElectionPublicKeys = combinedControlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::getCcmElectionPublicKey)
				.collect(Collectors.toList());
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_init_j = input.getInitialCiphertexts();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_mix_1 = input.getPrecedingVerifiableShuffledVotes().get(0)
				.getShuffledCiphertexts();
		final ShuffleArgument pi_mix_1 = input.getPrecedingVerifiableShuffledVotes().get(0).getShuffleArgument();
		final String ee = context.getElectionEventId();
		final String bb = context.getBallotBoxId();
		final ElGamalMultiRecipientPublicKey EL_pk_1 = ccmElectionPublicKeys.get(0);
		final VerifiableDecryptions dec_1 = input.getPrecedingVerifiableDecryptedVotes().get(0);
		final ElGamalMultiRecipientPublicKey EB_pk = electionEventContext.getElectoralBoardPublicKey();

		// Operation.
		final List<ElGamalMultiRecipientPublicKey> EL_pk_prime = ccmElectionPublicKeys.stream()
				.map(ccmElectionPublicKey -> ccmElectionPublicKey.getKeyElements().subList(0, delta))
				.map(ElGamalMultiRecipientPublicKey::new)
				.collect(Collectors.toList());

		final boolean shuffleVerif_1 = mixnetService.verifyShuffle(c_init_j, c_mix_1, pi_mix_1, EL_pk).isVerified();

		final List<String> i_aux_1 = Arrays.asList(ee, bb, MIX_DEC_ONLINE, integerToString(1));
		final boolean decryptVerif_1 = zeroKnowledgeProofService.verifyDecryptions(c_mix_1, EL_pk_1, dec_1, i_aux_1).isVerified();

		boolean shuffleVerif = shuffleVerif_1;
		boolean decryptVerif = decryptVerif_1;
		for (int k = 1; k < j - 1; k++) {
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> publicKeys = Streams.concat(
							EL_pk_prime.subList(k, EL_pk_prime.size()).stream(),
							Stream.of(EB_pk))
					.collect(GroupVector.toGroupVector());
			final ElGamalMultiRecipientPublicKey EL_pk_bar = elGamalService.combinePublicKeys(publicKeys);

			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_dec_k_minus_one = input.getPrecedingVerifiableDecryptedVotes()
					.get(k - 1).getCiphertexts();
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_mix_k = input.getPrecedingVerifiableShuffledVotes().get(k)
					.getShuffledCiphertexts();
			final ShuffleArgument pi_mix_k = input.getPrecedingVerifiableShuffledVotes().get(k).getShuffleArgument();
			final boolean shuffleVerif_k = mixnetService.verifyShuffle(c_dec_k_minus_one, c_mix_k, pi_mix_k, EL_pk_bar).isVerified();

			final List<String> i_aux_k = Arrays.asList(ee, bb, MIX_DEC_ONLINE, integerToString(k));
			final VerifiableDecryptions dec_k = input.getPrecedingVerifiableDecryptedVotes().get(k);
			final ElGamalMultiRecipientPublicKey EL_pk_k = ccmElectionPublicKeys.get(k);
			final boolean decryptVerif_k = zeroKnowledgeProofService.verifyDecryptions(c_mix_k, EL_pk_k, dec_k, i_aux_k).isVerified();

			shuffleVerif = shuffleVerif && shuffleVerif_k;
			decryptVerif = decryptVerif && decryptVerif_k;
		}

		return shuffleVerif && decryptVerif;
	}

	/**
	 * Regroups the context information needed by the VerifyMixDecOnline_j algorithm.
	 */
	static class VerifyMixDecOnlineContext {

		private final int nodeId;
		private final String electionEventId;
		private final String ballotBoxId;
		private final int numberOfAllowedWriteInsPlusOne;

		/**
		 * Construct the context.
		 *
		 * @throws FailedValidationException if the ids are invalid.
		 * @throws NullPointerException      if the ids are null.
		 */
		VerifyMixDecOnlineContext(final int nodeId, final String electionEventId, final String ballotBoxId,
				final int numberOfAllowedWriteInsPlusOne) {
			this.nodeId = nodeId;
			this.electionEventId = validateUUID(electionEventId);
			this.ballotBoxId = validateUUID(ballotBoxId);
			this.numberOfAllowedWriteInsPlusOne = numberOfAllowedWriteInsPlusOne;
		}

		public int getNodeId() {
			return nodeId;
		}

		public String getElectionEventId() {
			return electionEventId;
		}

		public String getBallotBoxId() {
			return ballotBoxId;
		}

		public int getNumberOfAllowedWriteInsPlusOne() {
			return numberOfAllowedWriteInsPlusOne;
		}
	}

	/**
	 * Regroups the input needed by the VerifyMixDecOnline_j algorithm.
	 */
	static class VerifyMixDecOnlineInput {

		private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts;
		private final List<VerifiableShuffle> precedingVerifiableShuffledVotes;
		private final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes;
		private final ElectionEventContext electionEventContext;

		VerifyMixDecOnlineInput(
				final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts,
				final List<VerifiableShuffle> precedingVerifiableShuffledVotes,
				final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes,
				final ElectionEventContext electionEventContext) {

			checkNotNull(initialCiphertexts);
			checkNotNull(precedingVerifiableShuffledVotes);
			checkNotNull(precedingVerifiableDecryptedVotes);
			checkNotNull(electionEventContext);
			checkArgument(precedingVerifiableShuffledVotes.stream().allMatch(Objects::nonNull), "The verifiable shuffles must not contain any null.");
			checkArgument(precedingVerifiableDecryptedVotes.stream().allMatch(Objects::nonNull),
					"The verifiable decryptions must not contain any null.");

			// Size checks.
			checkArgument(!precedingVerifiableShuffledVotes.isEmpty(), "The verifiable shuffles list must not be empty.");
			checkArgument(!precedingVerifiableDecryptedVotes.isEmpty(), "The verifiable decryptions list must not be empty.");

			// Shuffles cross-checks.
			checkArgument(allEqual(precedingVerifiableShuffledVotes.stream(), s -> s.getShuffledCiphertexts().getGroup()),
					"The verifiable shuffles must all have the same group.");
			checkArgument(allEqual(precedingVerifiableShuffledVotes.stream(), s -> s.getShuffledCiphertexts().getElementSize()),
					"The verifiable shuffles ciphertexts must all have the same element size.");
			checkArgument(allEqual(precedingVerifiableShuffledVotes.stream(), s -> s.getShuffledCiphertexts().size()),
					"The verifiable shuffles ciphertexts vectors must all have the same size.");

			// Decryptions cross-checks.
			checkArgument(allEqual(precedingVerifiableDecryptedVotes.stream(), VerifiableDecryptions::getGroup),
					"The verifiable decryptions must all have the same group.");
			checkArgument(allEqual(precedingVerifiableDecryptedVotes.stream(), d -> d.getDecryptionProofs().getElementSize()),
					"The verifiable decryptions must all have the same element size.");
			checkArgument(allEqual(precedingVerifiableDecryptedVotes.stream(), d -> d.getDecryptionProofs().size()),
					"The verifiable decryptions proofs must all have the same size.");

			// Cross size checks.
			checkArgument(precedingVerifiableShuffledVotes.size() == precedingVerifiableDecryptedVotes.size(),
					"The verifiable shuffles and verifiable decryptions lists must have the same size.");
			checkArgument(initialCiphertexts.size() == precedingVerifiableShuffledVotes.get(0).getShuffledCiphertexts().size(),
					"The initial ciphertexts vector and verifiable shuffles ciphertexts vector must have the same size.");
			checkArgument(initialCiphertexts.getElementSize() == precedingVerifiableShuffledVotes.get(0).getShuffledCiphertexts().getElementSize(),
					"The initial ciphertexts and verifiable shuffles ciphertexts must have the same element size.");
			checkArgument(initialCiphertexts.size() == precedingVerifiableDecryptedVotes.get(0).getCiphertexts().size(),
					"The initial ciphertexts vector and verifiable decryptions ciphertexts vector must have the same size.");
			checkArgument(initialCiphertexts.getElementSize() == precedingVerifiableDecryptedVotes.get(0).getCiphertexts().getElementSize(),
					"The initial ciphertexts and verifiable decryptions ciphertexts must have the same element size.");

			// Cross group checks.
			checkArgument(initialCiphertexts.getGroup().equals(precedingVerifiableShuffledVotes.get(0).getShuffledCiphertexts().getGroup()),
					"The initial ciphertexts and verifiable shuffles must have the same group.");
			checkArgument(initialCiphertexts.getGroup().equals(precedingVerifiableDecryptedVotes.get(0).getGroup()),
					"The initial ciphertexts and verifiable decryptions must have the same group.");
			checkArgument(initialCiphertexts.getGroup().equals(electionEventContext.getElectionPublicKey().getGroup()),
					"The initial ciphertexts and election public key must have the same group.");

			this.initialCiphertexts = initialCiphertexts;
			this.precedingVerifiableShuffledVotes = precedingVerifiableShuffledVotes;
			this.precedingVerifiableDecryptedVotes = precedingVerifiableDecryptedVotes;
			this.electionEventContext = electionEventContext;
		}

		public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getInitialCiphertexts() {
			return initialCiphertexts;
		}

		public List<VerifiableShuffle> getPrecedingVerifiableShuffledVotes() {
			return precedingVerifiableShuffledVotes;
		}

		public List<VerifiableDecryptions> getPrecedingVerifiableDecryptedVotes() {
			return precedingVerifiableDecryptedVotes;
		}

		public ElectionEventContext getElectionEventContext() {
			return electionEventContext;
		}
	}

}
