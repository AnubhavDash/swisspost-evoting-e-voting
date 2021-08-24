/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.io;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;

import org.junit.Test;

import ch.post.it.evoting.cryptolib.certificates.bean.CertificateParameters.Type;
import ch.post.it.evoting.sdm.utils.ConfigObjectMapper;

public class ServicesInputTest {

	private static final String JSON = "{\"AU\":[\"ENCRYPTION\",\"SIGN\"],\"EA\":[\"ENCRYPTION\"]}";

	@Test
	public void testDeserialization() throws IOException {
		ConfigObjectMapper com = new ConfigObjectMapper();
		ServicesInput sut = com.fromJSONToJava(JSON, ServicesInput.class);

		assertTrue(sut.getServiceNames().contains("AU"));
		assertTrue(sut.getServiceNames().contains("EA"));

		assertTrue(sut.getServiceCertificateParameters().get("AU").contains(Type.ENCRYPTION));
		assertTrue(sut.getServiceCertificateParameters().get("AU").contains(Type.SIGN));
		assertTrue(sut.getServiceCertificateParameters().get("EA").contains(Type.ENCRYPTION));
		assertFalse(sut.getServiceCertificateParameters().get("EA").contains(Type.SIGN));
	}
}
