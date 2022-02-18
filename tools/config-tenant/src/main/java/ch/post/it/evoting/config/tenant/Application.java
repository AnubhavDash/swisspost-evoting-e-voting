/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.tenant;

import java.security.Security;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.AbstractApplicationContext;

import ch.post.it.evoting.config.tenant.commands.ConfigurationCommandLine;

public class Application {

	private static final Logger LOGGER = LoggerFactory.getLogger(Application.class);

	public static void main(final String... args) {

		Security.addProvider(new BouncyCastleProvider());
		LOGGER.info("Added BC provider.");

		try (AbstractApplicationContext context = new AnnotationConfigApplicationContext(SpringConfig.class)) {

			final ConfigurationCommandLine engine = (ConfigurationCommandLine) context.getBean("configurationCommandLine");
			context.registerShutdownHook();

			engine.run(args);
		} catch (Exception e) {
			LOGGER.error("An error occurred during the execution of the command.", e);
			// Let the OS know the application exited abruptly.
			System.exit(-1);
		}
	}
}
