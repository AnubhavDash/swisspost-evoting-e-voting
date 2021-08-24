/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.output.tools;

import java.util.List;

import ch.post.it.evoting.ech.output.tools.builder.Ech0110Builder;
import ch.post.it.evoting.ech.results.counter.model.dto.ResultCounter;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.Delivery;
import ch.post.it.evoting.tools.commons.utils.XmlFileUtils;
import ch.post.it.evoting.tools.commons.utils.signature.SignerP7;

/**
 * The type Generator.
 */
public class Generator {

	private final XmlFileUtils xmlFileUtils = new XmlFileUtils();

	private final SignerP7 signer = new SignerP7();

	/**
	 * Generate ech 110.
	 *
	 * @param eVotingConfig
	 * @param eVotingDecrypt
	 * @param ech0110Path
	 * @param results
	 * @param privateKey
	 * @param chainPath
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param sign
	 */
	public void generateEch110(final Configuration eVotingConfig, final String ech0110Path, final ResultCounter results, final String privateKey,
			final List<String> abChainPath, final String csrPath, String electionExportPath, final String electionEventId, final boolean sign) {

		try {
			Ech0110Builder builder = new Ech0110Builder();

			Delivery delivery = builder.build(eVotingConfig, results);

			if (ech0110Path.lastIndexOf(Constants.XML_FILE_EXTENSION) > -1) {
				// Create the file
				XmlFileUtils.writeXMLToFile(delivery, xmlFileUtils.getSchema(Constants.ECH_0110_XSD), ech0110Path, Delivery.class);
				if (sign) {
					signer.signFileP7(ech0110Path, privateKey, abChainPath, csrPath, electionExportPath, electionEventId);
				}

				LogHelper.log(LogAction.BUILD_ECH0110_OK, ech0110Path + " file generated correctly", ErrorCode.SUCCESS, LogSeverity.INFO);
			} else {
				LogHelper
						.log(LogAction.BUILD_ECH0110_KO, "Invalid extension of eCH0110 file output", ErrorCode.ERROR_PARSING_FILE, LogSeverity.ERROR);
			}

		} catch (BaseException e) {
			LogHelper.log(LogAction.BUILD_ECH0110_KO, e, e.getErrorCode(), LogSeverity.ERROR);
		}
	}
}
