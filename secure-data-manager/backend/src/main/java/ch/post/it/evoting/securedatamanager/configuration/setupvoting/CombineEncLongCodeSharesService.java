/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupMatrix;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;

/**
 * Implements the CombineEncLongCodeShares algorithm.
 */
@Service
public class CombineEncLongCodeSharesService {

	/**
	 * Combines the control components’ encrypted long return code shares.
	 *
	 * @param input the {@link CombineEncLongCodeSharesInput} containing all needed inputs. Non-null.
	 * @return the combined control components’ encrypted long return code shares in a {@link CombineEncLongCodeSharesOutput}.
	 * @throws NullPointerException if the input parameter is null.
	 */
	@SuppressWarnings("java:S117")
	public CombineEncLongCodeSharesOutput combineEncLongCodeShares(final CombineEncLongCodeSharesInput input) {
		checkNotNull(input, "The input cannot be null.");

		final GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> C_expPCC = input.getExponentiatedEncryptedPartialChoiceReturnCodesMatrix();
		final GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> C_expCK = input.getExponentiatedEncryptedConfirmationKeysMatrix();

		final List<ElGamalMultiRecipientCiphertext> c_pC = new ArrayList<>(Collections.emptyList());
		final List<ElGamalMultiRecipientCiphertext> c_pVCC = new ArrayList<>();

		final int N_E = C_expPCC.numRows();
		final int n = C_expPCC.get(0, 0).size();
		final GqGroup group = C_expPCC.getGroup();

		for (int id = 0; id < N_E; id++) {
			ElGamalMultiRecipientCiphertext c_pC_id = ElGamalMultiRecipientCiphertext.neutralElement(n, group);
			ElGamalMultiRecipientCiphertext c_pVCC_id = ElGamalMultiRecipientCiphertext.neutralElement(1, group);

			for (int j = 0; j < 4; j++) {
				c_pC_id = c_pC_id.multiply(C_expPCC.get(id, j));
				c_pVCC_id = c_pVCC_id.multiply(C_expCK.get(id, j));
			}
			c_pC.add(c_pC_id);
			c_pVCC.add(c_pVCC_id);
		}

		return new CombineEncLongCodeSharesOutput(GroupVector.from(c_pC), GroupVector.from(c_pVCC));
	}

	/**
	 * Regroups the inputs needed by the CombineEncLongCodeShares algorithm.
	 */
	public static class CombineEncLongCodeSharesInput {

		private final GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedPartialChoiceReturnCodesMatrix;
		private final GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedConfirmationKeysMatrix;

		/**
		 * Creates the CombineEncLongCodeSharesInput. All fields must have been set and be non-null.
		 *
		 * @throws NullPointerException     if any of the fields is null.
		 * @throws IllegalArgumentException if
		 *                                  <ul>
		 *                                      <li>The Matrix of partial Choice Return Codes does not have exactly four elements.</li>
		 *                                      <li>The Matrix of Confirmation Keys does not have exactly four elements.</li>
		 *                                      <li>The Matrix of partial Choice Return Codes does not have any rows.</li>
		 *                                      <li>The Matrix of Confirmation Keys does not have any rows.</li>
		 *                                      <li>The partial Choice Return Codes Matrix and Confirmation Keys Matrix do not have the same number of rows.</li>
		 *                                      <li>All inputs do not have the same Gq group.</li>
		 *                                  </ul>
		 */
		public CombineEncLongCodeSharesInput(
				final GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedChoiceReturnCodesMatrix,
				final GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedConfirmationKeysMatrix) {

			final int NUM_COLUMNS = 4;
			final int EXPONENTIATED_ENCRYPTED_CONFIRMATION_KEYS_CIPHERTEXT_SIZE = 1;

			checkNotNull(exponentiatedEncryptedChoiceReturnCodesMatrix,
					"The Matrix of exponentiated, encrypted partial Choice Return Codes must not be null");
			checkNotNull(exponentiatedEncryptedConfirmationKeysMatrix, "The Matrix of exponentiated, encrypted Confirmation Keys must not be null");

			// Size checks.
			checkArgument(exponentiatedEncryptedChoiceReturnCodesMatrix.numColumns() == NUM_COLUMNS,
					"The Matrix of exponentiated, encrypted partial Choice Return Codes must have exactly %s columns. [cols: %s]",
					NUM_COLUMNS, exponentiatedEncryptedChoiceReturnCodesMatrix.numColumns());
			checkArgument(exponentiatedEncryptedConfirmationKeysMatrix.numColumns() == NUM_COLUMNS,
					"The Matrix of exponentiated, encrypted Confirmation Keys must have exactly %s columns. [cols: %s]",
					NUM_COLUMNS, exponentiatedEncryptedConfirmationKeysMatrix.numColumns());

			checkArgument(exponentiatedEncryptedChoiceReturnCodesMatrix.numRows() > 0,
					"The Matrix of exponentiated, encrypted partial Choice Return Codes must have more than zero rows.");
			checkArgument(exponentiatedEncryptedConfirmationKeysMatrix.numRows() > 0,
					"The Matrix of exponentiated, encrypted Confirmation Keys must have more than zero rows.");

			checkArgument(exponentiatedEncryptedChoiceReturnCodesMatrix.numRows() == exponentiatedEncryptedConfirmationKeysMatrix.numRows(),
					"The Matrix of exponentiated, encrypted partial Choice Return Codes and Matrix of exponentiated, encrypted Confirmation Keys must have the same number of rows. [rows: 1): %s, 2): %s]",
					exponentiatedEncryptedChoiceReturnCodesMatrix.numRows(),
					exponentiatedEncryptedConfirmationKeysMatrix.numRows());

			final int ciphertextSize = exponentiatedEncryptedChoiceReturnCodesMatrix.get(0, 0).size();

			checkArgument(exponentiatedEncryptedChoiceReturnCodesMatrix.rowStream()
							.noneMatch(cols -> cols.stream().anyMatch(c -> c.getPhi().size() != ciphertextSize)),
					"The size of each of the ciphertexts in the Matrix of exponentiated, encrypted partial Choice Return Codes must be the same.");

			checkArgument(exponentiatedEncryptedConfirmationKeysMatrix.rowStream()
							.noneMatch(cols -> cols.stream().anyMatch(c -> c.getPhi().size() != EXPONENTIATED_ENCRYPTED_CONFIRMATION_KEYS_CIPHERTEXT_SIZE)),
					"The size of each of the ciphertexts in the Matrix of exponentiated, encrypted Confirmation Keys must be %s.",
					EXPONENTIATED_ENCRYPTED_CONFIRMATION_KEYS_CIPHERTEXT_SIZE);

			// Cross group checks.
			final List<GqGroup> gqGroups = Arrays.asList(exponentiatedEncryptedChoiceReturnCodesMatrix.getGroup(),
					exponentiatedEncryptedConfirmationKeysMatrix.getGroup());
			checkArgument(allEqual(gqGroups.stream(), Function.identity()), "All input must have the same Gq group.");

			this.exponentiatedEncryptedPartialChoiceReturnCodesMatrix = exponentiatedEncryptedChoiceReturnCodesMatrix;
			this.exponentiatedEncryptedConfirmationKeysMatrix = exponentiatedEncryptedConfirmationKeysMatrix;
		}

