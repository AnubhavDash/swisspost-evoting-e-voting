/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import java.util.Set;

import ch.post.it.evoting.config.io.ServicesInput;

public class JsonServiceNamesProvider implements IServiceNamesProvider<ServicesInput> {

	@Override
	public Set<String> getServiceNames(final ServicesInput input) {
		return input.getServiceNames();
	}
}
