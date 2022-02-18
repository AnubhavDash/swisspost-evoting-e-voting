/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCElectionEvent;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionExport;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ElectionEvent;
import ch.post.it.evoting.tools.commons.utils.CollectionsUtils;

/**
 * The DCElectionEventBuilder type
 */
public class DCElectionEventBuilder {

	/**
	 * Ballot box builder
	 */
	private final DCBallotBoxesBuilder ballotBoxesBuilder = new DCBallotBoxesBuilder();

	/**
	 * Build election event
	 *
	 * @param electionEvent the election event
	 * @return the list
	 */
	public DCElectionEvent buildElectionEvent(final ElectionEvent electionEvent) {
		LogHelper.log(LogAction.DATA_CONFIG, "Building DataConfig for Election Event " + electionEvent.getAlias(), LogSeverity.DEBUG);
		return new DCElectionEvent().withAlias(electionEvent.getAlias())
				.withBallotBoxes(ballotBoxesBuilder.buildBallotBoxes(electionEvent.getBallotBoxes(), electionEvent.getVotingCardSets()));
	}

	/**
	 * Update election event.
	 *
	 * @param target         the target election event
	 * @param electionExport the election export
	 * @return the list
	 */
	public DCElectionEvent updateElectionEvent(final DCElectionEvent target, final ElectionExport electionExport) {

		LogHelper.log(LogAction.DATA_CONFIG, "Updating DataConfig for Election Event " + target.getAlias(), LogSeverity.DEBUG);

		final ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionEvent electionEvent;
		electionEvent = CollectionsUtils
				.findSingle(ee -> ee.getAlias() != null && ee.getAlias().equals(target.getAlias()), electionExport.getElectionEvents(),
						String.format("Election Event with alias %s not found in Election Export", target.getAlias()),
						String.format("Duplicate Election Event with alias %s found in Election Export", target.getAlias()));

		return target.withId(electionEvent.getId()).withBallotBoxes(ballotBoxesBuilder
				.updateBallotBoxes(target.getBallotBoxes(), electionExport.filterBallotBoxesByElectionEventId(electionEvent.getId()),
						electionExport.getVotingCardSets(), electionExport.filterBallotsByElectionEventId(electionEvent.getId())));

	}
}
