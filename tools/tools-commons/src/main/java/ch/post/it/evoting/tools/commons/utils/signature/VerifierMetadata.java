/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils.signature;

import java.io.InputStream;
import java.security.PublicKey;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import ch.post.it.evoting.cryptolib.api.asymmetric.AsymmetricServiceAPI;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.utils.FileUtils;
import ch.post.it.evoting.votingserver.commons.verify.MetadataFileVerifier;

/**
 * The type Verifier.
 */
public class VerifierMetadata {

	/**
	 * Instantiates a new Verifier.
	 */
	public VerifierMetadata() {
		Security.addProvider(new BouncyCastleProvider());
	}

	/**
	 * This method verifies all received files.
	 *
	 * @param electionExportPath
	 * @param csrPath
	 * @param electionEventId
	 * @param chainCaCertificatePath
	 * @param fileToVerify
	 * @throws BaseException
	 */
	public void verifySignatureOfFiles(final String electionExportPath, final String csrPath, final String electionEventId,
			final List<String> chainCaCertificatePath, final String... fileToVerify) throws BaseException {

		LogHelper.log(LogAction.APP, "Start to Verify Metadata sign", LogSeverity.INFO);

		boolean result = false;

		if (fileToVerify != null) {
			// Get certificate path
			final String certificatePath = SignatureUtils.getCertificatePath(electionExportPath, electionEventId, csrPath);
			final Certificate abSigner = SignatureUtils.getCertificateFromPath(certificatePath);

			// Verify sign of each file
			for (final String filePath : fileToVerify) {
				result = verifySignatureFromMetadata(abSigner, filePath.concat(Constants.METADATA_EXTENSION), filePath);
				if (!result) {
					throw new ValidationException("Failed verification of signature for file:" + filePath, ErrorCode.CONTENT_NOT_VALID);
				}
			}

			// Verify chain
			result = verifyChain(abSigner, chainCaCertificatePath);
			if (!result) {
				throw new ValidationException("Failed verification of chain of Admin Board", ErrorCode.CONTENT_NOT_VALID);
			}

			LogHelper.log(LogAction.APP, "Verify Metadata sign - OK", LogSeverity.INFO);
		}
	}

	/**
	 * Verify signature boolean.
	 *
	 * @param abSigner       Certificate autosign
	 * @param signedFilePath path of signed file
	 * @param sourceFilePath path of source file
	 * @return true ok||false nok
	 */
	private Boolean verifySignatureFromMetadata(final Certificate abSigner, final String signedFilePath, final String sourceFilePath)
			throws BaseException {
		Boolean out = false;

		if (abSigner != null && FileUtils.validatePaths(signedFilePath) && FileUtils.validatePaths(sourceFilePath)) {

			try (final InputStream fisSigned = FileUtils.loadFile(signedFilePath); final InputStream fisSource = FileUtils.loadFile(sourceFilePath)) {

				final AsymmetricServiceAPI asymmetricService = new AsymmetricService();
				final MetadataFileVerifier metadataFileVerifier = new MetadataFileVerifier(asymmetricService);
				final PublicKey pubKey = abSigner.getPublicKey();
				out = metadataFileVerifier.verifySignature(pubKey, fisSigned, fisSource);

			} catch (final Exception e) {
				throw new BaseException("There was an error verifying file. Cause: " + e.getLocalizedMessage(), ErrorCode.GENERAL_ERROR, e);
			}
		}

		return out;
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
			final X509Certificate lfCertificate = (X509Certificate) abSigner;

			// Get certificates from path
			final List<X509Certificate> chainCertificates = new ArrayList<>();
			chainCaCertificatePath.stream().forEach(ca -> {
				try {
					chainCertificates.add((X509Certificate) SignatureUtils.getCertificateFromPath(ca));
				} catch (final BaseException e) {
					throw new RuntimeException(e);
				}
			});

			// Get trusted CA
			final X509Certificate topCaCertificate = SignatureUtils.getTopCAFromChain(chainCertificates);

			// Transform to array
			final X509Certificate[] chain = chainCertificates.stream().toArray(size -> new X509Certificate[size]);

			// Validate chain
			try {
				valid = SignatureUtils.chainVerifier(lfCertificate, chain, topCaCertificate);
			} catch (final GeneralCryptoLibException e) {
				throw new BaseException("Error verifying chain of Admin Board. Cause: " + e.getLocalizedMessage(), ErrorCode.CONTENT_NOT_VALID, e);
			}
		}

		return valid;
	}
}
