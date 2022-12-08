/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.config.commons.exception.InstallPlatformCommandException;
import ch.post.it.evoting.config.install.PlatformDataUploader;
import ch.post.it.evoting.config.io.ServicesInput;
import ch.post.it.evoting.domain.election.model.platform.PlatformInstallationData;

/**
 * Command that attempts to retrieve data from a number of files and then attempts to send that data
 * to endpoints.
 */
public class InstallPlatformCommand implements Command {

	private static final Logger LOGGER = LoggerFactory.getLogger(InstallPlatformCommand.class);

	private final ObjectMapper objectMapper = new ObjectMapper();

	/**
	 * Retrieve data from files, and then attempt to send that data to the appropriate endpoints.
	 * <p>
	 * This method obtains a list of services from a configuration file. Each of these services should
	 * have an endpoint for receiving incoming platform installation data.
	 * <p>
	 * For each of the services defined in the services configuration file, this method attempts to
	 * read the platform installation data needed by that service (platform root CA certificate) and
	 * it constructs the URL of the service endpoint, based on a URL from a properties file, and from
	 * the service name.
	 *
	 * @see Command#execute(java.util.Map)
	 */
	@Override
	public void execute(final Map<String, String> params2values) {

		LOGGER.info("Starting the platform installation process...");

		final String platformRootCaCertPath = params2values.get(ActionParams.PLATFORM_ROOT_CA_CERT_PATH.getName());
		final String platformRootCaIssuerCertPath = params2values.get(ActionParams.PLATFORM_ROOT_CA_ISSUER_CERT_PATH.getName());
		final String servicesNamesPath = params2values.get(ActionParams.SERVICES_NAMES_PATH.getName());
		final String password = params2values.get(ActionParams.PASSWORD.getName());

		final Path servicesPropertiesPath;
		try {
			servicesPropertiesPath = Paths.get(Paths.get(servicesNamesPath).toFile().getCanonicalPath());
		} catch (IOException e) {
			throw new InstallPlatformCommandException("Error while trying to obtain path of services properties file", e);
		}
		LOGGER.info("Path of services properties file: " + servicesPropertiesPath);

		Path pathPlatformRootCa = Paths.get(platformRootCaCertPath).toAbsolutePath();
		LOGGER.info("Path of platform root CA certificate: " + pathPlatformRootCa);
		String platformRootCaAsPem;
		try {
			platformRootCaAsPem = getPlatformRootCaAsPem(pathPlatformRootCa);
		} catch (IOException e) {
			throw new InstallPlatformCommandException("Error while trying to obtain the platform root CA in PEM format", e);
		}
		String platformRootIssuerCaPEM = null;
		if (platformRootCaIssuerCertPath != null && !platformRootCaIssuerCertPath.isEmpty()) {
			Path pathPlatformRootIssuerCa = Paths.get(platformRootCaIssuerCertPath).toAbsolutePath();
			LOGGER.info("Path of platform root issuer CA certificate: " + platformRootCaIssuerCertPath);
			try {
				platformRootIssuerCaPEM = getPlatformRootCaAsPem(pathPlatformRootIssuerCa);
			} catch (IOException e) {
				throw new InstallPlatformCommandException("Error while trying to obtain the platform root issuer CA in PEM format", e);
			}
		}
		ServicesInput servicesInput = getServicesNameFromJson(servicesPropertiesPath);

		if (installPlatformOnAllContexts(platformRootCaAsPem, platformRootIssuerCaPEM, servicesInput.getServiceNames(), password)) {
			LOGGER.info("Overall install platform result: SUCCESS");
		} else {
			LOGGER.error("Overall install platform result: FAILED");
			LOGGER.error("Troubleshooting tips:");
			LOGGER.error("Is the server running?");
			LOGGER.error("Does the relevant properties file have the correct values? (such as port number)");
			LOGGER.error("Could the data already exist in the database?");
		}
	}

	private String getPlatformRootCaAsPem(final Path path) throws IOException {

		FileInputStream fisTargetFile = new FileInputStream(path.toFile());
		return IOUtils.toString(fisTargetFile, StandardCharsets.UTF_8);
	}

	private boolean installPlatformOnAllContexts(final String platformRootCaAsPem, final String platformRootIssuerCaPEM,
			final Set<String> serviceNames, final String password) {

		boolean result = true;

		PlatformDataUploader platformDataUploader = new PlatformDataUploader();

		for (String serviceName : serviceNames) {

			LOGGER.info("Attempting to install platform in " + serviceName + "...");

			// construct object to send
			PlatformInstallationData platformInstallationData = new PlatformInstallationData();
			platformInstallationData.setPlatformRootCaPEM(platformRootCaAsPem);
			platformInstallationData.setPlatformRootIssuerCaPEM(platformRootIssuerCaPEM);

			// send object to endpoint of context
			boolean thisResult = platformDataUploader.upload(serviceName, platformInstallationData, password);

			if (thisResult) {
				LOGGER.info("Successfully installed to platform: " + serviceName);
			} else {
				LOGGER.error("Failed to install to platform: " + serviceName);
			}

			result = result && thisResult;
		}

		return result;
	}

	private ServicesInput getServicesNameFromJson(final Path pathToJson) {

		ServicesInput servicesInput = null;
		try {
			servicesInput = objectMapper.readValue(pathToJson.toFile(), ServicesInput.class);
		} catch (IOException e) {
			throw new InstallPlatformCommandException("An error occurred while loading the services file", e);
		}

		return servicesInput;
	}
}
