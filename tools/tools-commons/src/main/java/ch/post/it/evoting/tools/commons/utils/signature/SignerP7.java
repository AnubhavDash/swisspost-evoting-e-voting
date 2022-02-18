/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.utils.signature;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.bouncycastle.cms.CMSException;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.certificates.utils.PemUtils;
import ch.post.it.evoting.cryptolib.cmssigner.CMSSigner;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;

public class SignerP7 {

	/**
	 * Sign a file with a given p12 file.
	 */
	public void signP7(final String p12Path, final char[] p12Password, final InputStream dataToSign, final String pathOfFile, final String caPath)
			throws BaseException {

		LogHelper.log(LogAction.APP, "Sign P7", LogSeverity.DEBUG);

		// Validate parameters
		validateParametersP12(p12Path, p12Password, dataToSign, pathOfFile, caPath);

		// p12
		final FileSignerCertificateHolder signerCertHolder = getSignerCertHolder(p12Path, p12Password);

		// Get signer
		final X509Certificate userCertificate = signerCertHolder.getUserCertificate();
		// Get chain
		final List<X509Certificate> chain = signerCertHolder.getUserCertificateChain();
		removeSignerFromChain(chain);
		// Get trusted CA
		final X509Certificate caCertificate = (X509Certificate) SignatureUtils.getCertificateFromPath(caPath);
		// Get private key
		final PrivateKey pKey = signerCertHolder.getUserPrivateKey(p12Password);

		verifyChainAndSign(dataToSign, pathOfFile, userCertificate, chain, caCertificate, pKey);
	}

	/**
	 * Sign a file with a given p12 file.
	 */
	public void signFileP7(final String p12Path, final char[] p12Password, final String pathOfFileToSign, final String caPath) throws BaseException {

		try (final FileInputStream fileInputStream = new FileInputStream(new File(pathOfFileToSign))) {
			signP7(p12Path, p12Password, fileInputStream, pathOfFileToSign, caPath);
		} catch (final IOException e) {
			throw new BaseException("Error opening file to sign: " + pathOfFileToSign, ErrorCode.UNEXPECTED_ERROR, e);
		}

	}

	/**
	 * Sign a file with the given private key and including signer and chain.
	 *
	 * @param fileToSign
	 * @param privateKey
	 * @param chainCaCertificatePath
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @throws BaseException
	 */
	public void signFileP7(final String fileToSign, final String privateKey, final List<String> chainCaCertificatePath, final String csrPath,
			final String electionExportPath, final String electionEventId) throws BaseException {

		try (final FileInputStream fileInputStream = new FileInputStream(new File(fileToSign))) {
			signP7(fileInputStream, fileToSign, privateKey, chainCaCertificatePath, csrPath, electionExportPath, electionEventId);
		} catch (final IOException e) {
			throw new BaseException("Error opening file to sign: " + fileToSign, ErrorCode.UNEXPECTED_ERROR, e);
		}

	}

	/**
	 * Sign a file with the given private key and including signer and chain.
	 *
	 * @param dataToSign
	 * @param pathOfFile
	 * @param privateKey
	 * @param chainCaCertificatePath
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @throws BaseException
	 */
	public void signP7(final InputStream dataToSign, final String pathOfFile, final String privateKey, final List<String> chainCaCertificatePath,
			final String csrPath, final String electionExportPath, final String electionEventId) throws BaseException {

		LogHelper.log(LogAction.APP, "Sign P7", LogSeverity.DEBUG);

		final String signerPath = SignatureUtils.getCertificatePath(electionExportPath, electionEventId, csrPath);

		// Validate parameters
		validateParameters(privateKey, signerPath, dataToSign, pathOfFile);

		// Get signer
		final X509Certificate signer = (X509Certificate) SignatureUtils.getCertificateFromPath(signerPath);
		// Get chain
		final List<X509Certificate> chainCertificates = new ArrayList<>();
		if (chainCaCertificatePath != null && !chainCaCertificatePath.isEmpty()) {
			for (final String certificateCA : chainCaCertificatePath) {
				chainCertificates.add((X509Certificate) SignatureUtils.getCertificateFromPath(certificateCA));
			}
		}
		// Get trusted CA
		X509Certificate caCertificate = null;
		if (!chainCertificates.isEmpty()) {
			caCertificate = SignatureUtils.getTopCAFromChain(chainCertificates);
		}
		// Key is a PEM file
		PrivateKey pKey = null;
		try {
			pKey = PemUtils.privateKeyFromPem(privateKey);
		} catch (final GeneralCryptoLibException crypE) {
			throw new BaseException("Error in private key " + privateKey + ". Cause: " + crypE.getLocalizedMessage(), ErrorCode.GENERAL_ERROR, crypE);
		}

		verifyChainAndSign(dataToSign, pathOfFile, signer, chainCertificates, caCertificate, pKey);
	}

	/**
	 * This method verify chain and sign the file.
	 *
	 * @param dataToSign
	 * @param pathOfFile
	 * @param signer
	 * @param chainCertificates
	 * @param caCertificate
	 * @param pKey
	 * @throws BaseException
	 */
	private void verifyChainAndSign(final InputStream dataToSign, final String pathOfFile, final X509Certificate signer,
			final List<X509Certificate> chainCertificates, final X509Certificate caCertificate, final PrivateKey pKey) throws BaseException {

		// signature
		final FileOutputStream signature = getSignatureFileOutputStream(pathOfFile);

		if (chainCertificates != null && !chainCertificates.isEmpty()) {
			verifyChain(signer, chainCertificates, caCertificate);
		}

		try {
			final List<Certificate> chain = chainCertificates.stream().map(c -> (Certificate) c).collect(Collectors.toList());
			CMSSigner.sign(dataToSign, signature, signer, chain, pKey);

			LogHelper.log(LogAction.APP, "Sign P7 OK", LogSeverity.DEBUG);
		} catch (final IOException | CMSException e) {
			throw new BaseException("Error signing " + pathOfFile + ". Cause: " + e.getLocalizedMessage(), ErrorCode.GENERAL_ERROR, e);
		}
	}

