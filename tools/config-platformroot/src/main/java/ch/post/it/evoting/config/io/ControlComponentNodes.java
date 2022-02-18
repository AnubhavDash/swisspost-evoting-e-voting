/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.io;

import java.util.List;

/**
 * Encapsulates the list of nodes for which keys and certificates should be generated.
 */
public final class ControlComponentNodes {

	private List<String> nodes;

	/**
	 * @return the list of nodes.
	 */
	public List<String> getNodes() {
		return nodes;
	}

	/**
	 * @param nodes the list of nodes.
	 */
	public void setNodes(final List<String> nodes) {
		this.nodes = nodes;
	}
}
