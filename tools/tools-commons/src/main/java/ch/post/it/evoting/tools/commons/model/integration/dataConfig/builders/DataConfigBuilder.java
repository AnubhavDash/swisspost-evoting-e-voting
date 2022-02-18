/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DataConfig;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionExport;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ElectionImport;

/**
 * The DataConfigBuilder type
 */
public class DataConfigBuilder {

	/**
	 * The Election event builder.
	 */
	DCElectionEventBuilder electionEventBuilder = new DCElectionEventBuilder();

	/**
	 * Build configuration.
	 *
	 * @param electionImport the election import
	 * @return the configuration
	 */
	public DataConfig build(final ElectionImport electionImport) {

		// An election import will have only 1 election event
		return new DataConfig().withElectionEvent(electionEventBuilder.buildElectionEvent(electionImport.getElectionEvents().get(0)));

	}

	/**
	 * Update results counter config.
	 *
	 * @param targetRCCConfig the target rcc config
	 * @param electionExport  the election export
	 * @return the results counter config
	 */
	public DataConfig update(final DataConfig targetRCCConfig, final ElectionExport electionExport) {
		return targetRCCConfig.withElectionEvent(electionEventBuilder.updateElectionEvent(targetRCCConfig.getElectionEvent(), electionExport));
	}
}
