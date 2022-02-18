/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.results.counter.tools;

import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.FileHandlingException;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.integration.sdf.Results;
import ch.post.it.evoting.tools.commons.utils.XmlFileUtils;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierP7;

public class Reader {

	private final XmlFileUtils xmlFileUtils = new XmlFileUtils();

	private final VerifierP7 verifier = new VerifierP7();

	/**
	 * Read configuration file.
	 *
	 * @param path
	 * @param integrationCaPath
	 * @param verifySign
	 * @return the configuration
	 * @throws BaseException
	 */
	public Configuration readEVotingConfig(String path, String integrationCaPath, boolean verifySign) throws BaseException {
		if (path.isEmpty() || !xmlFileUtils.validateFile(path)) {
			throw new FileHandlingException("File configuration-anonymized.xml not found", ErrorCode.FILE_NOT_FOUND);
		}

		if (verifySign) {
			verifier.verifyP7Signature(path, integrationCaPath);
		}

		Configuration eVotingConfig = xmlFileUtils.parseXML(path, xmlFileUtils.getSchema(Constants.E_VOTING_CONFIG_XSD), Configuration.class);

		return eVotingConfig;
	}

	/**
	 * Read decrypt file.
	 *
	 * @param path
	 * @param abCaPath
	 * @param verifySign
	 * @return the result
	 * @throws BaseException
	 */
	public Results readEVotingDecrypt(String path, String abCaPath, boolean verifySign) throws BaseException {

		if (path.isEmpty() || !xmlFileUtils.validateFile(path)) {
			throw new FileHandlingException("File eVoting-decrypt.xml not found", ErrorCode.FILE_NOT_FOUND);
		}

		if (verifySign) {
			verifier.verifyP7Signature(path, abCaPath);
		}

		Results eVotingDecrypt = xmlFileUtils.parseXML(path, xmlFileUtils.getSchema(Constants.E_VOTING_DECRYPT_XSD), Results.class);

		return eVotingDecrypt;
	}

}
