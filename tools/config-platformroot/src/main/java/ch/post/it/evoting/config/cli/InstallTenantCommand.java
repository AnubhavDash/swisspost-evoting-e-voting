/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.PrivateKey;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.config.commons.ConfigPlatformRootKeyLoader;
import ch.post.it.evoting.config.commons.exception.ConfigPlatformRootException;
import ch.post.it.evoting.config.commons.exception.InstallTenantCommandException;
import ch.post.it.evoting.config.install.InstallTenantClient;
import ch.post.it.evoting.config.utils.FileUtils;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.api.primitives.PrimitivesServiceAPI;
import ch.post.it.evoting.cryptolib.api.securerandom.CryptoAPIRandomString;
import ch.post.it.evoting.cryptolib.primitives.service.PrimitivesService;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.NodeIdentifier;
import ch.post.it.evoting.domain.election.model.tenant.TenantInstallationData;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RestClientConnectionManager;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitConsumer;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitException;

import okhttp3.ResponseBody;
import retrofit2.Retrofit;

public class InstallTenantCommand implements Command {

	private static final int TRACKING_ID_LENGTH = 16;

	private static final Logger LOGGER = LoggerFactory.getLogger(InstallTenantCommand.class);

	private static final NodeIdentifier THIS_NODE = NodeIdentifier.CONFIG_PLATFORM_ROOT;

	private static final String PATH_OF_PLATFORM_INSTALLATION_PROPERTIES_FILE = "tenantInstallation.properties";

	private static String getTenantCertAsPem(final Path path) throws IOException {

		try (FileInputStream fisTargetFile = new FileInputStream(path.toFile())) {
			return IOUtils.toString(fisTargetFile, StandardCharsets.UTF_8);
		}
	}

	private static String getFileBase64(final String systemKeystoresFolder, final String fileEnding) {

		File systemKeystoresFolderAsFile = new File(systemKeystoresFolder);
		File[] allFilesInSystemKeystoresFolder = systemKeystoresFolderAsFile.listFiles();

		for (File fileInSystemKeystoresFolder : allFilesInSystemKeystoresFolder) {

			if (fileInSystemKeystoresFolder.getName().contains(fileEnding)) {

				LOGGER.info("Found file: {}", fileInSystemKeystoresFolder);

				Path keystorePath = fileInSystemKeystoresFolder.toPath();

				String keystoreBase64;
				try {
					keystoreBase64 = FileUtils.getFileBytesAsBase64(keystorePath);
				} catch (IOException e) {
					throw new InstallTenantCommandException("Error while trying to obtain a system keystore for the service", e);
				}

				return keystoreBase64;
			}
		}

		LOGGER.info("Error - failed to find system keystore. Throwing exception");
		throw new InstallTenantCommandException("Error while trying to obtain a system keystore");
	}

	private static Properties getProperties(String path) {
		final Properties props = new Properties();
		try (InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(path)) {
			props.load(input);
		} catch (IOException e) {
			throw new InstallTenantCommandException("An error occurred while loading the platform installation properties", e);
		}
		return props;
	}

	private static InstallTenantClient createClient(final String serviceName, final PrivateKey requestSigningKey) {

		final Properties props = getProperties(PATH_OF_PLATFORM_INSTALLATION_PROPERTIES_FILE);

		final String propertykey = serviceName + "_URL";
		final String contextSpecificURL = props.getProperty(propertykey);

		LOGGER.info("Sending tenant installation data to endpoint: {}", contextSpecificURL);

		Retrofit client = RestClientConnectionManager.getInstance()
				.getRestClientWithInterceptorAndJacksonConverter(contextSpecificURL, requestSigningKey, THIS_NODE);

		return client.create(InstallTenantClient.class);

	}

