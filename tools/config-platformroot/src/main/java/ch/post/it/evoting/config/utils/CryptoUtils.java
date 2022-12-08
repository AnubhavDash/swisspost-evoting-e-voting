/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.utils;

import java.security.KeyPair;

import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;
import ch.post.it.evoting.cryptolib.certificates.bean.CertificateParameters;
import ch.post.it.evoting.cryptolib.certificates.factory.X509CertificateGenerator;
import ch.post.it.evoting.cryptolib.certificates.factory.builders.CertificateDataBuilder;
import ch.post.it.evoting.cryptolib.certificates.service.CertificatesService;

public class CryptoUtils {

	/**
	 * Non-public constructor
	 */
	private CryptoUtils() {
	}

	public static KeyPair generateKeyPairOfType(CertificateParameters.Type certificateType) {
		AsymmetricService asymmetricService = new AsymmetricService();

		return switch (certificateType) {
			case SIGN -> asymmetricService.getKeyPairForSigning();
			case ENCRYPTION -> asymmetricService.getKeyPairForEncryption();
			default -> throw new IllegalStateException("The provided certificate type is invalid");
		};
	}

	public static X509CertificateGenerator createCertificateGenerator() {
		CertificatesService certificatesService = new CertificatesService();

		CertificateDataBuilder certificateDataBuilder = new CertificateDataBuilder();

		return new X509CertificateGenerator(certificatesService, certificateDataBuilder);
	}

}
