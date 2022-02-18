/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Map;

import org.bouncycastle.pkcs.jcajce.JcaPKCS10CertificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.config.commons.exception.CertificateCommandException;
import ch.post.it.evoting.config.io.CredentialPropertiesProvider;
import ch.post.it.evoting.config.utils.FileUtils;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.api.extendedkeystore.KeyStoreService;
import ch.post.it.evoting.cryptolib.certificates.bean.CSRSigningInputProperties;
import ch.post.it.evoting.cryptolib.certificates.bean.CredentialProperties;
import ch.post.it.evoting.cryptolib.certificates.cryptoapi.CryptoAPIX509Certificate;
import ch.post.it.evoting.cryptolib.certificates.csr.BouncyCastleCertificateRequestSigner;
import ch.post.it.evoting.cryptolib.certificates.csr.CertificateRequestSigner;
import ch.post.it.evoting.cryptolib.certificates.utils.PemUtils;
import ch.post.it.evoting.cryptolib.extendedkeystore.cryptoapi.CryptoAPIExtendedKeyStore;
import ch.post.it.evoting.cryptolib.extendedkeystore.service.ExtendedKeyStoreService;
import ch.post.it.evoting.domain.election.helpers.CertificatePropertiesConstants;
import ch.post.it.evoting.tools.commons.utils.CSRLoader;
import ch.post.it.evoting.tools.commons.utils.PasswordCleaner;
import ch.post.it.evoting.tools.commons.utils.PasswordReaderUtils;

public class CertificateCommand implements Command {

	private static final Logger LOGGER = LoggerFactory.getLogger(CertificateCommand.class);

	private final PasswordCleaner passwordCleaner = new PasswordCleaner();

	private final KeyStoreService keyStoreService;

	public CertificateCommand() {
		keyStoreService = new ExtendedKeyStoreService();
	}

	@Override
	public void execute(final Map<String, String> params2values) {

		final Path platformRootKeyStorePath;
		try {
			platformRootKeyStorePath = Paths.get(Paths.get(params2values.get(ActionParams.KEYSTORE_PATH.getName())).toFile().getCanonicalPath());
		} catch (IOException e) {
			throw new CertificateCommandException("Could not get the absolute path of the keystore", e);
		}

		final Path tenantCSRPath;
		try {
			tenantCSRPath = Paths.get(Paths.get(params2values.get(ActionParams.CSR_PATH.getName())).toFile().getCanonicalPath());
		} catch (IOException e) {
			throw new CertificateCommandException("Could not get the absolute path of the CSR", e);
		}

		String fileName = tenantCSRPath.getFileName().toString();
		String filteredFileName = removeCSRStringFromFileName(fileName);
		final Path outputPath = Paths.get(params2values.get(ActionParams.OUTPUT_FOLDER.getName()));
		final Path outputFilePath = Paths.get(outputPath.toString(), filteredFileName);

		LOGGER.info("Opening keystore...");

		CredentialPropertiesProvider credPropsProvider = new CredentialPropertiesProvider();
		final CredentialProperties tenantCredentialProperties = credPropsProvider.getTenantCredentialPropertiesFromClassPath();

		char[] password = PasswordReaderUtils.readPasswordFromConsole();

		CryptoAPIExtendedKeyStore platformRootKeyStore;
		try {
			platformRootKeyStore = keyStoreService.loadKeyStore(platformRootKeyStorePath, password);
		} catch (GeneralCryptoLibException | FileNotFoundException e) {
			throw new CertificateCommandException("Could not load key store", e);
		}

		PrivateKey platformRootPrivateKey = getPlatformRootPrivateKey(platformRootKeyStore, tenantCredentialProperties, password);
		X509Certificate platformRootCA = (X509Certificate) getPlatformRootCA(platformRootKeyStore, tenantCredentialProperties);

		LOGGER.info("Loading CSR...");

		JcaPKCS10CertificationRequest csr = CSRLoader.getCSRFromPEM(tenantCSRPath);

		LOGGER.info("Signing tenant certificate...");

		CryptoAPIX509Certificate tenantCACert;
		try {
			CertificateRequestSigner certificateRequestSigner = new BouncyCastleCertificateRequestSigner();

			CSRSigningInputProperties csrSingingPropertyInputs = certificateRequestSigner.getCsrSigningInputProperties(tenantCredentialProperties);

			tenantCACert = certificateRequestSigner.signCSR(platformRootCA, platformRootPrivateKey, csr, csrSingingPropertyInputs);
		} catch (GeneralCryptoLibException e) {
			throw new CertificateCommandException("Could not sign CSR", e);
		}

		LOGGER.info("Persisting the tenant certificate...");

		FileUtils.createOutputDirectory(outputPath);
		try {
			PemUtils.saveCertificateToFile(tenantCACert, outputFilePath);
		} catch (GeneralCryptoLibException e) {
			throw new CertificateCommandException("Could not save certificate", e);
		}

		LOGGER.info("Deleting password from memory...");

		passwordCleaner.clean(password);

		LOGGER.info("Process finished successfully");
	}

	private String removeCSRStringFromFileName(final String fileName) {
		return fileName.replace("_CSR", "");
	}

	private PrivateKey getPlatformRootPrivateKey(final CryptoAPIExtendedKeyStore platformRootKeyStore, final CredentialProperties properties,
			final char[] password) {

		KeyStore.PasswordProtection passwordProtection = new KeyStore.PasswordProtection(password);
		PrivateKey privateKey;

		String alias = properties.getAlias().get(CertificatePropertiesConstants.PRIVATE_KEY_ALIAS);

		try {
			privateKey = platformRootKeyStore.getPrivateKeyEntry(alias, passwordProtection.getPassword());
		} catch (GeneralCryptoLibException e) {
			throw new CertificateCommandException("The private key could not be retrieved", e);
		}

		return privateKey;
	}

	public Certificate getPlatformRootCA(final CryptoAPIExtendedKeyStore platformRootKeyStore, final CredentialProperties properties) {

		Certificate[] certificateChain;

		String alias = properties.getAlias().get(CertificatePropertiesConstants.PRIVATE_KEY_ALIAS);

		try {
			certificateChain = platformRootKeyStore.getCertificateChain(alias);
		} catch (GeneralCryptoLibException e) {
			throw new CertificateCommandException("The private key could not be retrieved", e);
		}

		return certificateChain[0];
	}
}