	/**
	 * @see Command#execute(java.util.Map)
	 */
	@Override
	public void execute(final Map<String, String> params2values) {

		LOGGER.info("Starting the tenant installation process");

		final String tenantID = params2values.get(ActionParams.TENANT_ID.getName());
		final String tenantCertPath = params2values.get(ActionParams.TENANT_CERT_PATH.getName());
		final String systemKeystoresFolder = params2values.get(ActionParams.SYSTEM_KEYSTORES_FOLDER.getName());
		final String password = params2values.get(ActionParams.PASSWORD.getName());

		LOGGER.info("tenantID: {}", tenantID);
		LOGGER.info("tenantCertPath: {}", tenantCertPath);
		LOGGER.info("systemKeystoresFolder: {}", systemKeystoresFolder);

		Path pathTenantCert = Paths.get(tenantCertPath).toAbsolutePath();
		LOGGER.info("Path of tenant certificate: {}", pathTenantCert);

		String tenantCertAsPem;
		try {
			tenantCertAsPem = getTenantCertAsPem(pathTenantCert);
		} catch (IOException e) {
			throw new InstallTenantCommandException("Error while trying to obtain the tenant certificate in PEM format", e);
		}
		ConfigPlatformRootKeyLoader configPlatformRootKeyLoader = ConfigPlatformRootKeyLoader.getInstance();

		PrivateKey privateKey;
		try {
			privateKey = configPlatformRootKeyLoader.getPrivateKeyFromKeystore(password);
		} catch (ConfigPlatformRootException e) {
			throw new InstallTenantCommandException("Error while trying to obtain the authentication key for configuring the installation", e);
		}
		if (installTenantOnAllContexts(tenantID, tenantCertAsPem, systemKeystoresFolder, privateKey)) {
			LOGGER.info("Overall install tenant result: SUCCESS");
		} else {
			LOGGER.error("Overall install tenant result: FAILED");
			LOGGER.error("Troubleshooting tips:");
			LOGGER.error("Is the server running?");
			LOGGER.error("Does the relevant properties file have the correct values? (such as port number)");
			LOGGER.error("Could the data already exist in the database?");
		}
	}

	private boolean installTenantOnAllContexts(final String tenantID, final String tenantCertAsPem, final String systemKeystoresFolder,
			final PrivateKey requestSigningKey) {

		LOGGER.info("Beginning process of installing tenant to all the services");

		boolean result = true;

		// install tenant on AU
		boolean thisResult = sendKeystoreToService(tenantID, systemKeystoresFolder, "AU", requestSigningKey);
		if (thisResult) {
			LOGGER.info("Uploaded tenant {} to service AU", tenantID);
		} else {
			LOGGER.error("Failed to upload tenant {} to service AU", tenantID);
		}
		result = result && thisResult;

		// install tenant on EI
		thisResult = sendKeystoreToService(tenantID, systemKeystoresFolder, "EI", requestSigningKey);
		if (thisResult) {
			LOGGER.info("Uploaded tenant {} to service EI", tenantID);
		} else {
			LOGGER.error("Failed to upload tenant {} to service EI", tenantID);
		}
		result = result && thisResult;

		// install tenant on VV
		thisResult = sendKeystoreToService(tenantID, systemKeystoresFolder, "VV", requestSigningKey);
		if (thisResult) {
			LOGGER.info("Uploaded tenant {} to service VV", tenantID);
		} else {
			LOGGER.error("Failed to upload tenant {} to service VV", tenantID);
		}
		result = result && thisResult;

		// install tenant on CR
		thisResult = sendCertificateToCertificateRegistry(tenantID, tenantCertAsPem, requestSigningKey);
		if (thisResult) {
			LOGGER.info("Uploaded tenant {} to service CR", tenantID);
		} else {
			LOGGER.error("Failed to upload tenant {} to service CR", tenantID);
		}
		result = result && thisResult;

		return result;
	}

