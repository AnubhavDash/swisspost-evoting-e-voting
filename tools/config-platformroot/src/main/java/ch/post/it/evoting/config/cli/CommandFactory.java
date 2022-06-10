/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import ch.post.it.evoting.config.commons.exception.CommandFactoryException;
import ch.post.it.evoting.cryptolib.api.extendedkeystore.KeyStoreService;
import ch.post.it.evoting.cryptolib.api.primitives.PrimitivesServiceAPI;
import ch.post.it.evoting.cryptolib.extendedkeystore.service.ExtendedKeyStoreService;
import ch.post.it.evoting.cryptolib.primitives.service.PrimitivesService;

/**
 * Creates commands that can be executed by the Platform Root user.
 */
public class CommandFactory {

	private final PrimitivesServiceAPI primitivesService;

	private final KeyStoreService keyStoreService;

	public CommandFactory() {
		primitivesService = new PrimitivesService();
		keyStoreService = new ExtendedKeyStoreService();
	}

	/**
	 * Creates a {@code Command} based on the given {@code Action}.
	 */
	public Command create(final Action action) {

		return switch (action) {
			case GEN_ROOT -> new GenerateCommand();
			case CERT_TENANT -> new CertificateCommand();
			case GEN_SYSTEM_KEYS -> new GenerateSystemKeysCommand(primitivesService, keyStoreService);
			case INSTALL_PLATFORM -> new InstallPlatformCommand();
			case INSTALL_TENANT -> new InstallTenantCommand();
			case INSTALL_TENANT_BY_SERVICE -> new InstallTenantPerServiceCommand();
			default -> throw new CommandFactoryException("The command introduced is not valid.");
		};
	}
}
