/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupMatrix;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;

@DisplayName("CombineEncLongCodeSharesService")
class CombineEncLongCodeSharesServiceTest extends TestGroupSetup {

	private static final int NUMBER_OF_VOTING_OPTIONS = MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
	private static final int CONFIRMATION_KEYS_CIPHERTEXT_SIZE = 1;

	private final GqGroup group1 = GroupTestData.getGqGroup();
	private final GqGroup group2 = GroupTestData.getDifferentGqGroup(group1);
	private final ElGamalGenerator elGamalGeneratorGrp2 = new ElGamalGenerator(group2);
	private final ElGamalGenerator elGamalGeneratorGrp1 = new ElGamalGenerator(group1);

	@Nested
	@DisplayName("calling combineEncLongCodeShares with")
	class CombineEncLongCodeSharesTest {

		private final CombineEncLongCodeSharesService combineEncLongCodeSharesService = new CombineEncLongCodeSharesService();
		private final SecureRandom secureRandom = new SecureRandom();

		@Test()
		@DisplayName("The input is null")
		void testWithNullInput() {
			final Exception exception = assertThrows(NullPointerException.class, () ->
					combineEncLongCodeSharesService.combineEncLongCodeShares(null)
			);

			final String expectedMessage = "The input cannot be null";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage), actualMessage);
		}

		@Test()
		@DisplayName("The input with one row")
		void testWithInput_oneRows() {
			runner_CombineEncLongCodeSharesService(1);
		}

		@DisplayName("The input with 2+(0..255) rows")
		@RepeatedTest(value = 100)
		void testWithRandomRows() {
			final int ROWS_MAX = 255; // An arbitrary value for testing
			final int NUM_ROWS = 2 + secureRandom.nextInt(ROWS_MAX);

			runner_CombineEncLongCodeSharesService(NUM_ROWS);
		}

		private void runner_CombineEncLongCodeSharesService(final int NUM_ROWS) {
			final int NUM_COLS = 4;

			// Create an input with the correct data
			final GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedPartialChoiceReturnCodesMatrix =
					elGamalGeneratorGrp1.genRandomCiphertextMatrix(NUM_ROWS, NUM_COLS, NUMBER_OF_VOTING_OPTIONS);
			final GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedConfirmationKeysMatrix =
					elGamalGeneratorGrp1.genRandomCiphertextMatrix(NUM_ROWS, NUM_COLS, CONFIRMATION_KEYS_CIPHERTEXT_SIZE);

			// Create an output with the expected data
			final BigInteger[] choiceReturnCodesGammaAllSum =
					Stream.generate(() -> BigInteger.ONE).limit(NUM_ROWS).toArray(BigInteger[]::new);
			final BigInteger[] confirmationKeysGammaAllSum =
					Stream.generate(() -> BigInteger.ONE).limit(NUM_ROWS).toArray(BigInteger[]::new);

			for (int id = 0; id < exponentiatedEncryptedPartialChoiceReturnCodesMatrix.numRows(); id++) {
				BigInteger choiceReturnCodesGammaProd = BigInteger.ONE;
				BigInteger confirmationKeysGammaProd = BigInteger.ONE;

				for (int j = 0; j < 4; j++) {
					final GqElement choiceReturnCodesGamma = exponentiatedEncryptedPartialChoiceReturnCodesMatrix.get(id, j).getGamma();
					final GqElement confirmationKeysGamma = exponentiatedEncryptedConfirmationKeysMatrix.get(id, j).getGamma();
					final BigInteger modulus = choiceReturnCodesGamma.getGroup().getP();

					choiceReturnCodesGammaProd = choiceReturnCodesGammaProd.multiply(choiceReturnCodesGamma.getValue()).mod(modulus);
					confirmationKeysGammaProd = confirmationKeysGammaProd.multiply(confirmationKeysGamma.getValue()).mod(modulus);

				}

				choiceReturnCodesGammaAllSum[id] = choiceReturnCodesGammaProd;
				confirmationKeysGammaAllSum[id] = confirmationKeysGammaProd;
			}

			// Execute the algorithm
			final CombineEncLongCodeSharesService.CombineEncLongCodeSharesInput input =
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesInput(exponentiatedEncryptedPartialChoiceReturnCodesMatrix,
							exponentiatedEncryptedConfirmationKeysMatrix);

			final CombineEncLongCodeSharesService.CombineEncLongCodeSharesOutput output =
					combineEncLongCodeSharesService.combineEncLongCodeShares(input);

			assertNotNull(output, "Output is null");

			// Compare the algorithm's output with the expected data

			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_pC = output.getEncryptedPreChoiceReturnCodesVector();
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_pVCC = output.getEncryptedPreVoteCastReturnCodesVector();

			assertEquals(NUM_ROWS, c_pC.size(), "PreChoiceReturnCodes size");
			assertEquals(NUM_ROWS, c_pVCC.size(), "PreVoteCastReturnCodes size");

			IntStream.range(0, NUM_ROWS).forEach(id -> {
				assertEquals(choiceReturnCodesGammaAllSum[id], c_pC.get(id).getGamma().getValue(), "choiceReturnCodes value");
				assertEquals(confirmationKeysGammaAllSum[id], c_pVCC.get(id).getGamma().getValue(), "confirmationKeys value");
			});
		}
	}

	@Nested
	@DisplayName("CombineEncLongCodeShares with")
	class CombineEncLongCodeSharesInputTest {

		private GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedPartialChoiceReturnCodesMatrix_2x2;
		private GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedPartialChoiceReturnCodesMatrix_3x4;
		private GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedPartialChoiceReturnCodesMatrix_4x4;
		private GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedPartialConfirmationKeysMatrix_3x2;
		private GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedPartialConfirmationKeysMatrix_4x4;
		private GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedPartialConfirmationKeysMatrix_4x4_grp_2;

		@BeforeEach
		void setUp() {
			exponentiatedEncryptedPartialChoiceReturnCodesMatrix_2x2 = elGamalGeneratorGrp1.genRandomCiphertextMatrix(2, 2, NUMBER_OF_VOTING_OPTIONS);
			exponentiatedEncryptedPartialChoiceReturnCodesMatrix_3x4 = elGamalGeneratorGrp1.genRandomCiphertextMatrix(3, 4, NUMBER_OF_VOTING_OPTIONS);
			exponentiatedEncryptedPartialChoiceReturnCodesMatrix_4x4 = elGamalGeneratorGrp1.genRandomCiphertextMatrix(4, 4, NUMBER_OF_VOTING_OPTIONS);
			exponentiatedEncryptedPartialConfirmationKeysMatrix_3x2 = elGamalGeneratorGrp1.genRandomCiphertextMatrix(3, 2,
					CONFIRMATION_KEYS_CIPHERTEXT_SIZE);
			exponentiatedEncryptedPartialConfirmationKeysMatrix_4x4 = elGamalGeneratorGrp1.genRandomCiphertextMatrix(4, 4,
					CONFIRMATION_KEYS_CIPHERTEXT_SIZE);
			exponentiatedEncryptedPartialConfirmationKeysMatrix_4x4_grp_2 = elGamalGeneratorGrp2.genRandomCiphertextMatrix(4, 4,
					CONFIRMATION_KEYS_CIPHERTEXT_SIZE);
		}

		@Test()
		@DisplayName("Constructor with both matrix null")
		void inputWithBothMatrixNull() {
			final Exception exception = assertThrows(NullPointerException.class, () ->
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesInput(null, null)
			);

			final String expectedMessage = "Matrix of exponentiated, encrypted partial Choice Return Codes must not be null";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage));
		}

		@Test()
		@DisplayName("Constructor with Matrix of Confirmation Keys null")
		void inputWithNullMatrixConfirmationKeys() {
			final Exception exception = assertThrows(NullPointerException.class, () ->
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesInput(exponentiatedEncryptedPartialChoiceReturnCodesMatrix_2x2, null)
			);

			final String expectedMessage = "Matrix of exponentiated, encrypted Confirmation Keys must not be null";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage));
		}

		@Test()
		@DisplayName("Constructor with Matrix of partial Choice Return Codes with columns != 4")
		void inputWithMatrixChoiceReturnCodes_ofColsSizeDifferentThan4() {
			final Exception exception = assertThrows(IllegalArgumentException.class, () ->
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesInput(exponentiatedEncryptedPartialChoiceReturnCodesMatrix_2x2,
							exponentiatedEncryptedPartialConfirmationKeysMatrix_4x4)
			);

			final String expectedMessage = "The Matrix of exponentiated, encrypted partial Choice Return Codes must have exactly 4 columns";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage));
		}

		@Test()
		@DisplayName("Constructor with Matrix of Confirmation Keys with columns != 4")
		void inputWithMatrixConfirmationKeys_ofDifferentRowSize() {
			final Exception exception = assertThrows(IllegalArgumentException.class, () ->
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesInput(exponentiatedEncryptedPartialChoiceReturnCodesMatrix_4x4,
							exponentiatedEncryptedPartialConfirmationKeysMatrix_3x2)
			);

			final String expectedMessage = "The Matrix of exponentiated, encrypted Confirmation Keys must have exactly 4 columns";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage));
		}

		@Test()
		@DisplayName("Constructor with matrix with different row numbers")
		void inputWithMatrix_ofDifferentSize() {
			final Exception exception = assertThrows(IllegalArgumentException.class, () ->
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesInput(exponentiatedEncryptedPartialChoiceReturnCodesMatrix_3x4,
							exponentiatedEncryptedPartialConfirmationKeysMatrix_4x4)
			);

			final String expectedMessage = "must have the same number of rows";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage));
		}

		@Test()
		@DisplayName("Constructor with matrix different Gq groups")
		void inputWithMatrix_ofDifferentGroups() {
			final Exception exception = assertThrows(IllegalArgumentException.class, () ->
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesInput(exponentiatedEncryptedPartialChoiceReturnCodesMatrix_4x4,
							exponentiatedEncryptedPartialConfirmationKeysMatrix_4x4_grp_2)
			);

			final String expectedMessage = "input must have the same Gq group";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage), actualMessage);
		}

		@Test()
		@DisplayName("Constructor with matrix with equal number of rows and columns")
		void inputWithMatrix_ofEqualSizeRowsColumns() {
			final CombineEncLongCodeSharesService.CombineEncLongCodeSharesInput input =
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesInput(exponentiatedEncryptedPartialChoiceReturnCodesMatrix_4x4,
							exponentiatedEncryptedPartialConfirmationKeysMatrix_4x4);

			assertNotNull(input);

			assertEquals(exponentiatedEncryptedPartialChoiceReturnCodesMatrix_4x4, input.getExponentiatedEncryptedPartialChoiceReturnCodesMatrix(),
					"choiceReturnCodesMatrix expected");
			assertEquals(exponentiatedEncryptedPartialConfirmationKeysMatrix_4x4, input.getExponentiatedEncryptedConfirmationKeysMatrix(),
					"confirmationKeysMatrix expected");
		}
	}

	@Nested
	@DisplayName("CombineEncLongCodeSharesOutput with")
	class CombineEncLongCodeSharesOutputTest {

		private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> EMPTY = GroupVector.from(Collections.emptyList());

		private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> preChoiceReturnCodes_4;
		private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> preVoteCastReturnCodes_3;
		private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> preVoteCastReturnCodes_4;
		private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> preVoteCastReturnCodes_4_g2;

		@BeforeEach
		void setUp() {
			preChoiceReturnCodes_4 = GroupVector.of(ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group1),
					ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group1),
					ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group1),
					ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group1));

			preVoteCastReturnCodes_3 = GroupVector.of(ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group1),
					ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group1),
					ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group1));

			preVoteCastReturnCodes_4 = GroupVector.of(ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group1),
					ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group1),
					ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group1),
					ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group1));

			preVoteCastReturnCodes_4_g2 = GroupVector.of(ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group2),
					ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group2),
					ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group2),
					ElGamalMultiRecipientCiphertext.neutralElement(NUMBER_OF_VOTING_OPTIONS, group2));
		}

		@Test()
		@DisplayName("The Vector pre-Choice Return Codes and Vector pre-Choice Return Codes null")
		void outputWithVector_preChoiceReturnCodes_and_preVoteCastReturnCodes_are_null() {
			final Exception exception = assertThrows(NullPointerException.class, () ->
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesOutput(null, null)
			);

			final String expectedMessage = "The Vector of pre-Choice Return Codes is null";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage), actualMessage);
		}

		@Test()
		@DisplayName("The Vector pre-Choice Return Codes null")
		void outputWithVector_preVoteCastReturnCodes_is_null() {
			final Exception exception = assertThrows(NullPointerException.class, () ->
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesOutput(EMPTY, null)
			);

			final String expectedMessage = "The Vector of pre-Vote Cast Return Codes is null";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage), actualMessage);
		}

		@Test()
		@DisplayName("The Vector pre-Choice Return Codes empty")
		void outputWithVector_preChoiceReturnCodes_empty() {
			final Exception exception = assertThrows(IllegalArgumentException.class, () ->
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesOutput(EMPTY, preVoteCastReturnCodes_3)
			);

			final String expectedMessage = "Vector of pre-Choice Return Codes must have more than zero elements";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage));
		}

		@Test()
		@DisplayName("The Vector of pre-Vote Cast Return Codes empty")
		void outputWithVector_preVoteCastReturnCodes_empty() {
			final Exception exception = assertThrows(IllegalArgumentException.class, () ->
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesOutput(preChoiceReturnCodes_4, EMPTY)
			);

			final String expectedMessage = "Vector of pre-Vote Cast Return Codes must have more than zero elements";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage), actualMessage);
		}

		@Test()
		@DisplayName("Vector of pre-Choice Return Codes and the Vector of pre-Vote Cast Return Codes with different size")
		void buildInputWithChoiceReturnodesMatrix_colsDiff4() {
			final Exception exception = assertThrows(IllegalArgumentException.class, () ->
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesOutput(preChoiceReturnCodes_4, preVoteCastReturnCodes_3)
			);

			final String expectedMessage = "The Vector of pre-Choice Return Codes and the Vector of pre-Vote Cast Return Codes must be of the same size";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage));
		}

		@Test()
		@DisplayName("the Vector of pre-Choice Return Codes and the Vector of pre-Vote Cast Return Codes have different Gd groups")
		void buildInputWithConfirmationKeysMatrix_rowSize() {
			final Exception exception = assertThrows(IllegalArgumentException.class, () ->
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesOutput(preChoiceReturnCodes_4, preVoteCastReturnCodes_4_g2)
			);

			final String expectedMessage = "Vector of pre-Choice Return Codes and the Vector of pre-Vote Cast Return Codes do not have the same group";
			final String actualMessage = exception.getMessage();

			assertTrue(actualMessage.contains(expectedMessage), actualMessage);
		}

		@Test()
		@DisplayName("output for input with same size and Gd group")
		void outputWithCorrectValues() {
			final CombineEncLongCodeSharesService.CombineEncLongCodeSharesOutput output =
					new CombineEncLongCodeSharesService.CombineEncLongCodeSharesOutput(preChoiceReturnCodes_4, preVoteCastReturnCodes_4);

			assertEquals(preChoiceReturnCodes_4, output.getEncryptedPreChoiceReturnCodesVector(), "EncryptedPreChoiceReturnCodesVector expected");
			assertEquals(preVoteCastReturnCodes_4, output.getEncryptedPreVoteCastReturnCodesVector(),
					"EncryptedPreVoteCastReturnCodesVector expected");
		}
	}
}
