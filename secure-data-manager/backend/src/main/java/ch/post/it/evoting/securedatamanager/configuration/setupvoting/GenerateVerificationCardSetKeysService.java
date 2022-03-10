/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.VotingOptionsConstants;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;

/**
 * Implements the GenVerCardSetKeys algorithm.
 */
@Service
public class GenerateVerificationCardSetKeysService {

	/**
	 * Generates the verification card set keys by combining the CCR<sub>j</sub> Choice Return Codes encryption public keys pk<sub>CCR_j</sub>.
	 *
	 * @param ccrjChoiceReturnCodesEncryptionPublicKeys the Choice Return Codes encryption public keys (pk<sub>CCR_1</sub>, pk<sub>CCR_2</sub>,
	 *                                                  pk<sub>CCR_3</sub>, pk<sub>CCR_4</sub>) as a {@link GroupVector}. Must be non-null.
	 * @return the combined Choice Return Codes encryption public key <b>pk</b><sub>CCR</sub>
	 * @throws NullPointerException     if the ccrjChoiceReturnCodesEncryptionPublicKeys input parameter is null.
	 * @throws IllegalArgumentException if the number of ccrjChoiceReturnCodesEncryptionPublicKeys is different from 4.
	 */
	@SuppressWarnings("java:S117")
	public ElGamalMultiRecipientPublicKey genVerCardSetKeys(
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrjChoiceReturnCodesEncryptionPublicKeys) {
		checkNotNull(ccrjChoiceReturnCodesEncryptionPublicKeys);

		checkArgument(ccrjChoiceReturnCodesEncryptionPublicKeys.size() == 4,
				"There must be exactly 4 CCR_j Choice Return Codes encryption public keys.");

		final int phi = VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
		checkArgument(ccrjChoiceReturnCodesEncryptionPublicKeys.getElementSize() == phi,
				"The CCR_j Choice Return Codes encryption public keys must be of size %s", phi);
		final ElGamalMultiRecipientPublicKey pk_CCR_1 = ccrjChoiceReturnCodesEncryptionPublicKeys.get(0);
		final ElGamalMultiRecipientPublicKey pk_CCR_2 = ccrjChoiceReturnCodesEncryptionPublicKeys.get(1);
		final ElGamalMultiRecipientPublicKey pk_CCR_3 = ccrjChoiceReturnCodesEncryptionPublicKeys.get(2);
		final ElGamalMultiRecipientPublicKey pk_CCR_4 = ccrjChoiceReturnCodesEncryptionPublicKeys.get(3);

		return IntStream.range(0, phi)
				.mapToObj(i -> pk_CCR_1.get(i).multiply(pk_CCR_2.get(i)).multiply(pk_CCR_3.get(i)).multiply(pk_CCR_4.get(i)))
				.collect(Collectors.collectingAndThen(Collectors.toList(), ElGamalMultiRecipientPublicKey::new));
	}
}
