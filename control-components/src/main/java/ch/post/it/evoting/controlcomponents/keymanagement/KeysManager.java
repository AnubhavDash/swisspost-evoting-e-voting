/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.keymanagement;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.text.MessageFormat.format;

import java.io.IOException;
import java.io.InputStream;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStore.PasswordProtection;
import java.security.KeyStore.PrivateKeyEntry;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.UnrecoverableEntryException;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponents.keymanagement.exception.InvalidKeyStoreException;
import ch.post.it.evoting.controlcomponents.keymanagement.exception.InvalidNodeCAException;
import ch.post.it.evoting.controlcomponents.keymanagement.exception.InvalidPasswordException;
import ch.post.it.evoting.controlcomponents.keymanagement.exception.KeyNotFoundException;
import ch.post.it.evoting.cryptolib.api.asymmetric.AsymmetricServiceAPI;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.api.stores.StoresServiceAPI;
import ch.post.it.evoting.cryptolib.api.stores.bean.KeyStoreType;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPrivateKey;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPublicKey;

/**
 * <p>
 * This implementation uses a relational database as persistence storage of the keys. Clients should respect the following rules while implementing
 * the transaction management:
 * <ul>
 * <li>The supplied {@link DataSource} must be configured with the auto-commit switched off.</li>
 * <li>All the methods like
 * {@code activateNodeKeys, createAndActivateNodeKeys, createXXX, getXXX, hasValidElectionSigningKeys}
 * must be invoked in transaction.</li>
 * <li>All the checked exceptions but the generic {@link KeyManagementException} indicates some
 * precondition check failure. They are thrown before any data is actually written to the database.
 * Thus in such a case the client can proceed with the current transaction without a risk to damage
 * the data.</li>
 * </ul>
 */
@Service
public class KeysManager {
	private static final Logger LOGGER = LoggerFactory.getLogger(KeysManager.class);

	private final AsymmetricServiceAPI asymmetricService;
	private final StoresServiceAPI storesService;
	private final Generator generator;
	private final KeysRepository keysRepository;
	private final Cache cache;
	private final String controlComponentId;

	private AtomicReference<NodeKeys> nodeKeys;

	public KeysManager(final AsymmetricServiceAPI asymmetricService, final StoresServiceAPI storesService, final Generator generator,
			final KeysRepository keysRepository, final Cache cache,
			@Value("${key.node.id}")
			final String controlComponentId) {
		this.asymmetricService = asymmetricService;
		this.storesService = storesService;
		this.generator = generator;
		this.keysRepository = keysRepository;
		this.cache = cache;
		this.controlComponentId = controlComponentId;
	}

	KeyStore loadKeyStore(InputStream stream, PasswordProtection password) throws IOException, KeyManagementException {
		final KeyStore keyStore;
		try {
			keyStore = storesService.loadKeyStore(KeyStoreType.PKCS12, stream, password.getPassword());
		} catch (GeneralCryptoLibException e) {
			if (e.getCause().getCause() instanceof UnrecoverableEntryException) {
				throw new InvalidPasswordException("Password is invalid.", e);
			} else if (e.getCause() instanceof IOException) {
				throw (IOException) e.getCause();
			} else {
				throw new KeyManagementException("Failed to open keystore.", e);
			}
		}
		return keyStore;
	}

	X509Certificate[] getCertificates(PrivateKeyEntry privateKeyEntry) throws InvalidNodeCAException {
		final Certificate[] certificateChain = privateKeyEntry.getCertificateChain();
		for (final Certificate certificate : certificateChain) {
			if (!(certificate instanceof X509Certificate)) {
				throw new InvalidNodeCAException("Certificate chain contains non-X509 certificates.");
			}
		}
		return (X509Certificate[]) certificateChain;
	}

	PrivateKeyEntry getPrivateKeyEntry(KeyStore keyStore, String alias, PasswordProtection password) throws KeyManagementException {
		final PrivateKeyEntry entry;
		try {
			if (!keyStore.entryInstanceOf(alias, PrivateKeyEntry.class)) {
				throw new InvalidKeyStoreException(format("Invalid CCN CA alias ''{0}''", alias));
			}
			entry = (PrivateKeyEntry) keyStore.getEntry(alias, password);
		} catch (UnrecoverableEntryException e) {
			throw new InvalidPasswordException("Password is invalid.", e);
		} catch (KeyStoreException | NoSuchAlgorithmException e) {
			throw new KeyManagementException("Failed to open keystore.", e);
		}
		return entry;
	}

