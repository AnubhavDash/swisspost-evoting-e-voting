/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.cli;

import java.util.Map;

public interface Command {

	void execute(Map<String, String> params2values);
}
