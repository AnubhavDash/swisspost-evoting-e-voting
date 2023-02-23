/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.install;

import java.io.IOException;
import java.io.InputStream;
import java.security.PrivateKey;
import java.util.Locale;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.config.commons.ConfigPlatformRootKeyLoader;
import ch.post.it.evoting.config.commons.exception.ConfigPlatformRootException;
import ch.post.it.evoting.config.commons.exception.PlataformDataUploaderException;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.api.primitives.PrimitivesServiceAPI;
import ch.post.it.evoting.cryptolib.api.securerandom.CryptoAPIRandomString;
import ch.post.it.evoting.cryptolib.primitives.service.PrimitivesService;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.NodeIdentifier;
import ch.post.it.evoting.domain.election.model.platform.PlatformInstallationData;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RestClientConnectionManager;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RetrofitException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Provides functionality for uploading data to a context.
 */
public class PlatformDataUploader {

	public static final int TRACKING_ID_LENGTH = 16;
	private static final String CONTEXT_URL = "CONTEXT_URL";
	private static final String PATH_OF_PLATFORM_INSTALLATION_PROPERTIES_FILE = "platformInstallation.properties";
	private static final Logger LOGGER = LoggerFactory.getLogger(PlatformDataUploader.class);

	private static InstallPlatformClient createClient(final String serviceName, final String password) {

		Properties props = new Properties();
		try (InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(PATH_OF_PLATFORM_INSTALLATION_PROPERTIES_FILE)) {
			props.load(input);
		} catch (IOException e) {
			throw new PlataformDataUploaderException("An error occurred while loading the platform installation properties", e);
		}

		String contextSpecificURL = props.getProperty(CONTEXT_URL).replace("XX", serviceName).toLowerCase(Locale.ENGLISH);

		LOGGER.info("Sending platform installation data to endpoint: {}", contextSpecificURL);

		Retrofit client;
		try {

			ConfigPlatformRootKeyLoader configPlatformRootKeyLoader = ConfigPlatformRootKeyLoader.getInstance();
			PrivateKey privateKey = configPlatformRootKeyLoader.getPrivateKeyFromKeystore(password);

			client = RestClientConnectionManager.getInstance()
					.getRestClientWithInterceptorAndJacksonConverter(contextSpecificURL, privateKey, NodeIdentifier.CONFIG_PLATFORM_ROOT);

		} catch (ConfigPlatformRootException e) {
			String errorMsg = "Error occurred while trying to obtain a REST client.";
			LOGGER.error(errorMsg);
			throw new PlataformDataUploaderException(errorMsg, e);
		}

		return client.create(InstallPlatformClient.class);

	}

	/**
	 * Upload the data encapsulated within {@code platformInstallationData} to the endpoint represented by {@code serviceName}.
	 * <p>
	 * This class reads the URL of the destination endpoint from a properties file, and it then modifies that URL using the value of {@code
	 * serviceName}.
	 *
	 * @param serviceName              the name of the service (the context).
	 * @param platformInstallationData the data to be uploaded.
	 * @param password                 Trusted build KeyStore password.
	 * @return true if the upload is performed without any errors, false otherwise.
	 */
	public boolean upload(final String serviceName, final PlatformInstallationData platformInstallationData, final String password) {

		LOGGER.info("Going to attempt to install platform on context {}", serviceName);

		try {
			String trackingId = generateTrackingId();
			InstallPlatformClient client = createClient(serviceName, password);
			Call<ResponseBody> postToContext = client.postToContext(trackingId, platformInstallationData);
			Response<ResponseBody> execute;
			try {
				execute = postToContext.execute();
			} catch (IOException e) {
				throw new RetrofitException(404, e.getMessage(), e);
			}
			if (!execute.isSuccessful()) {
				throw new RetrofitException(execute.code(), execute.errorBody());
			}
		} catch (RetrofitException e) {
			// in case of connection error (invalid host, etc..)
			if (e.getErrorBody() != null && e.getErrorBody().contentLength() == 0) {
				LOGGER.error("Network failure sending data to service", e);
			} else {
				switch (e.getHttpCode()) {

				case 409:
					LOGGER.error("An error occurred while trying to upload data to {}. " + "The data already existed for this service.", serviceName,
							e);

					break;
				case 404:
					LOGGER.error("An error occurred while trying to upload data to {}. " + "The service was not found at the host.", serviceName, e);
					break;
				default:
					LOGGER.error("An error occurred trying to upload data.", e);
					break;

				}
			}
			return false;
		} catch (GeneralCryptoLibException e) {
			LOGGER.error("Failed to generate required TrackingId value", e);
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