	public void createCcrjReturnCodesKeys(final CcrjReturnCodesKeysSpec ccrjReturnCodesKeysSpec) throws KeyManagementException {

		checkNotNull(ccrjReturnCodesKeysSpec);

		checkNodeKeysActivated();

		final String electionEventId = ccrjReturnCodesKeysSpec.getElectionEventId();
		final String verificationCardSetId = ccrjReturnCodesKeysSpec.getVerificationCardSetId();
		final ElectionSigningKeys electionSigningKeys = keysRepository.loadElectionSigningKeys(electionEventId);

		final CcrjReturnCodesKeys ccrjReturnCodesKeys;
		try {
			ccrjReturnCodesKeys = generator.generateCcrjReturnCodesKeys(ccrjReturnCodesKeysSpec, electionSigningKeys);
		} catch (KeyManagementException e) {
			final String errorGenerationKeyPairs = String.format(
					"Error generating the CCR_j Choice Return Codes Encryption key pair and CCR_j Return Codes Generation key pair. [electionEventId=%s, verificationCardSetId=%s, controlComponentId=%s]",
					electionEventId, verificationCardSetId, controlComponentId);

			LOGGER.error(errorGenerationKeyPairs);
			throw e;
		}

		final String keyPairsGeneratedMessage = String.format(
				"CCR_j Choice Return Codes Encryption key pair and CCR_j Return Codes Generation key pair successfully generated. [electionEventId=%s, verificationCardSetId=%s, controlComponentId=%s]",
				electionEventId, verificationCardSetId, controlComponentId);
		LOGGER.info(keyPairsGeneratedMessage);

		final String keyPairsSignedMessage = String.format(
				"CCR_j Choice Return Codes Encryption key pair and CCR_j Return Codes Generation key pair successfully signed. [electionEventId=%s, verificationCardSetId=%s, controlComponentId=%s]",
				electionEventId, verificationCardSetId, controlComponentId);
		LOGGER.info(keyPairsSignedMessage);

		try {

			keysRepository.saveCcrjReturnCodesKeys(ccrjReturnCodesKeysSpec.getElectionEventId(), ccrjReturnCodesKeysSpec.getVerificationCardSetId(),
					ccrjReturnCodesKeys);

			final String keyPairsStoredMessage = String.format(
					"CCR_j Choice Return Codes Encryption key pair and CCR_j Return Codes Generation key pair successfully stored. [electionEventId=%s, verificationCardSetId=%s, controlComponentId=%s]",
					electionEventId, verificationCardSetId, controlComponentId);
			LOGGER.info(keyPairsStoredMessage);

		} catch (KeyManagementException e) {
			final String errorStoringKeyPairsMessage = String.format(
					"Error storing the CCR_j Choice Return Codes Encryption key pair and CCR_j Return Codes Generation key pair. [electionEventId=%s, verificationCardSetId=%s, controlComponentId=%s]",
					electionEventId, verificationCardSetId, controlComponentId);

			LOGGER.error(errorStoringKeyPairsMessage);
			throw e;
		}
	}

	public void createElectionSigningKeys(final String electionEventId, final Date validFrom, final Date validTo) throws KeyManagementException {
		checkNotNull(electionEventId);
		checkNotNull(validFrom);
		checkNotNull(validTo);

		checkNodeKeysActivated();

		final ElectionSigningKeys electionSigningkeys;
		try {
			electionSigningkeys = generator.generateElectionSigningKeys(electionEventId, validFrom, validTo, nodeKeys.get());
		} catch (KeyManagementException e) {
			final String errorGeneratingSigningCertificate = String.format(
					"Error generating the Control Component Signing Certificate. [electionEventId=%s, controlComponentId=%s]", electionEventId,
					controlComponentId);

			LOGGER.error(errorGeneratingSigningCertificate);
			throw e;
		}

		final String signingCertificateGenerated = String.format(
				"Control Component Signing Certificate successfully generated. [electionEventId=%s, controlComponentId=%s]", electionEventId,
				controlComponentId);
		LOGGER.info(signingCertificateGenerated);

		keysRepository.saveElectionSigningKeys(electionEventId, electionSigningkeys);

		final String keyPairsGeneratedStored = String.format(
				"Key pair successfully generated and stored. [electionEventId=%s, controlComponentId=%s]", electionEventId, controlComponentId);
		LOGGER.info(keyPairsGeneratedStored);
	}

	public void createElectionSigningKeys(final String electionEventId, final ZonedDateTime validFrom, final ZonedDateTime validTo)
			throws KeyManagementException {

		checkNotNull(validFrom);
		checkNotNull(validTo);

		createElectionSigningKeys(electionEventId, Date.from(validFrom.toInstant()), Date.from(validTo.toInstant()));
	}

