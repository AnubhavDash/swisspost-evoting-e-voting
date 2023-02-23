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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.config.commons.ConfigPlatformRootKeyLoader;
import ch.post.it.evoting.config.commons.exception.ConfigPlatformRootException;
import ch.post.it.evoting.config.commons.exception.InstallTenantPerServiceCommandException;
import ch.post.it.evoting.config.install.InstallTenantClient;
import ch.post.it.evoting.config.io.ServiceNamesInput;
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

/**
 * Tenant Installation command that will allow to install a tenant regarding the provided list of parameters. The former implementation directly
 * performed the tenant activation using a hardcoded set of services.
 */
public class InstallTenantPerServiceCommand implements Command {
	private static final Logger LOGGER = LoggerFactory.getLogger(InstallTenantPerServiceCommand.class);

	private static final int TRACKING_ID_LENGTH = 16;
	private static final NodeIdentifier THIS_NODE = NodeIdentifier.CONFIG_PLATFORM_ROOT;
	private static final String PATH_OF_TENANT_INSTALLATION_PROPERTIES_FILE = "tenantInstallationPerService.properties";
	private static final String CERTIFICATE_REGISTRY = "CR";
	private static final String CONTEXT_URL = "CONTEXT_URL";
	private static final ObjectMapper objectMapper = new ObjectMapper();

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
					throw new InstallTenantPerServiceCommandException("Error while trying to obtain a system keystore for the service", e);
				}

				return keystoreBase64;
			}
		}

		LOGGER.info("Error - failed to find system keystore. Throwing exception");
		throw new InstallTenantPerServiceCommandException("Error while trying to obtain a system keystore");
	}

	private static Properties getProperties(String path) {
		final Properties props = new Properties();
		try (InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(path)) {
			props.load(input);
		} catch (IOException e) {
			throw new InstallTenantPerServiceCommandException("An error occurred while loading the platform installation properties", e);
		}
		return props;
	}

	private static ServiceNamesInput getServicesNameFromJson(final Path pathToJson) {

		ServiceNamesInput serviceNamesInput;
		try {
			serviceNamesInput = objectMapper.readValue(pathToJson.toFile(), ServiceNamesInput.class);
		} catch (IOException e) {
			throw new InstallTenantPerServiceCommandException("An error occurred while loading the services file", e);
		}

		return serviceNamesInput;
	}

	private static TenantInstallationData buildTenantInstallation(final String tenantCertAsPem, final String serviceName,
			final String systemKeystoresFolder) {
		TenantInstallationData tenantInstallationData = new TenantInstallationData();

		if (serviceName.equals(CERTIFICATE_REGISTRY)) {
			tenantInstallationData.setEncodedData(tenantCertAsPem);
		} else {
			String fileEnding = "_" + serviceName + ".sks";
			String keystoreBase64 = getFileBase64(systemKeystoresFolder, fileEnding);
			tenantInstallationData.setEncodedData(keystoreBase64);
		}
		return tenantInstallationData;
	}

	private static InstallTenantClient createClient(final String serviceName, final PrivateKey requestSigningKey) {

		final Properties props = getProperties(PATH_OF_TENANT_INSTALLATION_PROPERTIES_FILE);

		String contextSpecificURL = props.getProperty(CONTEXT_URL).replace("XX", serviceName).toLowerCase(Locale.ENGLISH);

		LOGGER.info("Sending tenant installation data to endpoint: {}", contextSpecificURL);

		Retrofit client = RestClientConnectionManager.getInstance()
				.getRestClientWithInterceptorAndJacksonConverter(contextSpecificURL, requestSigningKey, THIS_NODE);

		return client.create(InstallTenantClient.class);

	}

	/**
	 * Retrieve data from files, and then attempt to send that data to the appropriate endpoints.
	 * <p>
	 * This method obtains a list of services from a configuration file. Each of these services should have an endpoint for receiving incoming tenant
	 * installation data.
	 * <p>
	 * For each of the services defined in the services configuration file, this method attempts to read the tenant installation data needed by that
	 * service and it constructs the URL of the service endpoint, based on a URL from a properties file, and from the service name.
	 *
	 * @see Command#execute(java.util.Map)
	 */
	@Override
	public void execute(final Map<String, String> params2values) {

		LOGGER.info("Starting the tenant installation process");

		final String tenantID = params2values.get(ActionParams.TENANT_ID.getName());
		final String tenantCertPath = params2values.get(ActionParams.TENANT_CERT_PATH.getName());
		final String systemKeystoresFolder = params2values.get(ActionParams.SYSTEM_KEYSTORES_FOLDER.getName());
		final String password = params2values.get(ActionParams.PASSWORD.getName());
		final String servicesNamesPath = params2values.get(ActionParams.SERVICES_NAMES_PATH.getName());

		LOGGER.info("tenantID: {}", tenantID);
		LOGGER.info("tenantCertPath: {}", tenantCertPath);
		LOGGER.info("systemKeystoresFolder: {}", systemKeystoresFolder);

		Path pathTenantCert = Paths.get(tenantCertPath).toAbsolutePath();
		LOGGER.info("Path of tenant certificate: {}", pathTenantCert);

		String tenantCertAsPem;
		try {
			tenantCertAsPem = getTenantCertAsPem(pathTenantCert);
		} catch (IOException e) {
			throw new InstallTenantPerServiceCommandException("Error while trying to obtain the tenant certificate in PEM format", e);
		}

		final Path servicesPropertiesPath;
		try {
			servicesPropertiesPath = Paths.get(Paths.get(servicesNamesPath).toFile().getCanonicalPath());
		} catch (IOException e) {
			throw new InstallTenantPerServiceCommandException("Error while trying to obtain path of services properties file", e);
		}

		ConfigPlatformRootKeyLoader configPlatformRootKeyLoader = ConfigPlatformRootKeyLoader.getInstance();

		PrivateKey privateKey;
		try {
			privateKey = configPlatformRootKeyLoader.getPrivateKeyFromKeystore(password);
		} catch (ConfigPlatformRootException e) {
			throw new InstallTenantPerServiceCommandException("Error while trying to obtain the authentication key for configuring the installation",
					e);
		}

		ServiceNamesInput servicesInput = getServicesNameFromJson(servicesPropertiesPath);

		if (installTenantOnAllContexts(tenantID, tenantCertAsPem, systemKeystoresFolder, servicesInput.getServiceNames(), privateKey)) {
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
			final List<String> serviceNames, final PrivateKey requestSigningKey) {

		LOGGER.info("Beginning process of installing tenant to all the services");

		boolean result = true;

		for (String serviceName : serviceNames) {

			final TenantInstallationData tenantInstallationData = buildTenantInstallation(tenantCertAsPem, serviceName, systemKeystoresFolder);

			boolean thisResult = sendTenantInstallation(tenantID, tenantInstallationData, serviceName, requestSigningKey);

			if (thisResult) {
				LOGGER.info("Uploaded tenant {} to service {}", tenantID, serviceName);
			} else {
				LOGGER.error("Failed to upload tenant {} to service {}", tenantID, serviceName);
			}

			result = result && thisResult;
		}

		return result;

	}

	private boolean sendTenantInstallation(final String tenantID, final TenantInstallationData tenantInstallationData, final String serviceName,
			final PrivateKey requestSigningKey) {
		try {

			InstallTenantClient client = createClient(serviceName, requestSigningKey);

			String trackingId = generateTrackingId();

			LOGGER.info("Sending data for tenantID: {}, to service: {}", tenantID, serviceName);

			if (serviceName.equals(CERTIFICATE_REGISTRY)) {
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

				case 404:
					LOGGER.error("The parent certificate does not exist in the repository", e);
					break;
				case 412:
					LOGGER.error("Error validating the certificate {}", e.getErrorBody(), e);
					break;

				case 409:
					LOGGER.error("The certificate or keystore already existed in the repository", e);

					break;
				default:
					LOGGER.error("An error occurred trying to upload the certificate or keystore", e);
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
