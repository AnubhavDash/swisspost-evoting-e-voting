/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.Certificate;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.config.commons.exception.GenerateCommandException;
import ch.post.it.evoting.config.io.CredentialPropertiesProvider;
import ch.post.it.evoting.config.utils.CryptoUtils;
import ch.post.it.evoting.config.utils.FileUtils;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.certificates.bean.CertificateParameters;
import ch.post.it.evoting.cryptolib.certificates.bean.CredentialProperties;
import ch.post.it.evoting.cryptolib.certificates.cryptoapi.CryptoAPIX509Certificate;
import ch.post.it.evoting.cryptolib.certificates.factory.X509CertificateGenerator;
import ch.post.it.evoting.cryptolib.certificates.utils.PemUtils;
import ch.post.it.evoting.cryptolib.extendedkeystore.cryptoapi.CryptoAPIExtendedKeyStore;
import ch.post.it.evoting.cryptolib.extendedkeystore.factory.CryptoExtendedKeyStoreWithPBKDF;
import ch.post.it.evoting.cryptolib.extendedkeystore.service.ExtendedKeyStoreService;
import ch.post.it.evoting.cryptolib.keystore.KeyStorePersister;
import ch.post.it.evoting.domain.election.helpers.CertificatePropertiesConstants;
import ch.post.it.evoting.tools.commons.utils.PasswordCleaner;
import ch.post.it.evoting.tools.commons.utils.PasswordReaderUtils;

public class GenerateCommand implements Command {

	private static final Logger LOGGER = LoggerFactory.getLogger(GenerateCommand.class);

	private static final String ROOT_CA = "RootCA";

	private final PasswordCleaner passwordCleaner = new PasswordCleaner();

	@Override
	public void execute(final Map<String, String> params2values) {

		final String outputPathString = params2values.get(ActionParams.OUTPUT_FOLDER.getName());
		String platformName = params2values.get(ActionParams.PLATFORM_NAME.getName());

		platformName = joinIfComposedName(platformName);

		LOGGER.info("Generating keys...");

		KeyPair keyPairForSigning = CryptoUtils.generateKeyPairOfType(CertificateParameters.Type.SIGN);

		LOGGER.info("Generating the certificate...");

		CredentialPropertiesProvider credPropsProvider = new CredentialPropertiesProvider();
		final CredentialProperties platformRoomCredentialProperties = credPropsProvider.getPlatformRootCredentialPropertiesFromClassPath();

		CryptoAPIX509Certificate platformRootCACert = generateRootCertificate(keyPairForSigning, platformRoomCredentialProperties, platformName);

		LOGGER.info("Generating the keystore...");

		char[] password = PasswordReaderUtils.readPasswordFromConsoleAndConfirm();

		CryptoAPIExtendedKeyStore platformRootKeyStore = createKeyStore(keyPairForSigning, platformRoomCredentialProperties, platformRootCACert,
				password);

		LOGGER.info("Persisting the keystore and the certificate...");

		Path outputPath = Paths.get(outputPathString);
		FileUtils.createOutputDirectory(outputPath);

		try {
			PemUtils.saveCertificateToFile(platformRootCACert, Paths.get(outputPathString, platformName + ROOT_CA + ".pem"));
		} catch (GeneralCryptoLibException e) {
			throw new GenerateCommandException("Could not save certificate", e);
		}
		KeyStorePersister.saveKeyStore(platformRootKeyStore, Paths.get(outputPathString, platformName + ROOT_CA + ".sks"), password);

		LOGGER.info("Deleting password from memory...");

		passwordCleaner.clean(password);

		LOGGER.info("Process finished successfully");
	}

	private String joinIfComposedName(String platformName) {
		return platformName.replace(" ", "_");
	}

	private CryptoAPIExtendedKeyStore createKeyStore(final KeyPair keyPairForSigning, final CredentialProperties credentialProperties,
			final CryptoAPIX509Certificate platformRootCACert, final char[] password) {

		CryptoExtendedKeyStoreWithPBKDF platformRootKeyStore;
		try {
			final ExtendedKeyStoreService storesService = new ExtendedKeyStoreService();
			final CryptoExtendedKeyStoreWithPBKDF keyStore = (CryptoExtendedKeyStoreWithPBKDF) storesService.createKeyStore();
			platformRootKeyStore = setPrivateKeyToKeystore(keyStore,
					credentialProperties.getAlias().get(CertificatePropertiesConstants.PRIVATE_KEY_ALIAS), keyPairForSigning.getPrivate(), password,
					platformRootCACert);
		} catch (GeneralCryptoLibException e) {
			throw new GenerateCommandException("An error occurred while creating the platform root keystore", e);
		}

		return platformRootKeyStore;
	}

