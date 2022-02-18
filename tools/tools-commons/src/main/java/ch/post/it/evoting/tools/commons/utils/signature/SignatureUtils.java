/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.utils.signature;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.certificates.bean.X509CertificateType;
import ch.post.it.evoting.cryptolib.certificates.bean.X509DistinguishedName;
import ch.post.it.evoting.cryptolib.certificates.factory.CryptoX509Certificate;
import ch.post.it.evoting.cryptolib.certificates.utils.PemUtils;
import ch.post.it.evoting.cryptolib.certificates.utils.X509CertificateChainValidator;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.FileHandlingException;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionEvent;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionExport;
import ch.post.it.evoting.tools.commons.utils.JsonFileUtils;

public class SignatureUtils {

	/**
	 * Search in electionExport the authority identification, for the certificate.
	 *
	 * @param electionExportPath
	 * @param electionEventId
	 * @param csrPath
	 * @return
	 * @throws FileHandlingException
	 */
	public static String getCertificatePath(final String electionExportPath, final String electionEventId, final String csrPath)
			throws FileHandlingException {

		String certificatePath = null;

		if (electionExportPath != null && !electionExportPath.isEmpty() && electionEventId != null && !electionEventId.isEmpty()) {

			// Read electionExport
			final JsonFileUtils jsonFileUtils = new JsonFileUtils();
			final ElectionExport electionExport = jsonFileUtils.readFromFile(Paths.get(electionExportPath), ElectionExport.class);

			// Search the election event in electionExport
			final Optional<ElectionEvent> opEE = electionExport.getElectionEvents().stream()
					.filter(ee -> ee.getId() != null && ee.getId().equals(electionEventId)).findFirst();

			String filename = null;
			if (opEE.isPresent()) {
				// Get the administrationAuthority
				filename = opEE.map(ee -> ee.getAdministrationAuthority().getId()).get();
			}

			certificatePath = csrPath.concat(File.separator).concat(filename).concat(Constants.PEM_EXTENSION);
		}

		return certificatePath;
	}

	/**
	 * This method checks if the chain is valid.
	 *
	 * @param leafCertificate
	 * @param chain
	 * @param trustedCaCertificate
	 * @return
	 * @throws GeneralCryptoLibException
	 */
	public static boolean chainVerifier(final X509Certificate leafCertificate, X509Certificate[] chain, final X509Certificate trustedCaCertificate)
			throws GeneralCryptoLibException, ValidationException {

		final boolean validChain;

		chain = cleanChainOfTrustedCA(chain, trustedCaCertificate);

		// To get subject dn
		final CryptoX509Certificate wrappedCertificate = new CryptoX509Certificate(leafCertificate);

		final X509DistinguishedName[] subjectDns = Arrays.stream(chain).map(c -> {
			try {
				return new CryptoX509Certificate(c).getSubjectDn();
			} catch (final GeneralCryptoLibException e) {
				throw new RuntimeException(e);
			}
		}).toArray(size -> new X509DistinguishedName[size]);

		final X509CertificateChainValidator chainValidator = new X509CertificateChainValidator(leafCertificate, X509CertificateType.SIGN,
				wrappedCertificate.getSubjectDn(), chain, subjectDns, trustedCaCertificate);

		validChain = chainValidator.validate().isEmpty();

		return validChain;
	}

	/**
	 * If chain has trusted CA, this is removed.
	 *
	 * @param chain
	 * @param trustedCaCertificate
	 */
	private static X509Certificate[] cleanChainOfTrustedCA(final X509Certificate[] chain, final X509Certificate trustedCaCertificate) {

		X509Certificate[] cleanedChain = new X509Certificate[0];

		if (chain != null && chain.length > 0) {
			final List<X509Certificate> chainList = new ArrayList<>(Arrays.asList(chain));
			final Iterator<X509Certificate> it = chainList.iterator();
			int i = 0;
			int trustedCA = -1;
			while (it.hasNext()) {
				i++;
				final X509Certificate cert = it.next();
				if (cert.equals(trustedCaCertificate)) {
					trustedCA = i;
				}
				if (i >= trustedCA && trustedCA != -1) {
					it.remove();
				}

			}
			cleanedChain = chainList.toArray(new X509Certificate[chainList.size()]);
		}

		return cleanedChain;
	}

	/**
	 * Function to extract Certificate from given certificate string
	 *
	 * @param certificateString
	 * @return the certificate
	 * @throws BaseException
	 */
	public static Certificate extractPublicKeyFromCertificate(final String certificateString) throws BaseException {

		Certificate certificate = null;

		if (certificateString == null || certificateString.isEmpty()) {
			throw new BaseException("Certificate not present", ErrorCode.FILE_NOT_FOUND);
		}

		try {
			certificate = PemUtils.certificateFromPem(certificateString);
		} catch (final GeneralCryptoLibException e) {
			LogHelper.log(LogAction.APP, e.getMessage(), ErrorCode.UNEXPECTED_ERROR, LogSeverity.ERROR);
			throw new BaseException("Unable to get certificate from String. Cause: " + e.getLocalizedMessage(), ErrorCode.GENERAL_ERROR, e);
		}

		return certificate;
	}

