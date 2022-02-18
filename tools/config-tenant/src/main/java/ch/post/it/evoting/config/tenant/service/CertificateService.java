/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.tenant.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Properties;

import javax.security.auth.x500.X500Principal;

import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.pkcs.PKCS10CertificationRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.config.tenant.exception.CertificateServiceException;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.certificates.bean.CertificateParameters;
import ch.post.it.evoting.cryptolib.certificates.bean.CredentialProperties;
import ch.post.it.evoting.cryptolib.certificates.cryptoapi.CryptoAPIX509Certificate;
import ch.post.it.evoting.cryptolib.certificates.csr.CSRGenerator;
import ch.post.it.evoting.cryptolib.certificates.factory.X509CertificateGenerator;
import ch.post.it.evoting.cryptolib.certificates.factory.builders.CertificateDataBuilder;
import ch.post.it.evoting.cryptolib.certificates.service.CertificatesService;
import ch.post.it.evoting.cryptolib.certificates.utils.PemUtils;
import ch.post.it.evoting.domain.election.helpers.CertificatePropertiesConstants;

@Service
public class CertificateService {

	@Autowired
	KeyPairService keypairService;

	public CryptoAPIX509Certificate generateCertificate(final KeyPair keyPairForSigning, final CredentialProperties credentialProperties,
			final String tenantName) {
		final PublicKey publicKey = keyPairForSigning.getPublic();
		PrivateKey parentPrivateKey = keyPairForSigning.getPrivate();

		X509CertificateGenerator certificateGenerator = createCertificateGenerator();

		final Properties props = loadProperties(credentialProperties);

		final CertificateParameters certificateParameters = new CertificateParameters();

		certificateParameters.setType(credentialProperties.getCredentialType());

		String commonName = props.getProperty(CertificatePropertiesConstants.SUBJECT_COMMON_NAME_PROPERTY_NAME);
		commonName = commonName.replace("${tenant}", tenantName) + " Temp";
		certificateParameters.setUserSubjectCn(commonName);
		certificateParameters.setUserSubjectOrgUnit(props.getProperty(CertificatePropertiesConstants.SUBJECT_ORGANIZATIONAL_UNIT_PROPERTY_NAME));
		certificateParameters.setUserSubjectOrg(props.getProperty(CertificatePropertiesConstants.SUBJECT_ORGANIZATION_PROPERTY_NAME));
		certificateParameters.setUserSubjectCountry(props.getProperty(CertificatePropertiesConstants.SUBJECT_COUNTRY_PROPERTY_NAME));

		certificateParameters.setUserIssuerCn(commonName);
		certificateParameters.setUserIssuerOrgUnit(props.getProperty(CertificatePropertiesConstants.SUBJECT_ORGANIZATIONAL_UNIT_PROPERTY_NAME));
		certificateParameters.setUserIssuerOrg(props.getProperty(CertificatePropertiesConstants.SUBJECT_ORGANIZATION_PROPERTY_NAME));
		certificateParameters.setUserIssuerCountry(props.getProperty(CertificatePropertiesConstants.SUBJECT_COUNTRY_PROPERTY_NAME));

		String start = props.getProperty(CertificatePropertiesConstants.START_DATE);
		String end = props.getProperty(CertificatePropertiesConstants.END_DATE);

		ZonedDateTime notBefore = ZonedDateTime.ofInstant(Instant.parse(start), ZoneOffset.UTC);
		ZonedDateTime notAfter = ZonedDateTime.ofInstant(Instant.parse(end), ZoneOffset.UTC);

		compareCertificateDates(notBefore, notAfter);

		certificateParameters.setUserNotBefore(notBefore);
		certificateParameters.setUserNotAfter(notAfter);

		try {
			return certificateGenerator.generate(certificateParameters, publicKey, parentPrivateKey);
		} catch (GeneralCryptoLibException e) {
			throw new CertificateServiceException("An error occurred generating the certificate", e);
		}
	}

	private X509CertificateGenerator createCertificateGenerator() {
		CertificatesService certificatesService;
		certificatesService = new CertificatesService();
		CertificateDataBuilder certificateDataBuilder = new CertificateDataBuilder();

		return new X509CertificateGenerator(certificatesService, certificateDataBuilder);
	}

	/**
	 * Stores the content of CSR in the given path
	 *
	 * @param csr  - certificate to be stored
	 * @param path - path where the certificate will be stored
	 */
	public void saveCSR(final PKCS10CertificationRequest csr, final Path path) {

		try (final PrintWriter writer = new PrintWriter(path.toFile())) {
			String data = PemUtils.certificateSigningRequestToPem(csr);
			writer.write(data);
		} catch (IOException | GeneralCryptoLibException e) {
			throw new CertificateServiceException("An error occurred storing the CSR file", e);
		}

	}

	public PKCS10CertificationRequest createCSR(PublicKey publicKey, PrivateKey privateKey, final CredentialProperties credentialProperties,
			String tenantName) {

		try {
			if (!keypairService.validateKeyPair(publicKey, privateKey)) {
				throw new CertificateServiceException("Error validating the pair of keys");
			}
		} catch (GeneralCryptoLibException e) {
			throw new CertificateServiceException("Error validating the pair of keys", e);
		}

		final Properties props = loadProperties(credentialProperties);

		String subjectCountry = props.getProperty(CertificatePropertiesConstants.SUBJECT_COUNTRY_PROPERTY_NAME);
		String subjectOrganization = props.getProperty(CertificatePropertiesConstants.SUBJECT_ORGANIZATION_PROPERTY_NAME);
		String subjectOrganizationUnit = props.getProperty(CertificatePropertiesConstants.SUBJECT_ORGANIZATIONAL_UNIT_PROPERTY_NAME);
		String subjectCommonName = props.getProperty(CertificatePropertiesConstants.SUBJECT_COMMON_NAME_PROPERTY_NAME);
		subjectCommonName = subjectCommonName.replace("${tenant}", tenantName);
		X500Principal subject = new X500Principal(
				"C=" + subjectCountry + ", O=" + subjectOrganization + ", OU=" + subjectOrganizationUnit + ", CN=" + subjectCommonName);

		try {
			CSRGenerator generator = new CSRGenerator();
			return generator.generate(publicKey, privateKey, subject);
		} catch (OperatorCreationException e) {
			throw new CertificateServiceException("An error occurred during the CSR generation", e);
		}
	}

	private void compareCertificateDates(ZonedDateTime startDate, ZonedDateTime endDate) {

		if (!startDate.isBefore(endDate)) {
			throw new CertificateServiceException("The provided end date of the certificate must be after the initial date");
		}

	}

	private Properties loadProperties(CredentialProperties credentialProperties) {
		try (InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(credentialProperties.getPropertiesFile())) {
			final Properties properties = new Properties();
			properties.load(input);
			return properties;
		} catch (IOException e) {
			throw new CertificateServiceException("Error reading the credential properties", e);
		}
	}

}
