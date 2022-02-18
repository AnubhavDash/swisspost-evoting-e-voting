/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils;

import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.List;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.certificates.bean.X509CertificateType;
import ch.post.it.evoting.cryptolib.certificates.bean.X509DistinguishedName;
import ch.post.it.evoting.cryptolib.certificates.factory.CryptoX509Certificate;
import ch.post.it.evoting.cryptolib.certificates.utils.X509CertificateChainValidator;

public class ChainValidator {

	private ChainValidator() {
		// Intentionally left blank.
	}

	public static void validateChain(
			final Certificate trustedCertificate, final Certificate[] chain, final Certificate subjectCertificate, final X509CertificateType type)
			throws GeneralCryptoLibException {
		// Trusted certificate
		// Get X509 certificate
		final X509Certificate rootCA = (X509Certificate) trustedCertificate;

		// Get X509 certificate
		final X509Certificate signerCertificate = (X509Certificate) subjectCertificate;
		final X509DistinguishedName subjectDnTenantCA = getDistinguishName(signerCertificate);

		X509Certificate[] certificateChain = {};
		X509DistinguishedName[] subjectDns = {};

		if (chain.length > 0) {
			// Root vs Root chain validation
			certificateChain = new X509Certificate[chain.length];
			subjectDns = new X509DistinguishedName[chain.length];

			for (int i = 0; i < chain.length; i++) {
				certificateChain[i] = (X509Certificate) chain[i];
				subjectDns[i] = getDistinguishName(certificateChain[i]);
			}
		}

		// Validate chain
		validateCert(signerCertificate, subjectDnTenantCA, type, certificateChain, subjectDns, rootCA);
	}

	public static void validateChain(final Certificate rootCertificate, final Certificate subjectCertificate, final X509CertificateType type)
			throws GeneralCryptoLibException {
		final Certificate[] nullChain = new Certificate[] {};
		validateChain(rootCertificate, nullChain, subjectCertificate, type);
	}

	private static X509DistinguishedName getDistinguishName(final X509Certificate x509Cert) throws GeneralCryptoLibException {
		final CryptoX509Certificate wrappedCertificate = new CryptoX509Certificate(x509Cert);
		return wrappedCertificate.getSubjectDn();
	}

	private static void validateCert(final X509Certificate certLeaf, final X509DistinguishedName subjectDnsLeaf, final X509CertificateType certType,
			final X509Certificate[] certChain, final X509DistinguishedName[] subjectDns, final X509Certificate certTrusted) throws GeneralCryptoLibException {
		final X509CertificateChainValidator certificateChainValidator = createCertificateChainValidator(certLeaf, subjectDnsLeaf, certType, certChain,
				subjectDns, certTrusted);
		final List<String> failedValidations = certificateChainValidator.validate();
		if (!(failedValidations == null || failedValidations.isEmpty())) {
			throw new GeneralCryptoLibException("Failed validation of chain:\n" + String.join("\n", failedValidations));
		}
	}

	private static X509CertificateChainValidator createCertificateChainValidator(final X509Certificate certLeaf, final X509DistinguishedName subjectDnsLeaf,
			final X509CertificateType certType, final X509Certificate[] certChain, final X509DistinguishedName[] subjectDns, final X509Certificate certTrusted)
			throws GeneralCryptoLibException {

		return new X509CertificateChainValidator(certLeaf, certType, subjectDnsLeaf, certChain, subjectDns, certTrusted);
	}
}
