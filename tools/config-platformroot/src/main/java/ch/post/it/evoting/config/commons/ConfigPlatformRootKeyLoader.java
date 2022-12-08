/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commons;

import java.security.PrivateKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.config.commons.exception.ConfigPlatformRootException;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.KeystorePasswords;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.KeystoreReader;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.KeystoreReaderFactory;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.NodeIdentifier;

public class ConfigPlatformRootKeyLoader {

	private static final Logger LOGGER = LoggerFactory.getLogger(ConfigPlatformRootKeyLoader.class);

	private static final NodeIdentifier THIS_NODE = NodeIdentifier.CONFIG_PLATFORM_ROOT;

	private final KeystoreReader keystoreReader;

	private ConfigPlatformRootKeyLoader() {
		keystoreReader = new KeystoreReaderFactory().getInstance();
	}

	public static ConfigPlatformRootKeyLoader getInstance() {
		return new ConfigPlatformRootKeyLoader();
	}

	public PrivateKey getPrivateKeyFromKeystore(final String password) throws ConfigPlatformRootException {
		LOGGER.info("Trying to get Private key from proper keystore to sign requests...");
		return this.keystoreReader.readSigningPrivateKey(THIS_NODE, password);
	}

	public PrivateKey getPrivateKeyFromKeystore(final KeystorePasswords passwords) throws ConfigPlatformRootException {
		LOGGER.info("Trying to get Private key from proper keystore to sign requests...");
		return this.keystoreReader.readSigningPrivateKey(THIS_NODE, passwords);
	}

}
