/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.utils.signature;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import java.util.stream.Collectors;

import ch.post.it.evoting.cryptolib.api.exceptions.CryptoLibException;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.api.stores.bean.KeyStoreType;
import ch.post.it.evoting.cryptolib.stores.service.StoresService;

public class FileSignerCertificateHolder {

	private final KeyStore signerKeyStore;

	private final String keyStoreAlias;

	public FileSignerCertificateHolder(final String signerP12Path, final char[] password) throws IOException {
		try {
			// Load keyStore
			final StoresService storesService = new StoresService();
			signerKeyStore = storesService.loadKeyStore(KeyStoreType.PKCS12, new FileInputStream(signerP12Path), password);

			// Get keyStore alias
			final Enumeration<String> keyAliases = signerKeyStore.aliases();
			keyStoreAlias = keyAliases.nextElement(); // NoSuchElement exception is thrown if there is no alias in the KeyStore
			if (keyAliases.hasMoreElements()) {
				throw new IllegalArgumentException("There should be exactly one private key in the keystore");
			}

		} catch (final GeneralCryptoLibException e) {
			throw new CryptoLibException("Error, cannot load the KeyStore from StoresService()");
		} catch (final KeyStoreException e) {
			throw new IllegalStateException("Error getting keyStore aliases", e);
		}

	}

	public X509Certificate getUserCertificate() {
		try {
			return (X509Certificate) signerKeyStore.getCertificate(keyStoreAlias);
		} catch (final KeyStoreException e) {
			throw new IllegalStateException("Error getting certificate", e);
		}
	}

	public PrivateKey getUserPrivateKey(final char[] password) {
		try {
			return (PrivateKey) signerKeyStore.getKey(keyStoreAlias, password);
		} catch (final KeyStoreException e) {
			throw new IllegalStateException("Error, the keystore has not been initialized", e);
		} catch (final NoSuchAlgorithmException e) {
			throw new IllegalStateException("Error, the algorithm for recovering the key cannot be found", e);
		} catch (final UnrecoverableKeyException e) {
			throw new IllegalStateException("Error, the key cannot be recovered", e);
		}
	}

	public List<X509Certificate> getUserCertificateChain() {
		try {
			final List<Certificate> certificateChain = Arrays.asList(signerKeyStore.getCertificateChain(keyStoreAlias));
			return certificateChain.stream().map(certificate -> (X509Certificate) certificate).collect(Collectors.toList());
		} catch (final KeyStoreException e) {
			throw new IllegalStateException("Error getting certificate chain", e);
		}
	}

}
