/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.commons;

import static com.google.common.base.Preconditions.checkNotNull;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptolib.api.asymmetric.AsymmetricServiceAPI;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.certificates.utils.CertificateChainValidator;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.domain.election.model.messaging.PayloadSignatureException;
import ch.post.it.evoting.domain.election.model.messaging.PayloadVerificationException;


@Service
public class CryptolibPayloadSignatureService {

	private static final Logger LOGGER = LoggerFactory.getLogger(CryptolibPayloadSignatureService.class);

	private final AsymmetricServiceAPI asymmetricService;
	private final HashService hashService;

	@Autowired
	public CryptolibPayloadSignatureService(final AsymmetricServiceAPI asymmetricService,final HashService hashService) {
		this.asymmetricService = checkNotNull(asymmetricService);
		this.hashService = checkNotNull(hashService);
	}

	public CryptoPrimitivesPayloadSignature sign(final SignedPayload payload, final PrivateKey signingKey, final X509Certificate[] certificateChain)
			throws PayloadSignatureException {

		checkNotNull(payload);
		checkNotNull(signingKey);
		checkNotNull(certificateChain);

		final byte[] signature;
		try {
			final byte[] payloadHash = hashService.recursiveHash(payload);
			signature = asymmetricService.sign(signingKey, payloadHash);
		} catch (final GeneralCryptoLibException e) {
			throw new PayloadSignatureException("Failed to sign payload hash: " + e.getMessage());
		}

		payload.setSignature(new CryptoPrimitivesPayloadSignature(signature, certificateChain));

		return payload.getSignature();
	}

	public boolean verify(final CryptoPrimitivesPayloadSignature signature, final X509Certificate platformRootCA, final byte[] payloadHash)
			throws PayloadVerificationException {

		checkNotNull(signature);
		checkNotNull(payloadHash);

		final X509Certificate[] certificateChain = signature.getCertificateChain();

		try {
			// Verify certificate chain
			if (!CertificateChainValidator.isCertificateChainValid(certificateChain, platformRootCA)) {
				LOGGER.warn("Untrusted certificate chain.");
				return false;
			}

			// Verify signature
			final PublicKey publicKey = certificateChain[0].getPublicKey();

			return asymmetricService.verifySignature(signature.getSignatureContents(), publicKey, payloadHash);
		} catch (final GeneralCryptoLibException e) {
			throw new PayloadVerificationException(e);
		}
	}

}
