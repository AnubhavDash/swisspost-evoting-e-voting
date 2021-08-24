/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig;

/**
 * The class DCContestType
 */
public enum DCContestType {
	/**
	 * The Dd contest.
	 */
	dd_contest("Direct Democracy"),
	/**
	 * The Pr contest.
	 */
	pr_contest("Proportional Representation"),
	/**
	 * The Pf contest.
	 */
	pf_contest("Prefet Election");

	private String name;

	/**
	 * Instantiates a new Rcc contest type.
	 *
	 * @param name the name
	 */
	DCContestType(String name) {
		this.name = name;
	}

	/**
	 * Gets name.
	 *
	 * @return the name
	 */
	public String getName() {
		return name;
	}
}
