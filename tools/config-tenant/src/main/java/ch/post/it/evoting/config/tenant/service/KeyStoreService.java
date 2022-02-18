/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.tenant.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.config.tenant.exception.KeyStoreServiceException;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.certificates.bean.CredentialProperties;
import ch.post.it.evoting.cryptolib.certificates.cryptoapi.CryptoAPIX509Certificate;
import ch.post.it.evoting.cryptolib.certificates.utils.PemUtils;
import ch.post.it.evoting.cryptolib.extendedkeystore.cryptoapi.CryptoAPIExtendedKeyStore;
import ch.post.it.evoting.cryptolib.extendedkeystore.factory.CryptoExtendedKeyStoreWithPBKDF;
import ch.post.it.evoting.cryptolib.extendedkeystore.service.ExtendedKeyStoreService;
import ch.post.it.evoting.domain.election.helpers.CertificatePropertiesConstants;

@Service
public class KeyStoreService {

	/**
	 * creates a keystore Object
	 *
	 * @param keyPairForSigning    - key pair generated for the keystore creation
	 * @param credentialProperties - properties with the credentials
	 * @param certificate          - certificate to be included in the keystore
	 * @param password
	 * @return
	 */
	public CryptoAPIExtendedKeyStore createTenantKeyStore(final KeyPair keyPairForSigning, final CredentialProperties credentialProperties,
			final CryptoAPIX509Certificate certificate, final char[] password) {

		CryptoExtendedKeyStoreWithPBKDF tenantRootKeystore;
		try {
			final ExtendedKeyStoreService storesService = new ExtendedKeyStoreService();
			final CryptoExtendedKeyStoreWithPBKDF keyStore = (CryptoExtendedKeyStoreWithPBKDF) storesService.createKeyStore();
			tenantRootKeystore = setPrivateKeyToKeystore(keyStore,
					credentialProperties.getAlias().get(CertificatePropertiesConstants.PRIVATE_KEY_ALIAS), keyPairForSigning.getPrivate(), password,
					certificate);
		} catch (GeneralCryptoLibException e) {
			throw new KeyStoreServiceException("An error occurred creating the tenant keystore", e);
		}

		return tenantRootKeystore;
	}

	/**
	 * Set the private key to the keystore
	 *
	 * @param keystore
	 * @param alias
	 * @param privateKey
	 * @param keyStorePassword
	 * @param certs
	 * @return
	 * @throws GeneralCryptoLibException
	 */
	public CryptoExtendedKeyStoreWithPBKDF setPrivateKeyToKeystore(final CryptoExtendedKeyStoreWithPBKDF keystore, final String alias,
			final PrivateKey privateKey, final char[] keyStorePassword, final CryptoAPIX509Certificate... certs) throws GeneralCryptoLibException {

		final Certificate[] chain = new Certificate[certs.length];

		for (int i = 0; i < certs.length; i++) {
			chain[i] = PemUtils.certificateFromPem(new String(certs[i].getPemEncoded(), StandardCharsets.UTF_8));
		}

		keystore.setPrivateKeyEntry(alias, privateKey, keyStorePassword, chain);

		return keystore;
	}

	public void saveKeyStore(final CryptoAPIExtendedKeyStore keyStore, final Path path, final char[] keyStorePassword) {

		try (final OutputStream out = Files.newOutputStream(path)) {
			keyStore.store(out, keyStorePassword);
		} catch (IOException | GeneralCryptoLibException e) {
			throw new KeyStoreServiceException("An error occurred persisting the keystore.", e);
		}
	}

	/**
	 * Updates the keystore with a chain of certificates
	 *
	 * @param password     - password to open the keystore
	 * @param keystorePath - path to the keystore
	 * @param properties   - configuration properties
	 * @param certificates - chain of certificates
	 * @return
	 */
	public CryptoExtendedKeyStoreWithPBKDF updateKeyStore(char[] password, Path keystorePath, CredentialProperties properties,
			Certificate[] certificates) {

		CryptoExtendedKeyStoreWithPBKDF result;
		KeyStore.PasswordProtection passwordProtection = new KeyStore.PasswordProtection(password);
		CryptoAPIExtendedKeyStore cryptoExtendedKeyStore;

		try (InputStream keystoreInputStream = Files.newInputStream(keystorePath)) {
			final ExtendedKeyStoreService extendedKeyStoreService = new ExtendedKeyStoreService();
			cryptoExtendedKeyStore = extendedKeyStoreService.loadKeyStore(keystoreInputStream, passwordProtection);

			result = (CryptoExtendedKeyStoreWithPBKDF) extendedKeyStoreService.createKeyStore();
			String alias = properties.getAlias().get(CertificatePropertiesConstants.PRIVATE_KEY_ALIAS);

			PrivateKey privateKey = cryptoExtendedKeyStore.getPrivateKeyEntry(alias, passwordProtection.getPassword());

			result.setPrivateKeyEntry(alias, privateKey, passwordProtection.getPassword(), certificates);
		} catch (IOException | GeneralCryptoLibException e) {
			throw new KeyStoreServiceException("An error occurred updating the keystore", e);
		}

		return result;

	}

	public CryptoAPIExtendedKeyStore loadKeyStore(final Path keystorePath, final char[] password) {
		KeyStore.PasswordProtection passwordProtection = new KeyStore.PasswordProtection(password);
		CryptoAPIExtendedKeyStore cryptoExtendedKeyStore;
		try (InputStream keystoreInputStream = Files.newInputStream(keystorePath)) {
			ExtendedKeyStoreService extendedKeyStoreService = new ExtendedKeyStoreService();
			cryptoExtendedKeyStore = extendedKeyStoreService.loadKeyStore(keystoreInputStream, passwordProtection);
		} catch (GeneralCryptoLibException | IOException e) {
			throw new KeyStoreServiceException("The given keystore cannot be opened with the given password", e);
		}
		return cryptoExtendedKeyStore;
	}

}
