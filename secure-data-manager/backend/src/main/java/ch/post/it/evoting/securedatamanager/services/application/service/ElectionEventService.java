/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.service;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.CertificateException;
import java.util.List;

import org.bouncycastle.cms.CMSException;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.domain.election.EncryptionParameters;
import ch.post.it.evoting.securedatamanager.commons.Constants;
import ch.post.it.evoting.securedatamanager.commons.PathResolver;
import ch.post.it.evoting.securedatamanager.config.commons.utils.EncryptionParametersLoader;
import ch.post.it.evoting.securedatamanager.configuration.setupvoting.GenSetupEncryptionKeysService;
import ch.post.it.evoting.securedatamanager.services.domain.model.generator.DataGeneratorResponse;
import ch.post.it.evoting.securedatamanager.services.domain.model.status.Status;
import ch.post.it.evoting.securedatamanager.services.domain.service.ElectionEventDataGeneratorService;
import ch.post.it.evoting.securedatamanager.services.infrastructure.electionevent.ElectionEventRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.service.ConfigurationEntityStatusService;

/**
 * This is a service for handling election event entities.
 */
@Service
public class ElectionEventService {

	private final ObjectMapper mapper;
	private final PathResolver pathResolver;
	private final ElectionEventRepository electionEventRepository;
	private final EncryptionParametersLoader encryptionParametersLoader;
	private final GenSetupEncryptionKeysService genSetupEncryptionKeysService;
	private final ConfigurationEntityStatusService configurationEntityStatusService;
	private final ElectionEventDataGeneratorService electionEventDataGeneratorService;

	public ElectionEventService(
			final ObjectMapper mapper,
			final PathResolver pathResolver,
			final ElectionEventRepository electionEventRepository,
			final EncryptionParametersLoader encryptionParametersLoader,
			final GenSetupEncryptionKeysService genSetupEncryptionKeysService,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final ElectionEventDataGeneratorService electionEventDataGeneratorService
	) {
		this.mapper = mapper;
		this.pathResolver = pathResolver;
		this.electionEventRepository = electionEventRepository;
		this.encryptionParametersLoader = encryptionParametersLoader;
		this.genSetupEncryptionKeysService = genSetupEncryptionKeysService;
		this.configurationEntityStatusService = configurationEntityStatusService;
		this.electionEventDataGeneratorService = electionEventDataGeneratorService;
	}

	/**
	 * Creates an election event based on the given id and if everything ok, it sets its status to ready.
	 *
	 * @param electionEventId identifies the election event to be created.
	 * @return an object containing the result of the creation.
	 */
	public DataGeneratorResponse create(final String electionEventId) throws IOException {
		// Load the election encryption parameters.
		final EncryptionParameters encryptionParameters;
		final Path electionEventPath = pathResolver.resolve(Constants.CONFIG_FILES_BASE_DIR, electionEventId);
		try {
			encryptionParameters = encryptionParametersLoader.load(electionEventPath);
		} catch (final CertificateException | CMSException | GeneralCryptoLibException e) {
			throw new IllegalStateException(String.format("Failed to load the encryption parameters located at: %s", electionEventPath), e);
		}
		final BigInteger p = new BigInteger(encryptionParameters.getP());
		final BigInteger q = new BigInteger(encryptionParameters.getQ());
		final BigInteger g = new BigInteger(encryptionParameters.getG());
		final GqGroup group = new GqGroup(p, q, g);

		final ElGamalMultiRecipientKeyPair setUpKeyPair = genSetupEncryptionKeysService.genSetupEncryptionKeys(group);

		// Persist the setup key pair.
		final Path outputPath = electionEventPath.resolve(Constants.CONFIG_DIR_NAME_OFFLINE);
		Files.createDirectories(outputPath);
		mapper.writeValue(outputPath.resolve(Constants.SETUP_SECRET_KEY_FILE_NAME).toFile(), setUpKeyPair.getPrivateKey());

		// Create election event data.
		final DataGeneratorResponse result = electionEventDataGeneratorService.generate(electionEventId);
		if (result.isSuccessful()) {
			configurationEntityStatusService.update(Status.READY.name(), electionEventId, electionEventRepository);
		}

		return result;
	}

	/**
	 * This method returns election event alias based on the given id
	 */
	public String getElectionEventAlias(final String electionEventId) {

		return electionEventRepository.getElectionEventAlias(electionEventId);
	}

	/**
	 * Get all available election events
	 *
	 * @return the election events list
	 */
	public List<String> getAllElectionEventIds() {

		return electionEventRepository.listIds();
	}

}