	private CryptoAPIX509Certificate generateRootCertificate(final KeyPair keyPairForSigning, final CredentialProperties credentialProperties,
			final String platformName) {
		final PublicKey publicKey = keyPairForSigning.getPublic();
		PrivateKey parentPrivateKey = keyPairForSigning.getPrivate();

		X509CertificateGenerator certificateGenerator = CryptoUtils.createCertificateGenerator();

		final Properties props = new Properties();
		try (InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(credentialProperties.getPropertiesFile())) {
			props.load(input);
		} catch (IOException e) {
			throw new GenerateCommandException("An error occurred while loading the certificate properties", e);
		}

		final CertificateParameters certificateParameters = new CertificateParameters();

		certificateParameters.setType(credentialProperties.getCredentialType());

		certificateParameters.setUserSubjectCn(
				props.getProperty(CertificatePropertiesConstants.SUBJECT_COMMON_NAME_PROPERTY_NAME).replace("${platformName}", platformName));
		certificateParameters.setUserSubjectOrgUnit(props.getProperty(CertificatePropertiesConstants.SUBJECT_ORGANIZATIONAL_UNIT_PROPERTY_NAME));
		certificateParameters.setUserSubjectOrg(props.getProperty(CertificatePropertiesConstants.SUBJECT_ORGANIZATION_PROPERTY_NAME));
		certificateParameters.setUserSubjectCountry(props.getProperty(CertificatePropertiesConstants.SUBJECT_COUNTRY_PROPERTY_NAME));

		certificateParameters.setUserIssuerCn(
				props.getProperty(CertificatePropertiesConstants.SUBJECT_COMMON_NAME_PROPERTY_NAME).replace("${platformName}", platformName));
		certificateParameters.setUserIssuerOrgUnit(props.getProperty(CertificatePropertiesConstants.SUBJECT_ORGANIZATIONAL_UNIT_PROPERTY_NAME));
		certificateParameters.setUserIssuerOrg(props.getProperty(CertificatePropertiesConstants.SUBJECT_ORGANIZATION_PROPERTY_NAME));
		certificateParameters.setUserIssuerCountry(props.getProperty(CertificatePropertiesConstants.SUBJECT_COUNTRY_PROPERTY_NAME));

		String start = props.getProperty(CertificatePropertiesConstants.START_DATE);
		String end = props.getProperty(CertificatePropertiesConstants.END_DATE);
		ZonedDateTime notBefore = ZonedDateTime.ofInstant(Instant.parse(start), ZoneOffset.UTC);
		ZonedDateTime notAfter = ZonedDateTime.ofInstant(Instant.parse(end), ZoneOffset.UTC);
		if (!notBefore.isBefore(notAfter)) {
			throw new GenerateCommandException("The given \"start\" date should be strictly before than the \"end\" date");
		}
		certificateParameters.setUserNotBefore(notBefore);
		certificateParameters.setUserNotAfter(notAfter);

		CryptoAPIX509Certificate platformRootCACert;
		try {
			platformRootCACert = certificateGenerator.generate(certificateParameters, publicKey, parentPrivateKey);
		} catch (GeneralCryptoLibException e) {
			throw new GenerateCommandException("An error occurred while creating the platform root certificate", e);
		}

		return platformRootCACert;
	}

	private CryptoExtendedKeyStoreWithPBKDF setPrivateKeyToKeystore(final CryptoExtendedKeyStoreWithPBKDF keystore, final String alias,
			final PrivateKey privateKey, final char[] keyStorePassword, final CryptoAPIX509Certificate... certs) throws GeneralCryptoLibException {

		final Certificate[] chain = new Certificate[certs.length];

		for (int i = 0; i < certs.length; i++) {
			chain[i] = PemUtils.certificateFromPem(new String(certs[i].getPemEncoded(), StandardCharsets.UTF_8));
		}

		keystore.setPrivateKeyEntry(alias, privateKey, keyStorePassword, chain);

		return keystore;
	}
}
