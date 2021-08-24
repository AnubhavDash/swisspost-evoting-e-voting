/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils.signature;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.PrivateKey;
import java.security.Security;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.json.Json;
import javax.json.JsonWriter;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;
import ch.post.it.evoting.cryptolib.certificates.utils.PemUtils;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.votingserver.commons.sign.MetadataFileSigner;
import ch.post.it.evoting.votingserver.commons.sign.SignatureMetadata;

/**
 * The type Signer metadata.
 */
public class SignerMetadata {

	/**
	 * Sign file.
	 *
	 * @param privateKey
	 * @param fileToSign
	 * @throws BaseException
	 */
	public void signFile(final String privateKey, final String fileToSign) throws BaseException {

		try (FileInputStream fileInput = new FileInputStream(new File(fileToSign))) {

			sign(privateKey, fileInput, fileToSign);

		} catch (IOException e) {
			throw new BaseException("Failed accessing file to sign " + fileToSign, ErrorCode.UNEXPECTED_ERROR, e);
		}
	}

	/**
	 * Sign.
	 *
	 * @param privateKey the private key
	 * @param dataToSign stream of file to sign
	 * @param pathOfFile path of file to sign
	 * @throws BaseException the base exception
	 */
	public void sign(String privateKey, InputStream dataToSign, final String pathOfFile) throws BaseException {
		try {
			validateParameters(privateKey, dataToSign, pathOfFile);

			Security.addProvider(new BouncyCastleProvider());

			// Key is a PEM file
			PrivateKey pKey = PemUtils.privateKeyFromPem(privateKey);

			Map<String, String> map = new LinkedHashMap<>();
			map.put(SignatureFieldsConstants.SIG_FIELD_COMPONENT, "eCH-Tools");
			map.put(SignatureFieldsConstants.SIG_FIELD_FILENAME, pathOfFile);

			MetadataFileSigner mdfs = new MetadataFileSigner(new AsymmetricService());
			SignatureMetadata signature = mdfs.createSignature(pKey, dataToSign, map);

			OutputStream os = new FileOutputStream(pathOfFile + Constants.METADATA_EXTENSION);
			try (JsonWriter json = Json.createWriter(os)) {
				json.writeObject(signature.toJsonObject());
			}

		} catch (IOException | GeneralCryptoLibException e) {
			throw new ValidationException("Unable to sign file " + pathOfFile + ". Cause: " + e.getLocalizedMessage(), ErrorCode.GENERAL_ERROR, e);
		}
	}

	/**
	 * Validate parameters
	 *
	 * @param privateKey
	 * @param dataToSign
	 * @param pathOfFile
	 * @throws ValidationException
	 */
	private void validateParameters(String privateKey, final InputStream dataToSign, final String pathOfFile) throws ValidationException {

		if (privateKey == null || privateKey.isEmpty()) {
			throw new ValidationException("Private key is empty or null", ErrorCode.CONTENT_NOT_VALID);
		}

		if (dataToSign == null) {
			throw new ValidationException("Data to sign is null", ErrorCode.CONTENT_NOT_VALID);
		}

		if (pathOfFile == null || pathOfFile.isEmpty()) {
			throw new ValidationException("Path of file is empty or null", ErrorCode.CONTENT_NOT_VALID);
		}
	}
}
