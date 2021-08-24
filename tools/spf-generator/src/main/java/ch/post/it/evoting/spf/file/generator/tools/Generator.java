/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.spf.file.generator.tools;

import java.io.File;
import java.nio.file.Paths;
import java.util.List;

import ch.post.it.evoting.spf.file.generator.model.VotingCardList;
import ch.post.it.evoting.spf.file.generator.utils.XmlPrintFileUtils;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DataConfig;
import ch.post.it.evoting.tools.commons.utils.JsonFileUtils;
import ch.post.it.evoting.tools.commons.utils.signature.SignerP7;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierMetadata;

/**
 * The type Generator.
 */
public class Generator {

	private final JsonFileUtils jsonFileUtils = new JsonFileUtils();

	private final VerifierMetadata verifier = new VerifierMetadata();

	private final SignerP7 signer = new SignerP7();

	/**
	 * Method to read, parse, generate and sign a print file.
	 *
	 * @param printingDataPath
	 * @param printingDataPattern
	 * @param votingCardAliasToIdPath
	 * @param dcPath
	 * @param printPath
	 * @param privateKey
	 * @param chainPath
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param verifySign
	 * @param sign
	 * @throws BaseException
	 */
	public void generatePrintFile(final String printingDataPath, final String printingDataPattern, final String votingCardAliasToIdPath,
			final String dcPath, final String printPath, final String privateKey, final List<String> abCaChainPath, final String csrPath,
			String electionExportPath, final String electionEventId, final Boolean verifySign, boolean sign) throws BaseException {

		File dataConfigFile = new File(dcPath);

		if (verifySign) {
			LogHelper.log(LogAction.SPF, "Verify signature of files", LogSeverity.DEBUG);
			verifier.verifySignatureOfFiles(electionExportPath, csrPath, electionEventId, abCaChainPath, dcPath, votingCardAliasToIdPath);
		}

		DataConfig dataConfig = jsonFileUtils.readFromFile(Paths.get(dataConfigFile.getPath()), DataConfig.class);

		VotingCardList printFile = PrintFileBuilder.buildEvotingPrint(printingDataPath, printingDataPattern, votingCardAliasToIdPath, dataConfig);

		// Create file
		XmlPrintFileUtils.writeXML(printPath, printFile);

		if (sign) {
			signer.signFileP7(printPath, privateKey, abCaChainPath, csrPath, electionExportPath, electionEventId);
		}

		LogHelper.log(LogAction.SPF_OK, printPath + " file generated correctly", ErrorCode.SUCCESS, LogSeverity.INFO);
	}
}