	/**
	 * Validate parameters
	 *
	 * @param p12Path
	 * @param p12Password
	 * @param dataToSign
	 * @param pathOfFile
	 * @param caPath
	 * @throws ValidationException
	 */
	private void validateParametersP12(final String p12Path, final char[] p12Password, final InputStream dataToSign, final String pathOfFile,
			final String caPath) throws ValidationException {

		if (dataToSign == null) {
			throw new ValidationException("File to check is null or empty", ErrorCode.FILE_NOT_FOUND);
		}

		if (p12Password == null || p12Password.length == 0) {
			throw new ValidationException("Password to open p12 is null or empty", ErrorCode.CONTENT_NOT_VALID);
		}

		if (p12Path == null || p12Path.isEmpty()) {
			throw new ValidationException("Password to open p12 is null or empty", ErrorCode.CONTENT_NOT_VALID);
		}

		if (caPath == null || caPath.isEmpty()) {
			throw new ValidationException("Trusted CA certificate is null or empty", ErrorCode.CONTENT_NOT_VALID);
		}

		if (pathOfFile == null || pathOfFile.isEmpty()) {
			throw new ValidationException("Path of file is null or empty", ErrorCode.CONTENT_NOT_VALID);
		}
	}

	/**
	 * Validate parameters
	 *
	 * @param privateKey
	 * @param signerPath
	 * @param dataToSign
	 * @param pathOfFile
	 * @throws ValidationException
	 */
	private void validateParameters(final String privateKey, final String signerPath, final InputStream dataToSign, final String pathOfFile)
			throws ValidationException {

		if (privateKey == null || privateKey.isEmpty()) {
			throw new ValidationException("Private key to sign is empty", ErrorCode.CONTENT_NOT_VALID);
		}

		if (signerPath == null || signerPath.isEmpty()) {
			throw new ValidationException("Certificate with public key is empty", ErrorCode.CONTENT_NOT_VALID);
		}

		if (dataToSign == null) {
			throw new ValidationException("Data to sign is null", ErrorCode.FILE_NOT_FOUND);
		}

		if (pathOfFile == null || pathOfFile.isEmpty()) {
			throw new ValidationException("Path of file to sign is empty", ErrorCode.FILE_NOT_FOUND);
		}
	}

	/**
	 * This method returns an initialized FileSignerCertificateHolder.
	 *
	 * @param p12Path
	 * @param p12Password
	 * @return the FileSignerCertificateHolder
	 * @throws BaseException
	 */
	private FileSignerCertificateHolder getSignerCertHolder(final String p12Path, final char[] p12Password) throws BaseException {

		FileSignerCertificateHolder signerCertHolder = null;

		try {
			signerCertHolder = new FileSignerCertificateHolder(p12Path, p12Password);
		} catch (final IOException e) {
			throw new BaseException("Error loading p12 file: " + p12Path + ". Cause: " + e.getLocalizedMessage(), ErrorCode.ERROR_PARSING_FILE, e);
		}

		return signerCertHolder;
	}

	/**
	 * Returns the output stream where the signed information will be
	 *
	 * @param pathOfFile
	 * @return FileOutputStream
	 * @throws BaseException
	 */
	private FileOutputStream getSignatureFileOutputStream(final String pathOfFile) throws BaseException {

		final String p7Path = pathOfFile + Constants.P7_EXTENSION;

		try {
			return new FileOutputStream(p7Path);
		} catch (final FileNotFoundException e) {
			throw new BaseException("File not found " + p7Path + ". Cause: " + e.getLocalizedMessage(), ErrorCode.FILE_NOT_FOUND, e);
		}
	}

	/**
	 * Remove no CA certificates
	 *
	 * @param chain
	 */
	private void removeSignerFromChain(final List<X509Certificate> chain) {

		if (chain != null && !chain.isEmpty()) {
			chain.removeIf(cert -> cert.getBasicConstraints() == -1);
		}
	}

	/**
	 * This method verifies the chain without a given CA.
	 *
	 * @param userCertificate
	 * @param chain
	 * @param caCertificate
	 * @throws BaseException
	 */
	private void verifyChain(final X509Certificate userCertificate, final List<X509Certificate> chain, final X509Certificate caCertificate)
			throws BaseException {

		LogHelper.log(LogAction.APP, "Sign P7 - Verify chain", LogSeverity.DEBUG);

		if (chain != null && !chain.isEmpty()) {

			// Transform to array
			final X509Certificate[] arrayChain = chain.stream().toArray(size -> new X509Certificate[size]);

			try {
				final boolean valid = SignatureUtils.chainVerifier(userCertificate, arrayChain, caCertificate);

				if (!valid) {
					throw new BaseException("Chain is not valid.", ErrorCode.CONTENT_NOT_VALID);
				}
			} catch (final GeneralCryptoLibException e) {
				throw new BaseException("Error verifying chain. Cause: " + e.getLocalizedMessage(), ErrorCode.CONTENT_NOT_VALID, e);
			}
		}
	}

}
