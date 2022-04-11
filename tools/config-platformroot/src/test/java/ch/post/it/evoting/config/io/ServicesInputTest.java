/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.io;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptolib.certificates.bean.CertificateParameters.Type;

class ServicesInputTest {

	private static final String JSON = "{\"AU\":[\"ENCRYPTION\",\"SIGN\"],\"EA\":[\"ENCRYPTION\"]}";

	@Test
	void testDeserialization() throws IOException {
		ServicesInput sut = new ObjectMapper().readValue(JSON, ServicesInput.class);

		assertTrue(sut.getServiceNames().contains("AU"));
		assertTrue(sut.getServiceNames().contains("EA"));

		assertTrue(sut.getServiceCertificateParameters().get("AU").contains(Type.ENCRYPTION));
		assertTrue(sut.getServiceCertificateParameters().get("AU").contains(Type.SIGN));
		assertTrue(sut.getServiceCertificateParameters().get("EA").contains(Type.ENCRYPTION));
		assertFalse(sut.getServiceCertificateParameters().get("EA").contains(Type.SIGN));
	}
}
