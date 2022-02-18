/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.utils;

import java.security.KeyPair;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.cert.Certificate;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.api.stores.bean.KeyStoreType;
import ch.post.it.evoting.cryptolib.asymmetric.service.AsymmetricService;
import ch.post.it.evoting.cryptolib.certificates.bean.CertificateParameters;
import ch.post.it.evoting.cryptolib.certificates.bean.CredentialProperties;
import ch.post.it.evoting.cryptolib.certificates.cryptoapi.CryptoAPIX509Certificate;
import ch.post.it.evoting.cryptolib.certificates.factory.X509CertificateGenerator;
import ch.post.it.evoting.cryptolib.certificates.factory.builders.CertificateDataBuilder;
import ch.post.it.evoting.cryptolib.certificates.service.CertificatesService;
import ch.post.it.evoting.cryptolib.stores.service.StoresService;
import ch.post.it.evoting.domain.election.helpers.CertificatePropertiesConstants;

public class CryptoUtils {

	/**
	 * Non-public constructor
	 */
	private CryptoUtils() {
	}

	public static KeyPair generateKeyPairOfType(CertificateParameters.Type certificateType) {
		AsymmetricService asymmetricService = new AsymmetricService();

		switch (certificateType) {
		case SIGN:
			return asymmetricService.getKeyPairForSigning();
		case ENCRYPTION:
			return asymmetricService.getKeyPairForEncryption();
		default:
			throw new IllegalStateException("The provided certificate type is invalid");
		}
	}

	public static X509CertificateGenerator createCertificateGenerator() {
		CertificatesService certificatesService = new CertificatesService();

		CertificateDataBuilder certificateDataBuilder = new CertificateDataBuilder();

		return new X509CertificateGenerator(certificatesService, certificateDataBuilder);
	}

	public static KeyStore createP12AndAddKey(final KeyPair keyPair, final CredentialProperties credentialProperties,
			final CryptoAPIX509Certificate serviceCert, final String subjectName, final char[] password, Certificate[] certificateChain) {

		KeyStore keyStore = createEmptyKeystore();

		addToKeystore(keyStore, keyPair, credentialProperties, serviceCert, subjectName, password, certificateChain);

		return keyStore;
	}

	public static KeyStore createEmptyKeystore() {

		StoresService storesService = new StoresService();

		KeyStore keyStore;
		try {
			keyStore = storesService.createKeyStore(KeyStoreType.PKCS12);
		} catch (GeneralCryptoLibException e) {
			throw new IllegalStateException("An error occurred while creating a p12", e);
		}

		return keyStore;
	}

	public static void addToKeystore(KeyStore keyStore, final KeyPair keyPair, final CredentialProperties credentialProperties,
			final CryptoAPIX509Certificate serviceCert, final String subjectName, final char[] password, Certificate[] parentCertificateChain) {

		final Certificate[] certificateChainIncludingNewLeaf = new Certificate[parentCertificateChain.length + 1];

		certificateChainIncludingNewLeaf[0] = serviceCert.getCertificate();
		for (int i = 0; i < parentCertificateChain.length; i++) {
			certificateChainIncludingNewLeaf[i + 1] = parentCertificateChain[i];
		}

		try {
			keyStore.setKeyEntry(credentialProperties.getAlias().get(CertificatePropertiesConstants.PRIVATE_KEY_ALIAS), keyPair.getPrivate(),
					password, certificateChainIncludingNewLeaf);
		} catch (KeyStoreException e) {
			throw new IllegalStateException("An error occurred while adding a key to the p12 of " + subjectName, e);
		}
	}
}