	private boolean sendKeystoreToService(final String tenantID, final String systemKeystoresFolder, final String service,
			final PrivateKey requestSigningKey) {
		try {

			// Note: this method assumes that a file will exist in specified
			// systems keystores folder that matches the
			// pattern: "<tenant_name>_<service>.sks"
			TenantInstallationData tenantInstallationData = new TenantInstallationData();
			String fileEnding = "_" + service + ".sks";
			String keystoreBase64 = getFileBase64(systemKeystoresFolder, fileEnding);
			tenantInstallationData.setEncodedData(keystoreBase64);
			InstallTenantClient client = createClient(service, requestSigningKey);
			LOGGER.info("Sending data for tenantID: {}, to service: {}", tenantID, service);
			String trackingId = generateTrackingId();
			if ("cr".equalsIgnoreCase(service)) {
				try (ResponseBody responseBody = RetrofitConsumer
						.processResponse(client.postToCrContext(trackingId, tenantID, tenantInstallationData))) {
					// This block is intentionally left blank for the use of Closeable
				}
			} else {
				try (ResponseBody responseBody = RetrofitConsumer
						.processResponse(client.postToContext(trackingId, tenantID, tenantInstallationData))) {
					// This block is intentionally left blank for the use of Closeable
				}
			}
		} catch (RetrofitException e) {
			// in case of connection error (invalid host, etc..)
			if (e.getErrorBody() != null && e.getErrorBody().contentLength() == 0) {
				LOGGER.error("Network failure sending data to service.", e);
			} else {
				switch (e.getHttpCode()) {
				case 409:
					LOGGER.error("The keystore already existed in the repository.", e);
					break;
				default:
					LOGGER.error("An error occurred trying to upload the keystore.", e);
					break;
				}

			}
			return false;

		} catch (GeneralCryptoLibException e) {
			LOGGER.error("Failed to generate TrackingId", e);
			return false;
		}
		return true;
	}

	private boolean sendCertificateToCertificateRegistry(final String tenantID, final String tenantCertAsPem, final PrivateKey requestSigningKey) {

		try {
			TenantInstallationData tenantInstallationData = new TenantInstallationData();
			tenantInstallationData.setEncodedData(tenantCertAsPem);
			InstallTenantClient clientCR = createClient("CR", requestSigningKey);
			LOGGER.info("Sending data for tenantID: {}, to service: CR", tenantID);
			String trackingId = generateTrackingId();

			try (ResponseBody responseBody = RetrofitConsumer
					.processResponse(clientCR.postToCrContext(trackingId, tenantID, tenantInstallationData))) {
				// This block is intentionally left blank for the use of Closeable
			}

		} catch (RetrofitException e) {
			// in case of connection error (invalid host, etc..)
			if (e.getErrorBody() != null && e.getErrorBody().contentLength() == 0) {
				LOGGER.error("Network failure sending data to service.", e);
			} else {
				switch (e.getHttpCode()) {
				case 404:
					LOGGER.error("The parent certificate does not exist in the repository", e);
					break;
				case 412:
					try {
						LOGGER.error("Error validating the certificate {}", IOUtils.toString(e.getErrorBody().byteStream(), StandardCharsets.UTF_8));
					} catch (IOException ioE) {
						LOGGER.error("Error validating the certificate ", ioE);
					}
					break;
				case 409:
					LOGGER.error("The certificate already existed in the repository", e);
					break;
				default:
					LOGGER.error("An error occurred trying to upload the certificate", e);
					break;

				}
			}
			return false;

		} catch (GeneralCryptoLibException e) {
			LOGGER.error("Failed to generate TrackingId", e);
			return false;
		}
		return true;
	}

	private String generateTrackingId() throws GeneralCryptoLibException {
		PrimitivesServiceAPI primitivesService = new PrimitivesService();
		CryptoAPIRandomString randomString = primitivesService.get32CharAlphabetCryptoRandomString();
		return randomString.nextRandom(TRACKING_ID_LENGTH);
	}
}
