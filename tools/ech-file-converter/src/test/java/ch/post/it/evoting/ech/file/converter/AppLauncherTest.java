/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.file.converter;

import ch.post.it.evoting.tools.commons.utils.signature.VerifierMetadata;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierP7;
import org.apache.log4j.*;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Junit test for AppLauncher
 */
public class AppLauncherTest {

	static final String TARGET_RESOURCES_PATH = "target/test-classes";

	static VerifierMetadata verifierMd;

	static VerifierP7 verifierP7;

	static String electionExportPath;

	static String caPath;

	static String platformPath;

	static String tenantPath;

	static String csrPath;

	static List<String> chainPath;

	static String privateKey;

	ByteArrayOutputStream out;

	Logger errorLogger;

	Logger successLogger;

	@BeforeClass
	public static void initialize() throws IOException {

		verifierMd = new VerifierMetadata();
		verifierP7 = new VerifierP7();

		electionExportPath = Paths.get(TARGET_RESOURCES_PATH, "input/elections_config.json").toString();
		caPath = Paths.get(TARGET_RESOURCES_PATH, "input/trustedCA.pem").toString();
		csrPath = Paths.get(TARGET_RESOURCES_PATH, "input/csr").toString();
		platformPath = Paths.get(TARGET_RESOURCES_PATH, "input/platformRootCA.pem").toString();
		tenantPath = Paths.get(TARGET_RESOURCES_PATH, "input/tenant_100.pem").toString();
		chainPath = new ArrayList<>();
		chainPath.add(tenantPath);
		chainPath.add(platformPath);

        privateKey = Files.readString(Paths.get(TARGET_RESOURCES_PATH, "input/csr/privateKey.pem"));
	}

    @Before
    public void setUp() {

        out = new ByteArrayOutputStream();
        Layout layout = new PatternLayout("%m");
        System.setProperty("logPath", "logs/test");
        errorLogger = Logger.getLogger("ERROR_LOGGER");
        successLogger = Logger.getLogger("STD_LOGGER");
        Appender appender = new WriterAppender(layout, out);
        errorLogger.addAppender(appender);
        successLogger.addAppender(appender);
    }

	@Test
	public void testHelp() {

		List<String> args = new ArrayList<>();
		args.add("--help");

        AppLauncher.main(args.toArray(new String[0]));
	}

}
