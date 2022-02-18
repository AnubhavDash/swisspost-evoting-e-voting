/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import ch.post.it.evoting.config.commons.exception.CommandFactoryException;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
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

	public CommandFactory() throws GeneralCryptoLibException {
		primitivesService = new PrimitivesService();
		keyStoreService = new ExtendedKeyStoreService();
	}

	/**
	 * Creates a {@code Command} based on the given {@code Action}.
	 */
	public Command create(final Action action) throws GeneralCryptoLibException {

		switch (action) {
		case GEN_ROOT:
			return new GenerateCommand();
		case CERT_TENANT:
			return new CertificateCommand();
		case GEN_SYSTEM_KEYS:
			return new GenerateSystemKeysCommand(primitivesService, keyStoreService);
		case GEN_CCN_KEYS:
			return new GenerateControlComponentNodeCertsAndKeys(primitivesService, keyStoreService);
		case INSTALL_PLATFORM:
			return new InstallPlatformCommand();
		case INSTALL_TENANT:
			return new InstallTenantCommand();
		case INSTALL_TENANT_BY_SERVICE:
			return new InstallTenantPerServiceCommand();
		default:
			throw new CommandFactoryException("The command introduced is not valid.");
		}
	}
}