	public void createCcmElectionKey(final CcmjElectionKeysSpec ccmjElectionKeysSpec) throws KeyManagementException {
		checkNotNull(ccmjElectionKeysSpec);

		checkNodeKeysActivated();

		final String electionEventId = ccmjElectionKeysSpec.getElectionEventId();
		final String electoralAuthorityId = ccmjElectionKeysSpec.getElectoralAuthorityId();
		final ElectionSigningKeys electionSigningKeys = keysRepository.loadElectionSigningKeys(electionEventId);

		final CcmjElectionKeys ccmjElectionKeys;
		try {
			ccmjElectionKeys = generator.generateCcmjElectionKeys(ccmjElectionKeysSpec, electionSigningKeys);
		} catch (KeyManagementException e) {
			final String errorKeyPairGenerationMessage = String.format(
					"Error generating the CCM_j election key pair. [electionEventId=%s, electoralAuthorityId=%s, controlComponentId=%s]",
					electionEventId, electoralAuthorityId, controlComponentId);
			LOGGER.error(errorKeyPairGenerationMessage);
			throw e;
		}

		final String keyPairGeneratedAndSignedMessage = String.format(
				"CCM_j election key pair successfully generated and signed. [electionEventId=%s, electoralAuthorityId=%s, controlComponentId=%s]",
				electionEventId, electoralAuthorityId, controlComponentId);
		LOGGER.info(keyPairGeneratedAndSignedMessage);

		try {
			keysRepository.saveCcmjElectionKeys(ccmjElectionKeysSpec.getElectionEventId(), ccmjElectionKeys);
		} catch (KeyManagementException e) {
			final String errorKeyPairStoringMessage = String.format(
					"Error storing the CCM_j election key pair. [electionEventId=%s, electoralAuthorityId=%s, controlComponentId=%s]",
					electionEventId, electoralAuthorityId, controlComponentId);
			LOGGER.error(errorKeyPairStoringMessage);
			throw e;
		}

		final String keyPairStoredMessage = String.format(
				"CCM_j election key pair successfully stored. [electionEventId=%s, electoralAuthorityId=%s, controlComponentId=%s]",
				electionEventId, electoralAuthorityId, controlComponentId);
		LOGGER.info(keyPairStoredMessage);
	}

