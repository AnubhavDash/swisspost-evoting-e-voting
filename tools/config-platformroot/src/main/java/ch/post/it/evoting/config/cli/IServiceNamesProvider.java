/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import java.util.Set;

public interface IServiceNamesProvider<T> {

	Set<String> getServiceNames(T params);
}
