/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.io;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;

import ch.post.it.evoting.config.commons.exception.CredentialPropertiesProviderException;
import ch.post.it.evoting.cryptolib.certificates.bean.CertificateParameters;
import ch.post.it.evoting.cryptolib.certificates.bean.CredentialProperties;
import ch.post.it.evoting.sdm.utils.ConfigObjectMapper;

public class CredentialPropertiesProvider {
	private static final String KEYS_CONFIG_FILENAME = "keys_config.json";

	private final ConfigurationInput configurationInput;

	public CredentialPropertiesProvider() {
		URL url = this.getClass().getResource("/" + KEYS_CONFIG_FILENAME);

		ConfigObjectMapper configObjectMapper = new ConfigObjectMapper();
		try {
			configurationInput = configObjectMapper.fromJSONFileToJava(new File(url.toURI()), ConfigurationInput.class);
		} catch (IOException | URISyntaxException e) {
			throw new CredentialPropertiesProviderException("An error occurred while reading the internal configuration file", e);
		}
	}

	public CredentialProperties getPlatformRootCredentialPropertiesFromClassPath() {
		return configurationInput.getPlatformRootCA();
	}

	public CredentialProperties getTenantCredentialPropertiesFromClassPath() {
		return configurationInput.getTenantCA();
	}

	public CredentialProperties getSystemCredentialPropertiesFromClassPath(CertificateParameters.Type type) {
		CredentialProperties properties;

		switch (type) {
		case ENCRYPTION:
			properties = configurationInput.getSystemServicesEncryptionCert();
			break;
		case SIGN:
			properties = configurationInput.getSystemServicesSigningCert();
			break;
		default:
			throw new IllegalArgumentException("No system credential properties for type " + type.name());
		}

		return properties;
	}

	public CredentialProperties getControlComponentNodePropertiesFromClassPath() {
		return configurationInput.getControlComponentNodeCA();
	}

}