	public ElGamalPrivateKey getCcrjChoiceReturnCodesEncryptionSecretKey(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId).getCcrjChoiceReturnCodesEncryptionSecretKey();
	}

	public ElGamalPublicKey getCcrjChoiceReturnCodesEncryptionPublicKey(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId).getCcrjChoiceReturnCodesEncryptionPublicKey();
	}

	public byte[] getCcrjChoiceReturnCodesEncryptionPublicKeySignature(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId).getCcrjChoiceReturnCodesEncryptionPublicKeySignature();
	}

	public ElGamalEncryptionParameters getEncryptionParameters(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId).getEncryptionParameters();
	}

	public ElGamalPrivateKey getCcrjReturnCodesGenerationSecretKey(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId).getCcrjReturnCodesGenerationSecretKey();
	}

	public ElGamalPublicKey getCcrjReturnCodesGenerationPublicKey(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId).getCcrjReturnCodesGenerationPublicKey();
	}

	public byte[] getCcrjReturnCodesGenerationPublicKeySignature(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return getCcrjReturnCodesKeys(electionEventId, verificationCardSetId).getCcrjReturnCodesGenerationPublicKeySignature();
	}

	public X509Certificate getElectionSigningCertificate(final String electionEventId) throws KeyManagementException {
		return getElectionSigningKeys(electionEventId).certificate();
	}

	public X509Certificate[] getElectionSigningCertificateChain(final String electionEventId) throws KeyManagementException {
		return getElectionSigningKeys(electionEventId).certificateChain();
	}

	public PrivateKey getElectionSigningPrivateKey(final String electionEventId) throws KeyManagementException {
		return getElectionSigningKeys(electionEventId).privateKey();
	}

	public PublicKey getElectionSigningPublicKey(final String electionEventId) throws KeyManagementException {
		return getElectionSigningKeys(electionEventId).publicKey();
	}

	public ElGamalPrivateKey getCcmjElectionSecretKey(final String electionEventId) throws KeyManagementException {
		return getCcmjElectionKeys(electionEventId).getCcmjElectionSecretKey();
	}

	public ElGamalPublicKey getCcmjElectionPublicKey(final String electionEventId) throws KeyManagementException {
		return getCcmjElectionKeys(electionEventId).getCcmjElectionPublicKey();
	}

	public byte[] getCcmjElectionPublicKeySignature(final String electionEventId) throws KeyManagementException {
		return getCcmjElectionKeys(electionEventId).getCcmjElectionPublicKeySignature();
	}

	public X509Certificate getPlatformCACertificate() {
		checkNodeKeysActivated();

		// The existence of a non-empty certificate chain is mandatory, as the object cannot be built otherwise.
		return nodeKeys.get().caCertificateChain()[nodeKeys.get().caCertificateChain().length - 1];
	}

	public boolean hasCcrjReturnCodesKeys(final String electionEventId, final String verificationCardSetId) {
		return keysRepository.hasCcrjReturnCodesKeys(electionEventId, verificationCardSetId);
	}

	public boolean hasNodeKeysActivated() {
		return nodeKeys != null;
	}

	public boolean hasValidElectionSigningKeys(final String electionEventId, final Date validFrom, final Date validTo) throws KeyManagementException {
		checkNotNull(validFrom);
		checkNotNull(validTo);

		final X509Certificate certificate;
		try {
			certificate = getElectionSigningCertificate(electionEventId);
		} catch (KeyNotFoundException e) {
			return false;
		}

		return !certificate.getNotBefore().after(validFrom) && !certificate.getNotAfter().before(validTo);
	}

	public boolean hasValidElectionSigningKeys(final String electionEventId, final ZonedDateTime validFrom, final ZonedDateTime validTo)
			throws KeyManagementException {
		checkNotNull(validFrom);
		checkNotNull(validTo);

		return hasValidElectionSigningKeys(electionEventId, Date.from(validFrom.toInstant()), Date.from(validTo.toInstant()));
	}

	public X509Certificate nodeCACertificate() {
		checkNodeKeysActivated();

		return nodeKeys.get().caCertificate();
	}

	public PublicKey nodeLogEncryptionPublicKey() {
		return nodeKeys.get().logEncryptionPublicKey();
	}

	public PrivateKey nodeLogSigningPrivateKey() {
		checkNodeKeysActivated();

		return nodeKeys.get().logSigningPrivateKey();
	}

	@PreDestroy
	public void shutdown() {
		cache.shutdown();
	}

	@PostConstruct
	public void startup() {
		cache.startup();
	}

	void activateNodeKeys(final NodeKeys nodeKeys) {

		final PrivateKey privateKey = nodeKeys.encryptionPrivateKey();
		final PublicKey publicKey = nodeKeys.encryptionPublicKey();
		keysRepository.setEncryptionKeys(privateKey, publicKey);

		this.nodeKeys = new AtomicReference<>(nodeKeys);
	}

	public void checkNodeCAKeysMatch(final PrivateKey nodeCAPrivateKey, final PublicKey nodeCAPublicKey) throws InvalidNodeCAException {

		final byte[] bytes = nodeCAPublicKey.getEncoded();

		try {
			final byte[] signature = asymmetricService.sign(nodeCAPrivateKey, bytes);
			if (!asymmetricService.verifySignature(signature, nodeCAPublicKey, bytes)) {
				throw new InvalidNodeCAException("CCN CA keys do not match.");
			}
		} catch (GeneralCryptoLibException e) {
			throw new InvalidNodeCAException("CCN CA keys are invalid.", e);
		}
	}

	private void checkNodeKeysActivated() {
		if (!hasNodeKeysActivated()) {
			throw new IllegalStateException("Node keys are not activated.");
		}
	}

	private CcrjReturnCodesKeys getCcrjReturnCodesKeys(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		checkNotNull(electionEventId);
		checkNotNull(verificationCardSetId);

		checkNodeKeysActivated();

		CcrjReturnCodesKeys ccrjReturnCodesKeys = cache.getCcrjReturnCodesKeys(electionEventId, verificationCardSetId);
		if (ccrjReturnCodesKeys == null) {
			ccrjReturnCodesKeys = keysRepository.loadCcrjReturnCodesKeys(electionEventId, verificationCardSetId);
			cache.putCcrjReturnCodesKeys(electionEventId, verificationCardSetId, ccrjReturnCodesKeys);
		}

		return ccrjReturnCodesKeys;
	}

	private ElectionSigningKeys getElectionSigningKeys(final String electionEventId) throws KeyManagementException {
		checkNotNull(electionEventId);

		checkNodeKeysActivated();

		ElectionSigningKeys electionSigningKeys = cache.getElectionSigningKeys(electionEventId);
		if (electionSigningKeys == null) {
			electionSigningKeys = keysRepository.loadElectionSigningKeys(electionEventId);
			cache.putElectionSigningKeys(electionEventId, electionSigningKeys);
		}

		return electionSigningKeys;
	}

	private CcmjElectionKeys getCcmjElectionKeys(final String electionEventId) throws KeyManagementException {
		checkNotNull(electionEventId);
		checkNodeKeysActivated();

		CcmjElectionKeys ccmjElectionKeys = cache.getCcmjElectionKeys(electionEventId);
		if (ccmjElectionKeys == null) {
			ccmjElectionKeys = keysRepository.loadCcmjElectionKeys(electionEventId);
			cache.putCcmjElectionKeys(electionEventId, ccmjElectionKeys);
		}
		return ccmjElectionKeys;
	}

}
