/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.utils.signature;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.FileHandlingException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.product.SignedObject;
import ch.post.it.evoting.tools.commons.utils.JsonFileUtils;

import io.jsonwebtoken.Jwts;

public class VerifierJson {

	public VerifierJson() {
		Security.addProvider(new BouncyCastleProvider());
	}

	/**
	 * This method verifies electionInformation
	 *
	 * @param signerCertificate
	 * @param jsonSignedFile
	 * @param jsonClass
	 * @param chainCaCertificatePath
	 * @throws BaseException
	 */
	public void verifySignedJson(final Certificate signerCertificate, final Path jsonSignedFile, final Class<?> jsonClass,
			final List<String> chainCaCertificatePath) throws BaseException {

		LogHelper.log(LogAction.APP, "Start to Verify JSON sign", LogSeverity.INFO);

		SignedObject signedJSON = getSignedObjectFromJson(jsonSignedFile);

		Map<String, Object> claimMapRecovered = Jwts.parser().setSigningKey(signerCertificate.getPublicKey())
				.parseClaimsJws(signedJSON.getSignature()).getBody();

		final ObjectMapper mapper = new ObjectMapper();

		Object recoveredSignedObject = claimMapRecovered.get("objectToSign");
		mapper.convertValue(recoveredSignedObject, jsonClass);

		if (!verifyChain(signerCertificate, chainCaCertificatePath)) {
			throw new BaseException("Error verifying chain for: " + jsonSignedFile, ErrorCode.CONTENT_NOT_VALID);
		}

		LogHelper.log(LogAction.APP, "Verify JSON sign - OK", LogSeverity.INFO);
	}

	/**
	 * This method returns the signed object in json file.
	 *
	 * @param jsonSignedFile
	 * @return
	 * @throws BaseException
	 */
	private SignedObject getSignedObjectFromJson(final Path jsonSignedFile) throws BaseException {

		SignedObject signedJSON;

		if (jsonSignedFile == null) {
			throw new BaseException("Json file is empty or null", ErrorCode.ERROR_PARSING_FILE);
		}

		Path signedPath = Paths.get(jsonSignedFile.toString() + Constants.SIGN_EXTENSION);

		try {
			JsonFileUtils jsonUtils = new JsonFileUtils();
			signedJSON = jsonUtils.readFromFile(signedPath, SignedObject.class);
		} catch (FileHandlingException e) {
			throw new BaseException("Error reading json" + jsonSignedFile + ". Cause: " + e.getLocalizedMessage(), ErrorCode.ERROR_PARSING_FILE, e);
		}

		return signedJSON;
	}

	/**
	 * It verifies the given chain
	 *
	 * @param abSigner
	 * @param chainCaCertificatePath
	 * @return
	 * @throws BaseException
	 */
	private boolean verifyChain(final Certificate abSigner, final List<String> chainCaCertificatePath) throws BaseException {

		boolean valid = false;

		if (chainCaCertificatePath != null && !chainCaCertificatePath.isEmpty() && abSigner != null) {
			// Cast signer
			X509Certificate lfCertificate = (X509Certificate) abSigner;

			// Get certificates from path
			List<X509Certificate> chainCertificates = new ArrayList<>();
			chainCaCertificatePath.stream().forEach(ca -> {
				try {
					chainCertificates.add((X509Certificate) SignatureUtils.getCertificateFromPath(ca));
				} catch (BaseException e) {
					throw new RuntimeException(e);
				}
			});

			// Get trusted CA
			X509Certificate topCaCertificate = SignatureUtils.getTopCAFromChain(chainCertificates);

			// Transform to array
			X509Certificate[] chain = chainCertificates.stream().toArray(size -> new X509Certificate[size]);

			// Validate chain
			try {
				valid = SignatureUtils.chainVerifier(lfCertificate, chain, topCaCertificate);
			} catch (GeneralCryptoLibException e) {
				throw new BaseException("Error verifying chain of Admin Board. Cause: " + e.getLocalizedMessage(), ErrorCode.CONTENT_NOT_VALID, e);
			}
		}

		return valid;
	}
}
