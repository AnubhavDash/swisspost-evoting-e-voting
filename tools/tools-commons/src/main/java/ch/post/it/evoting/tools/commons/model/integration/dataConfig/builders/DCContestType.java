/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

/**
 * The enum DCContestType type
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
	 * Pf contest rcc contest type.
	 */
	pf_contest("Prefet");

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
