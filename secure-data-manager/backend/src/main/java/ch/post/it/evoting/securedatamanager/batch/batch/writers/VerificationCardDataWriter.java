/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.batch.batch.writers;

import java.nio.file.Path;

import ch.post.it.evoting.logging.api.domain.Level;
import ch.post.it.evoting.logging.api.domain.LogContent;
import ch.post.it.evoting.logging.api.writer.LoggingWriter;
import ch.post.it.evoting.securedatamanager.batch.batch.GeneratedVotingCardOutput;
import ch.post.it.evoting.securedatamanager.config.commons.config.exceptions.specific.GenerateVerificationCardDataException;
import ch.post.it.evoting.securedatamanager.config.commons.config.logevents.ConfigGeneratorLogEvents;
import ch.post.it.evoting.securedatamanager.config.engine.commands.voters.datapacks.beans.VerificationCardCredentialDataPack;

public class VerificationCardDataWriter extends MultiFileDataWriter<GeneratedVotingCardOutput> {

	public VerificationCardDataWriter(final Path path, final int maxNumCredentialsPerFile) {
		super(path, maxNumCredentialsPerFile);
	}

	@Override
	protected String getLine(final GeneratedVotingCardOutput item) {
		final String verificationCardId = item.getVerificationCardId();
		final String verificationCardSetId = item.getVerificationCardSetId();
		final String electionEventId = item.getElectionEventId();
		final VerificationCardCredentialDataPack verificationCardCredentialDataPack = item.getVerificationCardCredentialDataPack();
		final String verificationCardSerializedKeyStoreB64 = verificationCardCredentialDataPack.getSerializedKeyStore();

		confirmAndLogKeystore(verificationCardSerializedKeyStoreB64, verificationCardId, verificationCardSetId, electionEventId, loggingWriter);

		return String.format("%s,%s,%s,%s", verificationCardId, verificationCardSerializedKeyStoreB64, electionEventId, verificationCardSetId);
	}

	private void confirmAndLogKeystore(final String verificationCardSerializedKeyStoreB64, final String verificationCardId,
			final String verificationCardSetId, final String electionEventId, final LoggingWriter loggingWriter) {

		if (verificationCardSerializedKeyStoreB64.length() > 0) {
			loggingWriter.log(Level.INFO,
					new LogContent.LogContentBuilder().logEvent(ConfigGeneratorLogEvents.GENVCD_SUCCESS_GENERATING_VERIFICATION_CARD_KEYSTORE)
							.electionEvent(electionEventId).user("adminID").additionalInfo("verifcs_id", verificationCardSetId)
							.additionalInfo("verifc_id", verificationCardId).createLogInfo());

		} else {
			final String errorMsg = "Error - the keyStore that is being written to file is invalid";
			loggingWriter.log(Level.ERROR,
					new LogContent.LogContentBuilder().logEvent(ConfigGeneratorLogEvents.GENVCD_ERROR_GENERATING_VERIFICATION_KEYSTORE)
							.electionEvent(electionEventId).user("adminID").additionalInfo("verifcs_id", verificationCardSetId)
							.additionalInfo("verifc_id", verificationCardId).additionalInfo("err_desc", errorMsg).createLogInfo());

			throw new GenerateVerificationCardDataException(errorMsg);
		}
	}
}
