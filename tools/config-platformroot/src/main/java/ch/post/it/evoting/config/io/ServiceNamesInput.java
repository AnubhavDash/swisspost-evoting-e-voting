/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.io;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;

public class ServiceNamesInput {
	private final List<String> names;

	@JsonCreator
	public ServiceNamesInput(List<String> names) {
		this.names = names;
	}

	public List<String> getServiceNames() {
		return names;
	}
}
