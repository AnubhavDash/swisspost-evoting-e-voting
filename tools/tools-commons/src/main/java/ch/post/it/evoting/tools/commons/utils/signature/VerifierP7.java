/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils.signature;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.bouncycastle.cms.CMSException;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.cmssigner.CMSSigner;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;

/**
 * P7 Verifier
 */
public class VerifierP7 {

	public VerifierP7() {
		Security.addProvider(new BouncyCastleProvider());
	}

	/**
	 * @param signedFile
	 * @throws BaseException
	 */
	public void verifyP7Signature(final String signedFile, final String caPath) throws BaseException {

		LogHelper.log(LogAction.APP, "Verify P7 sign", LogSeverity.DEBUG);

		validateParameters(signedFile, caPath);

		byte[] p7Buffer = getP7BufferFromFile(signedFile);

		Certificate[][] certificates;
		try {
			// Get stream of signed file
			InputStream dataIs = new FileInputStream(signedFile);

			certificates = CMSSigner.verify(p7Buffer, dataIs);
		} catch (FileNotFoundException e) {
			throw new BaseException(String.format("File not found: %s. Cause: %s", signedFile, e.getLocalizedMessage()), ErrorCode.FILE_NOT_FOUND, e);
		} catch (CMSException | IOException e) {
			throw new BaseException(String.format("Error verifying file %s. Cause: %s", signedFile, e.getLocalizedMessage()), ErrorCode.GENERAL_ERROR,
					e);
		}

		// Validate chain with CA
		X509Certificate caCertificate = (X509Certificate) SignatureUtils.getCertificateFromPath(caPath);
		if (!verifyCaCertificateWithChain(certificates, caCertificate)) {
			throw new BaseException("Error verifying file " + signedFile, ErrorCode.GENERAL_ERROR);
		}

		LogHelper.log(LogAction.APP, "Verify P7 OK", LogSeverity.DEBUG);
	}

	/**
	 * This method checks the parameters.
	 *
	 * @param signedFile
	 * @param caPath
	 * @throws BaseException
	 */
	private void validateParameters(final String signedFile, final String caPath) throws BaseException {

		if (signedFile == null || signedFile.isEmpty()) {
			throw new BaseException("File to check is null", ErrorCode.FILE_NOT_FOUND);
		}

		if (caPath == null || caPath.isEmpty()) {
			throw new BaseException("CA certificate not received", ErrorCode.FILE_NOT_FOUND);
		}
	}

	/**
	 * This method returns a byte[] of the p7 file
	 *
	 * @param signedFile
	 * @return byte[]
	 * @throws BaseException
	 */
	private byte[] getP7BufferFromFile(final String signedFile) throws BaseException {

		String p7Path = signedFile + Constants.P7_EXTENSION;
		File p7File = new File(p7Path);
		byte[] p7Buffer = new byte[(int) p7File.length()];

		// Load in an input stream
		DataInputStream p7In;
		try {
			p7In = new DataInputStream(new FileInputStream(p7File));
		} catch (FileNotFoundException e) {
			throw new BaseException(String.format("File not found: %s. Cause: %s", p7Path, e.getLocalizedMessage()), ErrorCode.FILE_NOT_FOUND, e);
		}

		// Fill buffer
		try {
			p7In.readFully(p7Buffer);
			p7In.close();
		} catch (IOException e) {
			throw new BaseException(String.format("Error parsing file %s. Cause: %s", p7Path, e.getLocalizedMessage()), ErrorCode.ERROR_PARSING_FILE,
					e);
		}

		return p7Buffer;
	}

	/**
	 * Verify CA certificate.
	 *
	 * @param certificates
	 * @param caCertificate
	 * @return
	 * @throws BaseException
	 */
	private boolean verifyCaCertificateWithChain(Certificate[][] certificates, X509Certificate caCertificate) throws BaseException {

		boolean valid = false;

		if (certificates != null && certificates.length > 0 && caCertificate != null) {

			List<X509Certificate> x509CertList = new ArrayList<>(Arrays.asList(certificates[0])).stream().map(c -> (X509Certificate) c)
					.collect(Collectors.toList());

			// Get signer and remove signer from chain
			X509Certificate lfCert = SignatureUtils.removeLeafCertificateFromChain(x509CertList);

			X509Certificate[] chain = x509CertList.stream().toArray(size -> new X509Certificate[size]);

			try {
				valid = SignatureUtils.chainVerifier(lfCert, chain, caCertificate);
			} catch (GeneralCryptoLibException e) {
				LogHelper.log(LogAction.APP, "Verify P7 - Error verifying chain with trusted CA. Cause: " + e.getLocalizedMessage(),
						LogSeverity.ERROR);
				throw new BaseException("Error verifying chain with trusted CA. Cause: " + e.getLocalizedMessage(), ErrorCode.CONTENT_NOT_VALID, e);
			}
		}
		return valid;
	}

}
