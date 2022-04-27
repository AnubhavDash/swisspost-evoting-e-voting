/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static ch.post.it.evoting.controlcomponents.tally.mixonline.VerifyMixDecOnlineService.VerifyMixDecOnlineInput;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.CryptoPrimitives;
import ch.post.it.evoting.cryptoprimitives.CryptoPrimitivesService;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.utils.Validations;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.domain.configuration.ElectionEventContext;

@DisplayName("A VerifyMixDecOnlineInput built with")
class VerifyMixDecOnlineInputTest extends TestGroupSetup {

	private static final int N = 2;
	private static final int l = 1;
	private static final int l_ID = 32;

	private final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
	private final CryptoPrimitives cryptoPrimitivesService = CryptoPrimitivesService.get();
	private final VerifyMixDecOnlineHelper verifyMixDecOnlineHelper = new VerifyMixDecOnlineHelper(gqGroup);

	private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts;
	private String electionEventId;
	private String ballotBoxId;
	private VerifiableShuffle verifiableShuffle;
	private VerifiableDecryptions verifiableDecryptions;
	private ElectionEventContext electionEventContext;

	@BeforeEach
	void setUp() {
		electionEventId = cryptoPrimitivesService.genRandomBase16String(l_ID).toLowerCase();
		ballotBoxId = cryptoPrimitivesService.genRandomBase16String(l_ID).toLowerCase();
		initialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		verifiableShuffle = new VerifiableShuffle(ciphertexts, verifyMixDecOnlineHelper.createShuffleArgument(N, l));
		final DecryptionProof decryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l));
		verifiableDecryptions = new VerifiableDecryptions(ciphertexts, GroupVector.of(decryptionProof, decryptionProof));
		electionEventContext = verifyMixDecOnlineHelper.createElectionEventContext(electionEventId, ballotBoxId, l);
	}

	@Test
	@DisplayName("valid parameters does not throw")
	void validParams() {
		final VerifyMixDecOnlineInput verifyMixDecOnlineInput = new VerifyMixDecOnlineInput(initialCiphertexts,
				Collections.singletonList(verifiableShuffle), Collections.singletonList(verifiableDecryptions), electionEventContext);

		final List<GqGroup> gqGroups = Arrays.asList(initialCiphertexts.getGroup(),
				verifyMixDecOnlineInput.getPrecedingVerifiableShuffledVotes().get(0).getShuffleArgument().getGroup(),
				verifyMixDecOnlineInput.getPrecedingVerifiableDecryptedVotes().get(0).getGroup(),
				verifyMixDecOnlineInput.getElectionEventContext().getElectionPublicKey().getGroup());
		assertTrue(Validations.allEqual(gqGroups.stream(), Function.identity()));
	}

	@Test
	@DisplayName("any null param throws NullPointerException")
	void nullParamsThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(verifiableDecryptions);

		assertAll(
				() -> assertThrows(NullPointerException.class, () -> new VerifyMixDecOnlineInput(null, precedingVerifiableShuffledVotes,
						precedingVerifiableDecryptedVotes, electionEventContext)),
				() -> assertThrows(NullPointerException.class, () -> new VerifyMixDecOnlineInput(initialCiphertexts, null,
						precedingVerifiableDecryptedVotes, electionEventContext)),
				() -> assertThrows(NullPointerException.class, () -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes,
						null, electionEventContext)),
				() -> assertThrows(NullPointerException.class, () -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes,
						precedingVerifiableDecryptedVotes, null))
		);
	}

	@Test
	@DisplayName("empty shuffles throws IllegalArgumentException")
	void emptyShufflesThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.emptyList();
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(verifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The verifiable shuffles list must not be empty.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("empty decryptions throws IllegalArgumentException")
	void emptyDecryptionsThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.emptyList();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The verifiable decryptions list must not be empty.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("shuffles and decryptions not having the same size throws IllegalArgumentException")
	void differentSizeShufflesDecryptions() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, verifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The verifiable shuffles and verifiable decryptions lists must have the same size.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("shuffles containing null throws IllegalArgumentException")
	void shuffleContainingNullThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(null);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(verifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The verifiable shuffles must not contain any null.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("decryptions containing null throws IllegalArgumentException")
	void decryptionsContainingNullThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(null);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The verifiable decryptions must not contain any null.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("shuffles not having the same group throws IllegalArgumentException")
	void differentGroupShufflesThrows() {
		final ElGamalGenerator otherElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = otherElGamalGenerator.genRandomCiphertextVector(N, l);
		final VerifyMixDecOnlineHelper otherVerifyMixDecOnlineHelper = new VerifyMixDecOnlineHelper(otherGqGroup);

		final VerifiableShuffle otherVerifiableShuffle = new VerifiableShuffle(otherCiphertexts,
				otherVerifyMixDecOnlineHelper.createShuffleArgument(N, l));

		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Arrays.asList(verifiableShuffle, otherVerifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, verifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The verifiable shuffles must all have the same group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("shuffles ciphertexts not having the same element size throws IllegalArgumentException")
	void differentElementSizeShufflesCiphertextsThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l + 1);
		final VerifiableShuffle otherVerifiableShuffle = new VerifiableShuffle(otherCiphertexts,
				verifyMixDecOnlineHelper.createShuffleArgument(N, l + 1));

		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Arrays.asList(verifiableShuffle, otherVerifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, verifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The verifiable shuffles ciphertexts must all have the same element size.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("shuffles ciphertexts not having the same size throws IllegalArgumentException")
	void differentSizeShufflesCiphertextsThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = elGamalGenerator.genRandomCiphertextVector(N + 1, l);
		final VerifiableShuffle otherVerifiableShuffle = new VerifiableShuffle(otherCiphertexts,
				verifyMixDecOnlineHelper.createShuffleArgument(N + 1, l));

		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Arrays.asList(verifiableShuffle, otherVerifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, verifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The verifiable shuffles ciphertexts vectors must all have the same size.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("decryptions not having the same group throws IllegalArgumentException")
	void differentGroupDecryptionsThrows() {
		final ElGamalGenerator otherElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = otherElGamalGenerator.genRandomCiphertextVector(N, l);

		final DecryptionProof otherDecryptionProof = new DecryptionProof(otherZqGroupGenerator.genRandomZqElementMember(),
				otherZqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions otherVerifiableDecryptions = new VerifiableDecryptions(otherCiphertexts, GroupVector.of(otherDecryptionProof,
				otherDecryptionProof));

		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Arrays.asList(verifiableShuffle, verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, otherVerifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The verifiable decryptions must all have the same group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("decryptions proofs not having the same element size throws IllegalArgumentException")
	void differentElementSizeDecryptionsProofsThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l + 1);

		final DecryptionProof otherDecryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l + 1));
		final VerifiableDecryptions otherVerifiableDecryptions = new VerifiableDecryptions(otherCiphertexts, GroupVector.of(otherDecryptionProof,
				otherDecryptionProof));

		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Arrays.asList(verifiableShuffle, verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, otherVerifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The verifiable decryptions must all have the same element size.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("decryptions not having the same size throws IllegalArgumentException")
	void differentSizeDecryptionsThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = elGamalGenerator.genRandomCiphertextVector(1, l);

		final DecryptionProof otherDecryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions otherVerifiableDecryptions = new VerifiableDecryptions(otherCiphertexts, GroupVector.of(otherDecryptionProof));

		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Arrays.asList(verifiableShuffle, verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, otherVerifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The verifiable decryptions proofs must all have the same size.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and shuffled ciphertexts not having the same size throws IllegalArgumentException")
	void initialShuffledCiphertextsDifferentSizeThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(verifiableDecryptions);

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherInitialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N + 1, l);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(otherInitialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The initial ciphertexts vector and verifiable shuffles ciphertexts vector must have the same size.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and shuffled ciphertexts not having the same element size throws IllegalArgumentException")
	void initialShuffledCiphertextsDifferentElementSizeThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(verifiableDecryptions);

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherInitialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l + 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(otherInitialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The initial ciphertexts and verifiable shuffles ciphertexts must have the same element size.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and shuffled ciphertexts not having the same element size throws IllegalArgumentException")
	void initialDecryptionsCiphertextsDifferentSizeThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = elGamalGenerator.genRandomCiphertextVector(1, l);

		final DecryptionProof otherDecryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions otherVerifiableDecryptions = new VerifiableDecryptions(otherCiphertexts,
				GroupVector.of(otherDecryptionProof));
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(otherVerifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The initial ciphertexts vector and verifiable decryptions ciphertexts vector must have the same size.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and decryptions ciphertexts not having the same element size throws IllegalArgumentException")
	void initialDecryptionsCiphertextsDifferentElementSizeThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l + 1);

		final DecryptionProof otherDecryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l + 1));
		final VerifiableDecryptions otherVerifiableDecryptions = new VerifiableDecryptions(otherCiphertexts,
				GroupVector.of(otherDecryptionProof, otherDecryptionProof));
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(otherVerifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The initial ciphertexts and verifiable decryptions ciphertexts must have the same element size.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and shuffled ciphertexts not having the same group throws IllegalArgumentException")
	void initialShuffledCiphertextsDifferentGroupThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(verifiableDecryptions);

		final ElGamalGenerator otherElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherInitialCiphertexts = otherElGamalGenerator.genRandomCiphertextVector(N, l);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(otherInitialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The initial ciphertexts and verifiable shuffles must have the same group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and decrypted ciphertexts not having the same group throws IllegalArgumentException")
	void initialDecryptedCiphertextsDifferentGroupThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);

		final ElGamalGenerator otherElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = otherElGamalGenerator.genRandomCiphertextVector(N, l);

		final DecryptionProof otherDecryptionProof = new DecryptionProof(otherZqGroupGenerator.genRandomZqElementMember(),
				otherZqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions otherVerifiableDecryptions = new VerifiableDecryptions(otherCiphertexts,
				GroupVector.of(otherDecryptionProof, otherDecryptionProof));
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(otherVerifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						electionEventContext));
		assertEquals("The initial ciphertexts and verifiable decryptions must have the same group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and election public key not having the same group throws IllegalArgumentException")
	void initialCiphertextsElectionPublicKeyDifferentGroupThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(verifiableDecryptions);

		final VerifyMixDecOnlineHelper otherVerifyMixDecOnlineHelper = new VerifyMixDecOnlineHelper(otherGqGroup);
		final ElectionEventContext otherElectionEventContext = otherVerifyMixDecOnlineHelper.createElectionEventContext(electionEventId, ballotBoxId,
				l);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOnlineInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes,
						otherElectionEventContext));
		assertEquals("The initial ciphertexts and election public key must have the same group.", Throwables.getRootCause(exception).getMessage());
	}

}
