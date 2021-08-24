/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;

import org.bouncycastle.operator.ContentVerifierProvider;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentVerifierProviderBuilder;
import org.bouncycastle.pkcs.PKCSException;
import org.bouncycastle.pkcs.jcajce.JcaPKCS10CertificationRequest;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.certificates.utils.PemUtils;
import ch.post.it.evoting.tools.commons.exception.CSRLoaderException;

public class CSRLoader {

	private CSRLoader() {
	}

	public static JcaPKCS10CertificationRequest getCSRFromPEM(final Path tenantCSRPath) {

		try {
			JcaPKCS10CertificationRequest csr = PemUtils
					.certificateSigningRequestFromPem(new String(Files.readAllBytes(tenantCSRPath), StandardCharsets.UTF_8));
			PublicKey tenantPublicKey = csr.getPublicKey();
			final ContentVerifierProvider verifierProvider = new JcaContentVerifierProviderBuilder().build(tenantPublicKey);

			if (!csr.isSignatureValid(verifierProvider)) {
				throw new CSRLoaderException("CSR was tampered and the signature could not be verified");
			}

			return csr;
		} catch (IOException | GeneralCryptoLibException e) {
			throw new CSRLoaderException("CSR could not be loaded", e);
		} catch (InvalidKeyException | NoSuchAlgorithmException e) {
			throw new CSRLoaderException("CSR could not get the public key from the CSR", e);
		} catch (OperatorCreationException | PKCSException e) {
			throw new CSRLoaderException("An error occurred while verifying the signature of the CSR", e);
		}
	}
}
