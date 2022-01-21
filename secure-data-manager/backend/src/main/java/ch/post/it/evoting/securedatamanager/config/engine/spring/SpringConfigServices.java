/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.config.engine.spring;

import java.util.Base64;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

import ch.post.it.evoting.cryptolib.api.asymmetric.AsymmetricServiceAPI;
import ch.post.it.evoting.cryptolib.api.elgamal.ElGamalServiceAPI;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.api.extendedkeystore.KeyStoreService;
import ch.post.it.evoting.cryptolib.api.primitives.PrimitivesServiceAPI;
import ch.post.it.evoting.cryptolib.api.proofs.ProofsServiceAPI;
import ch.post.it.evoting.cryptolib.api.securerandom.CryptoAPIRandomString;
import ch.post.it.evoting.cryptolib.api.services.ServiceFactory;
import ch.post.it.evoting.cryptolib.certificates.factory.X509CertificateGenerator;
import ch.post.it.evoting.cryptolib.extendedkeystore.service.ExtendedKeyStoreService;
import ch.post.it.evoting.cryptolib.proofs.service.ProofsServiceFactoryHelper;
import ch.post.it.evoting.securedatamanager.config.commons.readers.ConfigurationInputReader;
import ch.post.it.evoting.securedatamanager.config.commons.utils.EncryptionParametersLoader;
import ch.post.it.evoting.securedatamanager.config.commons.utils.X509CertificateLoader;
import ch.post.it.evoting.securedatamanager.config.engine.commands.progress.ProgressManager;
import ch.post.it.evoting.securedatamanager.config.engine.commands.progress.ProgressManagerImpl;
import ch.post.it.evoting.securedatamanager.config.engine.commands.voters.VotersHolderInitializer;
import ch.post.it.evoting.securedatamanager.config.engine.commands.voters.datapacks.generators.VerificationCardCredentialDataPackGenerator;
import ch.post.it.evoting.securedatamanager.config.engine.commands.voters.datapacks.generators.VerificationCardSetCredentialDataPackGenerator;
import ch.post.it.evoting.securedatamanager.config.engine.commands.voters.datapacks.generators.VotingCardCredentialDataPackGenerator;

@Configuration
@PropertySource("classpath:properties/springConfig.properties")
public class SpringConfigServices {

	@Bean
	public static PropertySourcesPlaceholderConfigurer propertyPlaceholderConfigurer() {
		return new PropertySourcesPlaceholderConfigurer();
	}

	@Bean
	public ServiceFactory<ProofsServiceAPI> proofsServiceAPIServiceFactory(final GenericObjectPoolConfig genericObjectPoolConfig) {
		return ProofsServiceFactoryHelper.getFactoryOfThreadSafeServices(genericObjectPoolConfig);
	}

	@Bean
	public ProofsServiceAPI proofsServiceAPI(final ServiceFactory<ProofsServiceAPI> proofsServiceAPIServiceFactory) throws GeneralCryptoLibException {
		return proofsServiceAPIServiceFactory.create();
	}

	@Bean
	public VotingCardCredentialDataPackGenerator votingCardCredentialDataPackGenerator(
			@Qualifier("asymmetricServiceAPI")
			final AsymmetricServiceAPI asymmetricService, final X509CertificateGenerator certificatesGenerator, final KeyStoreService storesService,
			final CryptoAPIRandomString cryptoRandomString) {
		return new VotingCardCredentialDataPackGenerator(asymmetricService, certificatesGenerator, storesService, cryptoRandomString);

	}

	@Bean
	public VerificationCardSetCredentialDataPackGenerator verificationCardSetCredentialDataPackGenerator(
			@Qualifier("asymmetricServiceAPI")
			final AsymmetricServiceAPI asymmetricService, final X509CertificateGenerator certificatesGenerator, final KeyStoreService storesService,
			final CryptoAPIRandomString cryptoRandomString, final ElGamalServiceAPI elGamalService) {
		return new VerificationCardSetCredentialDataPackGenerator(asymmetricService, certificatesGenerator, storesService, cryptoRandomString,
				elGamalService);
	}

	@Bean
	public VotersHolderInitializer createVotingCardSetInitializer(final ConfigurationInputReader configurationInputReader,
			final X509CertificateLoader x509CertificateLoader, final KeyStoreService storesService,
			final EncryptionParametersLoader encryptionParametersLoader) {

		return new VotersHolderInitializer(configurationInputReader, x509CertificateLoader, storesService, encryptionParametersLoader);
	}

	@Bean
	public VerificationCardCredentialDataPackGenerator verificationCardCredentialDataPackGenerator(final PrimitivesServiceAPI primitivesService,
			@Qualifier("asymmetricServiceAPI")
			final AsymmetricServiceAPI asymmetricService, final X509CertificateGenerator certificatesGenerator,
			final ElGamalServiceAPI elgamalService) {

		final ExtendedKeyStoreService keyStoreService = new ExtendedKeyStoreService();
		final CryptoAPIRandomString cryptoRandomString = primitivesService.get32CharAlphabetCryptoRandomString();

		return new VerificationCardCredentialDataPackGenerator(asymmetricService, cryptoRandomString, certificatesGenerator, keyStoreService,
				elgamalService);
	}

	@Bean
	public ProgressManager votersProgressManager() {
		return new ProgressManagerImpl();
	}

	@Bean
	public ProgressManager progressManager() {
		return new ProgressManagerImpl();
	}

	@Bean
	public Base64.Encoder encoder() {
		return Base64.getEncoder();
	}

	@Bean
	@Qualifier("urlSafeEncoder")
	public Base64.Encoder urlSafeEncoder() {
		return Base64.getUrlEncoder();
	}

	@Configuration
	@Profile("standard")
	@PropertySource("classpath:properties/springConfig.properties")
	@PropertySource(value = "classpath:properties/springConfig-standard.properties")
	static class StandardConfiguration {
	}

	@Configuration
	@Profile("challenge")
	@PropertySource("classpath:properties/springConfig.properties")
	@PropertySource(value = "classpath:properties/springConfig-challenge.properties")
	static class ChallengeConfiguration {
	}
}
