/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCCountingCircle;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCDomainOfInfluence;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Contest;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.BallotBoxCCWrapper;

/**
 * The DCCountingCirclesBuilder type
 */
public class DCCountingCirclesBuilder {

	/**
	 * Domain of influence builder
	 */
	private final DCDomainOfInfluenceBuilder doiBuilder = new DCDomainOfInfluenceBuilder();

	/**
	 * Build counting circles list.
	 *
	 * @param countingCircles the counting circles
	 * @return the list
	 */
	public List<DCCountingCircle> buildCountingCircles(final List<BallotBoxCCWrapper> countingCircles) {

		final List<DCCountingCircle> ccList = new ArrayList<>();

		for (final BallotBoxCCWrapper ccWrapper : countingCircles) {
			ccList.add(buildCountingCircle(ccWrapper));
		}

		return ccList;
	}

	/**
	 * Method to build a counting circle
	 *
	 * @param entry ballotbox wrapper
	 * @return the counting circle
	 */
	private DCCountingCircle buildCountingCircle(final BallotBoxCCWrapper entry) {
		LogHelper.log(LogAction.DATA_CONFIG, "Building DC for Counting Circle " + entry.getCountingCircleId(), LogSeverity.DEBUG);

		final DCCountingCircle dcCountingCircle = new DCCountingCircle().withId(entry.getCountingCircleId());
		final DCDomainOfInfluence doi = doiBuilder.buildDomainOfInfluence(entry);
		final List<DCDomainOfInfluence> doiList = new ArrayList<DCDomainOfInfluence>();
		doiList.add(doi);
		dcCountingCircle.setDomainOfInfluence(doiList);

		return dcCountingCircle;

	}

	/**
	 * Update counting circles list.
	 *
	 * @param targetCountingCircles  the target counting circles
	 * @param electionExportContests the election export contests
	 * @return the list
	 */
	public List<DCCountingCircle> updateCountingCircles(final List<DCCountingCircle> targetCountingCircles, final List<Contest> electionExportContests) {
		return targetCountingCircles.stream().map(target -> updateCountingCircle(target, electionExportContests)).collect(Collectors.toList());
	}

	/**
	 * Method to update the contests of a counting circle
	 *
	 * @param target                 counting circle to update
	 * @param electionExportContests list of contests
	 * @return the updated counting circle
	 */
	private DCCountingCircle updateCountingCircle(final DCCountingCircle target, final List<Contest> electionExportContests) {
		LogHelper.log(LogAction.DATA_CONFIG, "Updating DC for Counting Circle " + target.getId(), LogSeverity.DEBUG);
		return target.withDomainOfInfluence(doiBuilder.updateDoiList(target.getDomainOfInfluence(), electionExportContests));
	}
}