	/**
	 * This method returns a Certificate from a path.
	 *
	 * @param certificatePath
	 * @return the Certificate
	 * @throws BaseException
	 */
	public static Certificate getCertificateFromPath(final String certificatePath) throws BaseException {

		Certificate certificate = null;

		if (certificatePath == null || certificatePath.isEmpty()) {
			throw new BaseException("Path to certificate not found", ErrorCode.FILE_NOT_FOUND);
		}

		final byte[] encoded;
		try {
			encoded = Files.readAllBytes(Paths.get(certificatePath));
		} catch (final IOException e) {
			throw new BaseException("Error reading " + certificatePath + ". Cause: " + e.getLocalizedMessage(), ErrorCode.GENERAL_ERROR, e);
		}

		try {
			certificate = PemUtils.certificateFromPem(new String(encoded, StandardCharsets.UTF_8));
		} catch (final GeneralCryptoLibException e) {
			throw new BaseException("Error getting " + certificatePath + ". Cause: " + e.getLocalizedMessage(), ErrorCode.GENERAL_ERROR, e);
		}

		return certificate;
	}

	/**
	 * This method gets the top CA certificate from chain.
	 *
	 * @param chainCertificates
	 * @return the top CA certificate
	 * @throws ValidationException
	 */
	public static X509Certificate getTopCAFromChain(final List<X509Certificate> chainCertificates) throws ValidationException {

		X509Certificate caCertificate = null;

		if (chainCertificates != null && !chainCertificates.isEmpty()) {
			// The function gets the op CA of a provided certificate chain. The
			// top CA can be either the Root CA which is self-issued or the top
			// intermediate or subordinate CA which issuer certificate is not in
			// chain.

			final List<String> subjectDN = chainCertificates.stream().map(c -> c.getSubjectDN().getName()).collect(Collectors.toList());
			for (final X509Certificate cert : chainCertificates) {
				if (cert != null && cert.getIssuerDN() != null && cert.getIssuerDN().getName() != null && !cert.getIssuerDN().getName().isEmpty() && (
						!subjectDN.contains(cert.getIssuerDN().getName()) || cert.getIssuerDN().getName().equals(cert.getSubjectDN().getName()))) {
					caCertificate = cert;
				}
			}

			if (caCertificate == null) {
				throw new ValidationException("Invalid chain", ErrorCode.CONTENT_NOT_VALID);
			}
		}

		return caCertificate;
	}

	/**
	 * This method returns the top CA path of given chain.
	 *
	 * @param chainPath
	 * @return caPath
	 * @throws BaseException
	 */
	public static String getPathOfTopCAFromChain(final List<String> chainPath) throws BaseException {

		String caPath = null;

		if (chainPath != null && !chainPath.isEmpty()) {
			final Map<X509Certificate, String> certificatePathMap = new HashMap<>();
			final List<X509Certificate> x509Certificates = chainPath.stream().map(c -> {
				try {
					final X509Certificate cert = (X509Certificate) getCertificateFromPath(c);
					certificatePathMap.put(cert, c);
					return cert;
				} catch (final BaseException e) {
					throw new RuntimeException(e);
				}
			}).collect(Collectors.toList());

			final X509Certificate topCa = getTopCAFromChain(x509Certificates);
			if (topCa != null) {
				caPath = certificatePathMap.get(topCa);
			}
		}

		return caPath;
	}

	/**
	 * This method remove the leaf certificate from chain. It returns the removed one.
	 *
	 * @param certChain
	 * @return lfCert
	 * @throws BaseException
	 */
	public static X509Certificate removeLeafCertificateFromChain(final List<X509Certificate> certChain) throws BaseException {

		X509Certificate lfCert = null;

		if (certChain != null && certChain.size() == 1) {

			lfCert = certChain.get(0);

		} else if (certChain != null && !certChain.isEmpty()) {

			final List<String> issuers = certChain.stream().map(c -> c.getIssuerDN().getName()).collect(Collectors.toList());

			final Iterator<X509Certificate> it = certChain.iterator();
			boolean alreadyRemoved = false;
			while (it.hasNext()) {
				final X509Certificate cert = it.next();
				if (cert.getSubjectDN() != null && cert.getSubjectDN().getName() != null && !issuers.contains(cert.getSubjectDN().getName())) {
					if (alreadyRemoved) {
						throw new BaseException("Found more than one client certificate in chain", ErrorCode.CONTENT_NOT_VALID);
					}
					lfCert = cert;
					it.remove();
					alreadyRemoved = true;
				}
			}

		}

		return lfCert;
	}
}
