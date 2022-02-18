/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import java.util.Map;

import org.junit.BeforeClass;
import org.junit.Test;

import ch.post.it.evoting.config.install.PlatformDataUploader;
import ch.post.it.evoting.domain.election.model.platform.PlatformInstallationData;

import mockit.Expectations;
import mockit.Mocked;

public class InstallPlatformCommandTest {

	private static final String PASSWORD = "password";

	private static Map<String, String> params2valuesForPlatformRoot;

	private static Map<String, String> params2valuesForPlatformRootWithExternalCa;

	private static InstallPlatformCommand installPlatformCommand;

	@BeforeClass
	public static void setUp() {

		String PLATFORM_ROOT_CA_PATH = "src/test/resources/testMaterial/platformRoot/swisspostRootCA.pem";
		String SERVICES_PATH = "src/test/resources/serviceCertificateParameters.json";
		String[] inputParamsForOnlyPlatformRoot = { "-rootca", PLATFORM_ROOT_CA_PATH, "-ser", SERVICES_PATH, "-password", PASSWORD };
		params2valuesForPlatformRoot = Action.INSTALL_PLATFORM.validateAndArrange(inputParamsForOnlyPlatformRoot);

		String PLATFORM_ROOT_ISSUER_CA_PATH = "src/test/resources/testMaterial/platformRoot/swisspostRootCA.pem";
		String[] inputParams = { "-rootca", PLATFORM_ROOT_CA_PATH, "-rootcaissuer", PLATFORM_ROOT_ISSUER_CA_PATH, "-ser", SERVICES_PATH, "-password",
				PASSWORD };
		params2valuesForPlatformRootWithExternalCa = Action.INSTALL_PLATFORM.validateAndArrange(inputParams);
	}

	@Test
	public void installPlatformToContexts(
			@Mocked
			final PlatformDataUploader platformDataUploader) {

		installPlatformCommand = new InstallPlatformCommand();

		new Expectations() {
			{
				platformDataUploader.upload("AU", (PlatformInstallationData) any, PASSWORD);
				result = true;
				times = 1;

				platformDataUploader.upload("EI", (PlatformInstallationData) any, PASSWORD);
				result = true;
				times = 1;

				platformDataUploader.upload("VM", (PlatformInstallationData) any, PASSWORD);
				result = true;
				times = 1;

				platformDataUploader.upload("VV", (PlatformInstallationData) any, PASSWORD);
				result = true;
				times = 1;

				platformDataUploader.upload("VW", (PlatformInstallationData) any, PASSWORD);
				result = true;
				times = 1;

				platformDataUploader.upload("CR", (PlatformInstallationData) any, PASSWORD);
				result = true;
				times = 1;
			}
		};

		installPlatformCommand.execute(params2valuesForPlatformRoot);
	}

	@Test
	public void installPlatformToContextsWithExternalRoot(
			@Mocked
			final PlatformDataUploader platformDataUploader) {

		installPlatformCommand = new InstallPlatformCommand();

		new Expectations() {
			{
				platformDataUploader.upload("AU", (PlatformInstallationData) any, PASSWORD);
				result = true;
				times = 1;

				platformDataUploader.upload("EI", (PlatformInstallationData) any, PASSWORD);
				result = true;
				times = 1;

				platformDataUploader.upload("VM", (PlatformInstallationData) any, PASSWORD);
				result = true;
				times = 1;

				platformDataUploader.upload("VV", (PlatformInstallationData) any, PASSWORD);
				result = true;
				times = 1;

				platformDataUploader.upload("VW", (PlatformInstallationData) any, PASSWORD);
				result = true;
				times = 1;

				platformDataUploader.upload("CR", (PlatformInstallationData) any, PASSWORD);
				result = true;
				times = 1;
			}
		};

		installPlatformCommand.execute(params2valuesForPlatformRootWithExternalCa);
	}
}
