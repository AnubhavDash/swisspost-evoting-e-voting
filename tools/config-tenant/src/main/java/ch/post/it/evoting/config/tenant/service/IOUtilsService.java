/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.tenant.service;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.config.tenant.ConfigurationInput;
import ch.post.it.evoting.config.tenant.exception.IOUtilsServiceException;
import ch.post.it.evoting.cryptolib.certificates.bean.CredentialProperties;
import ch.post.it.evoting.sdm.utils.ConfigObjectMapper;

@Service
public class IOUtilsService {
	private static final String KEYS_CONFIG_FILENAME = "keys_config.json";

	public CredentialProperties getCredentialProperties() {
		URL url = this.getClass().getResource("/" + KEYS_CONFIG_FILENAME);

		ConfigObjectMapper configObjectMapper = new ConfigObjectMapper();
		ConfigurationInput configurationInput;
		try {
			configurationInput = configObjectMapper.fromJSONFileToJava(new File(url.toURI()), ConfigurationInput.class);
		} catch (IOException | URISyntaxException e) {
			throw new IOUtilsServiceException("Error reading the keys_config.json file", e);
		}

		return configurationInput.getTenantRootCA();
	}

	public void createOutputDirectory(final Path outputPath) {
		try {
			Files.createDirectories(outputPath);
		} catch (IOException e) {
			throw new IOUtilsServiceException("Error generating the outputDirectoy", e);
		}
	}

}
