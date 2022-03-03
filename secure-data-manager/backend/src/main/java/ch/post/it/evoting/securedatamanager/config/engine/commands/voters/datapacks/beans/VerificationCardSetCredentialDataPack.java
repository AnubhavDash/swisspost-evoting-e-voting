/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.config.engine.commands.voters.datapacks.beans;

import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPublicKey;
import ch.post.it.evoting.securedatamanager.config.commons.datapacks.beans.SerializedCredentialDataPack;

public class VerificationCardSetCredentialDataPack extends SerializedCredentialDataPack {

	private ElGamalPublicKey choiceCodesEncryptionPublicKey;

	private ElGamalPublicKey[] nonCombinedChoiceCodesEncryptionPublicKeys;

	public ElGamalPublicKey[] getNonCombinedChoiceCodesEncryptionPublicKeys() {
		return nonCombinedChoiceCodesEncryptionPublicKeys;
	}

	public void setNonCombinedChoiceCodesEncryptionPublicKeys(final ElGamalPublicKey[] nonCombinedChoiceCodesEncryptionPublicKeys) {
		this.nonCombinedChoiceCodesEncryptionPublicKeys = nonCombinedChoiceCodesEncryptionPublicKeys;
	}

	public ElGamalPublicKey getChoiceCodesEncryptionPublicKey() {
		return choiceCodesEncryptionPublicKey;
	}

	public void setChoiceCodesEncryptionPublicKey(final ElGamalPublicKey choicesCodePublicKey) {
		this.choiceCodesEncryptionPublicKey = choicesCodePublicKey;
	}

}
