/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils.signature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Arrays;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.BaseRuntimeException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.votingserver.commons.verify.CSVVerifier;

/**
 * The CSV verifier
 */
public class VerifierCsv {

	/**
	 * Instantiates a new Verifier.
	 */
	public VerifierCsv() {
		Security.addProvider(new BouncyCastleProvider());
	}

	/**
	 * Verify a signed csv
	 *
	 * @param certificate
	 * @param csvSignedFile
	 * @param chain
	 * @param originalFile
	 * @throws BaseException
	 */
	public void verifyCsvSign(final String certificate, final Path csvSignedFile, final String[] chain, final String originalFile)
			throws BaseException {

		LogHelper.log(LogAction.APP, "Start to Verify CSV sign", LogSeverity.INFO);

		boolean valid;

		validateParameters(certificate, csvSignedFile);

		final Certificate signerCert = SignatureUtils.extractPublicKeyFromCertificate(certificate);

		// Verify signature
		valid = verifySignature(signerCert, csvSignedFile);
		if (!valid) {
			// This allows to show in logs the correct name
			String fileToShow = csvSignedFile.toString();
			if (originalFile != null && !originalFile.isEmpty()) {
				fileToShow = originalFile;
				csvSignedFile.toFile().delete();
			}
			throw new ValidationException("Failed verification of signature for file:" + fileToShow, ErrorCode.CONTENT_NOT_VALID);
		}

		// Verify chain
		if (chain != null && chain.length > 0) {
			valid = verifyChain(signerCert, chain, csvSignedFile);
			if (!valid) {
				// This allows to show in logs the correct name
				String fileToShow = csvSignedFile.toString();
				if (originalFile != null && !originalFile.isEmpty()) {
					fileToShow = originalFile;
					csvSignedFile.toFile().delete();
				}
				throw new ValidationException("Failed verification of chain for file:" + fileToShow, ErrorCode.CONTENT_NOT_VALID);
			}
		}

		LogHelper.log(LogAction.APP, "Verify CSV sign - OK", LogSeverity.INFO);
	}

	/**
	 * This method checks received parameters
	 *
	 * @param certificate
	 * @param csvSignedFile
	 * @throws ValidationException
	 */
	private void validateParameters(final String certificate, final Path csvSignedFile) throws ValidationException {

		if (certificate == null || certificate.isEmpty()) {
			throw new ValidationException("Signer certificate to verify signature of CSV is empty or null", ErrorCode.CONTENT_NOT_VALID);
		}

		if (csvSignedFile == null || !Files.exists(csvSignedFile)) {
			throw new ValidationException("CSV file to verify  doesn't exist", ErrorCode.CONTENT_NOT_VALID);
		}
	}

	/**
	 * This method verifies signature of file.
	 *
	 * @param signerCert
	 * @param csvSignedFile
	 * @return
	 * @throws ValidationException
	 */
	private boolean verifySignature(final Certificate signerCert, final Path csvSignedFile) throws ValidationException {

		boolean valid = false;

		if (signerCert != null && csvSignedFile != null) {
			final CSVVerifier csvVerifier = new CSVVerifier();
			try {
				valid = csvVerifier.verify(signerCert.getPublicKey(), csvSignedFile);
			} catch (final BaseRuntimeException | IOException | GeneralCryptoLibException e) {
				throw new ValidationException("Failed verification of signature for file:" + csvSignedFile + ". Cause: " + e.getLocalizedMessage(),
						ErrorCode.CONTENT_NOT_VALID);
			}
		}

		return valid;
	}

	/**
	 * This method verifies the chain of certificates.
	 *
	 * @param signerCert
	 * @param chain
	 * @param csvSignedFile
	 * @return
	 * @throws ValidationException
	 */
	private boolean verifyChain(final Certificate signerCert, final String[] chain, final Path csvSignedFile) throws ValidationException {

		boolean valid = false;

		if (signerCert != null) {
			final X509Certificate leafCert = (X509Certificate) signerCert;
			final X509Certificate[] x509chain = Arrays.stream(chain).map(c -> {
				try {
					return (X509Certificate) SignatureUtils.extractPublicKeyFromCertificate(c);
				} catch (final BaseException e) {
					throw new RuntimeException(e);
				}
			}).toArray(size -> new X509Certificate[size]);

			final X509Certificate topCa = SignatureUtils.getTopCAFromChain(Arrays.asList(x509chain));

			try {
				valid = SignatureUtils.chainVerifier(leafCert, x509chain, topCa);
			} catch (final GeneralCryptoLibException e) {
				throw new ValidationException("Failed verification of chain for file: " + csvSignedFile + ". Cause: " + e.getLocalizedMessage(),
						ErrorCode.CONTENT_NOT_VALID, e);
			}
		}

		return valid;
	}

}