		public GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> getExponentiatedEncryptedPartialChoiceReturnCodesMatrix() {
			return this.exponentiatedEncryptedPartialChoiceReturnCodesMatrix;
		}

		public GroupMatrix<ElGamalMultiRecipientCiphertext, GqGroup> getExponentiatedEncryptedConfirmationKeysMatrix() {
			return this.exponentiatedEncryptedConfirmationKeysMatrix;
		}
	}

	/**
	 * Holds the output of the CombineEncLongCodeShares algorithm.
	 *
	 * @throws NullPointerException     if any of the fields is null.
	 * @throws IllegalArgumentException if
	 * <ul>
	 *     <li>The Vector of pre-Choice Return Codes does not have any rows.</li>
	 *     <li>The Vector of pre-Vote Cast Return Codes does not have any rows.</li>
	 *     <li>The Vector of pre-Choice Return Codes and the Vector of pre-Vote Cast Return Codes do not have the same number of elements.</li>
	 *     <li>All inputs do not have the same Gq group.</li>
	 * </ul>
	 */
	public static class CombineEncLongCodeSharesOutput {

		private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodesVector;
		private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreVoteCastReturnCodesVector;

		public CombineEncLongCodeSharesOutput(final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreChoiceReturnCodesVector,
				final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPreVoteCastReturnCodesVector) {

			checkNotNull(encryptedPreChoiceReturnCodesVector, "The Vector of pre-Choice Return Codes is null.");
			checkNotNull(encryptedPreVoteCastReturnCodesVector, "The Vector of pre-Vote Cast Return Codes is null.");

			// Size checks.

			checkArgument(!encryptedPreChoiceReturnCodesVector.isEmpty(), "The Vector of pre-Choice Return Codes must have more than zero elements.");
			checkArgument(!encryptedPreVoteCastReturnCodesVector.isEmpty(),
					"The Vector of pre-Vote Cast Return Codes must have more than zero elements.");

			checkArgument(encryptedPreChoiceReturnCodesVector.size() == encryptedPreVoteCastReturnCodesVector.size(),
					"The Vector of pre-Choice Return Codes and the Vector of pre-Vote Cast Return Codes must be of the same size. [cpC: %s, cpVCC]",
					encryptedPreChoiceReturnCodesVector.size(), encryptedPreVoteCastReturnCodesVector.size());

			// Cross group checks.
			checkArgument(encryptedPreChoiceReturnCodesVector.getGroup().hasSameOrderAs(encryptedPreVoteCastReturnCodesVector.getGroup()),
					"The Vector of pre-Choice Return Codes and the Vector of pre-Vote Cast Return Codes do not have the same group order.");

			this.encryptedPreChoiceReturnCodesVector = encryptedPreChoiceReturnCodesVector;
			this.encryptedPreVoteCastReturnCodesVector = encryptedPreVoteCastReturnCodesVector;
		}

		public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getEncryptedPreChoiceReturnCodesVector() {
			return encryptedPreChoiceReturnCodesVector;
		}

		public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getEncryptedPreVoteCastReturnCodesVector() {
			return encryptedPreVoteCastReturnCodesVector;
		}
	}
}
