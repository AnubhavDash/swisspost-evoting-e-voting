/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.tenant.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.security.cert.Certificate;

import org.bouncycastle.pkcs.PKCS10CertificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.config.tenant.ValidationException;
import ch.post.it.evoting.config.tenant.commands.GenerateTenantParametersHolder;
import ch.post.it.evoting.config.tenant.commands.UpdateTenantParametersHolder;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.certificates.bean.CredentialProperties;
import ch.post.it.evoting.cryptolib.certificates.cryptoapi.CryptoAPIX509Certificate;
import ch.post.it.evoting.cryptolib.certificates.utils.PemUtils;
import ch.post.it.evoting.cryptolib.extendedkeystore.cryptoapi.CryptoAPIExtendedKeyStore;
import ch.post.it.evoting.cryptolib.extendedkeystore.factory.CryptoExtendedKeyStoreWithPBKDF;
import ch.post.it.evoting.domain.election.helpers.CertificatePropertiesConstants;
import ch.post.it.evoting.tools.commons.utils.PasswordCleaner;

@Service
public class ConfigTenantService {

	public static final String TENANTCA = "tenant_${tenantName}";

	public static final String TENANT_NAME_TAG = "${tenantName}";

	public static final String CSR_SUFFIX = "_CSR";

	private static final Logger LOGGER = LoggerFactory.getLogger(ConfigTenantService.class);
	private final PasswordCleaner passwordCleaner = new PasswordCleaner();
	@Autowired
	private CertificateService certificateService;
	@Autowired
	private KeyStoreService keyStoreService;
	@Autowired
	private ValidationService validationService;
	@Autowired
	private KeyPairService keyPairService;
	@Autowired
	private IOUtilsService ioUtilsService;

	public void generateCSRandKeystore(final char[] password, final GenerateTenantParametersHolder holder) {

		LOGGER.info("Generating keys for signing...");
		KeyPair keyPairForSigning = keyPairService.generateKeyPairForSigning();
		LOGGER.info("Generating the CSR...");

		final CredentialProperties credentialProperties = ioUtilsService.getCredentialProperties();

		PKCS10CertificationRequest csr = certificateService
				.createCSR(keyPairForSigning.getPublic(), keyPairForSigning.getPrivate(), credentialProperties, holder.getName());

		CryptoAPIX509Certificate keystoreCertificate = certificateService
				.generateCertificate(keyPairForSigning, credentialProperties, holder.getName());

		CryptoAPIExtendedKeyStore tenantKeyStore = keyStoreService
				.createTenantKeyStore(keyPairForSigning, credentialProperties, keystoreCertificate, password);

		LOGGER.info("Persisting the keystore and the certificate...");

		Path outputPath = Paths.get(holder.getOutput());
		ioUtilsService.createOutputDirectory(outputPath);

		String tenantFileName = TENANTCA.replace(TENANT_NAME_TAG, holder.getName());
		certificateService.saveCSR(csr, Paths.get(holder.getOutput(), tenantFileName + CSR_SUFFIX + ".pem"));

		keyStoreService.saveKeyStore(tenantKeyStore, Paths.get(holder.getOutput(), tenantFileName + ".sks"), password);

		LOGGER.info("Deleting password from memory...");

		passwordCleaner.clean(password);

		LOGGER.info("Deleted password from memory.");
	}

	/**
	 * Updates the tenantKeyStore with the provided chain of certificates
	 *
	 * @param password
	 * @param holder
	 * @throws IOException
	 * @throws GeneralCryptoLibException
	 */
	public void updateTenantKeystore(final char[] password, final UpdateTenantParametersHolder holder)
			throws IOException, GeneralCryptoLibException, ValidationException {

		Path tenantCertificatePath = Paths.get(Paths.get(holder.getTenantCertificatePath()).toFile().getCanonicalPath());
		Path rootCACertificatePath = Paths.get(Paths.get(holder.getRootCACertificatePath()).toFile().getCanonicalPath());
		final CredentialProperties credentialProperties = ioUtilsService.getCredentialProperties();

		Path keyStorePath = Paths.get(Paths.get(holder.getKeyStorePath()).toFile().getCanonicalPath());
		Certificate platformRootCertificate = PemUtils
				.certificateFromPem(new String(Files.readAllBytes(rootCACertificatePath), StandardCharsets.UTF_8));
		Certificate tenantCertificate = PemUtils.certificateFromPem(new String(Files.readAllBytes(tenantCertificatePath), StandardCharsets.UTF_8));
		Certificate[] chain = { tenantCertificate, platformRootCertificate };
		validationService.validateChain(platformRootCertificate, tenantCertificate);

		CryptoExtendedKeyStoreWithPBKDF keyStoreWithPBKDF = keyStoreService.updateKeyStore(password, keyStorePath, credentialProperties, chain);

		String alias = credentialProperties.getAlias().get(CertificatePropertiesConstants.PRIVATE_KEY_ALIAS);
		validationService.validateKeysInCertificates(tenantCertificate, keyStoreWithPBKDF, alias, password);

		keyStoreService.saveKeyStore(keyStoreWithPBKDF, keyStorePath, password);

		LOGGER.info("Deleting password from memory...");

		passwordCleaner.clean(password);

		LOGGER.info("Deleted password from memory.");
	}
}
