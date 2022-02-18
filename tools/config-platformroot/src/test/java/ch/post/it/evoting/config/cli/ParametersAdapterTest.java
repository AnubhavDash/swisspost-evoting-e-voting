/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

public class ParametersAdapterTest {

	private static final String OUTPUT_PATH = "target/foo";
	private static final String DUMMY_PASSWORD = "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX";
	private static final String[] lackingParams = { "-out", OUTPUT_PATH };
	private static final String[] invalidParamsNull = { "-out", OUTPUT_PATH, "-name", null };
	private static final String[] invalidParamsEmpty = { "-out", OUTPUT_PATH, "-name", "" };
	private static final String[] installPlatformParams = { "-rootca", "SOME_VALID_PATH/platformRootCA.pem", "-ser",
			"SOME_VALID_PATH/serviceCertificateParameters.json", "-password", DUMMY_PASSWORD };

	private static final String[] installTenantParams = { "-tenantid", "100", "-tenantcert", "SOME_VALID_PATH/tenantCert.pem", "-systemkeys",
			"SOME_VALID_PATH/systemKeys", "-password", DUMMY_PASSWORD };

	@Rule
	public ExpectedException exception = ExpectedException.none();

	@Test
	public void throwAnExceptionWhenLackingParams() {

		exception.expect(IllegalArgumentException.class);
		Action.GEN_ROOT.validateAndArrange(lackingParams);
	}

	@Test
	public void throwAnExceptionWhenInvalidParamsWithNull() {

		exception.expect(IllegalArgumentException.class);
		Action.GEN_ROOT.validateAndArrange(invalidParamsNull);
	}

	@Test
	public void throwAnExceptionWhenInvalidEmptyParams() {

		exception.expect(IllegalArgumentException.class);
		Action.GEN_ROOT.validateAndArrange(invalidParamsEmpty);
	}

	@Test
	public void whenCorrectParametersForPlatformInstallationThenOk() {

		Action.INSTALL_PLATFORM.validateAndArrange(installPlatformParams);
	}

	@Test
	public void whenCorrectParametersForTenantInstallationThenOk() {

		Action.INSTALL_TENANT.validateAndArrange(installTenantParams);
	}
}
