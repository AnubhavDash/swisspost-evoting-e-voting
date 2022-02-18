/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.exception.ElementNotFoundException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCBallotBox;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCCountingCircle;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCDomainOfInfluence;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Ballot;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.BallotBox;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.VotingCardSet;
import ch.post.it.evoting.tools.commons.utils.CollectionsUtils;

/**
 * The DCBallotBoxesBuilder type
 */
public class DCBallotBoxesBuilder {

	/**
	 * Counting circle builder
	 */
	private final DCCountingCirclesBuilder countingCirclesBuilder = new DCCountingCirclesBuilder();

	/**
	 * Build ballot boxes list.
	 *
	 * @param ballotBoxes the ballot boxes
	 * @return the list
	 */
	public List<DCBallotBox> buildBallotBoxes(final List<BallotBox> ballotBoxes, final List<VotingCardSet> votingCardSets) {

		final List<DCBallotBox> bbList = new ArrayList<>();

		// For each vcs there will be a ballot box with the number of vc of the
		// vcs
		for (final VotingCardSet vcs : votingCardSets) {
			for (final BallotBox bb : ballotBoxes) {
				if (bb.getEntityId().equals(vcs.getBallotBox().getEntityId())) {

					bbList.add(buildBallotBox(bb, vcs.getAlias(), BigInteger.valueOf(vcs.getNumberOfVotingCardsToGenerate())));
				}
			}
		}

		return bbList;
	}

	private DCBallotBox buildBallotBox(final BallotBox ballotBox, final String vcsAlias, final BigInteger vcsGenerated) {
		LogHelper.log(LogAction.DATA_CONFIG, "Building DataConfig for Ballot Box " + ballotBox.getAlias(), LogSeverity.DEBUG);

		final DCBallotBox dcBallotBox = new DCBallotBox().withAlias(ballotBox.getAlias()).withAuthId(ballotBox.getEntityId()).withVcsAlias(vcsAlias)
				.withVotingCardsGenerated(vcsGenerated);

		final List<DCCountingCircle> dcCountingCircles = countingCirclesBuilder.buildCountingCircles(ballotBox.getCountingCirclesList());

		final List<DCCountingCircle> notRepeatedCC = mergeCountingCircleList(dcCountingCircles);
		dcBallotBox.setCountingCircles(notRepeatedCC);

		return dcBallotBox;
	}

	/**
	 * Update ballot boxes list.
	 *
	 * @param targetBallotBoxes         the target ballot boxes
	 * @param electionExportBallotBoxes the election export ballot boxes
	 * @param electionExportBallots     the election export ballots
	 * @return the list
	 */
	public List<DCBallotBox> updateBallotBoxes(final List<DCBallotBox> targetBallotBoxes,
			final List<ch.post.it.evoting.tools.commons.model.integration.electionExport.BallotBox> electionExportBallotBoxes,
			final List<ch.post.it.evoting.tools.commons.model.integration.electionExport.VotingCardSet> votingCardSets,
			final List<Ballot> electionExportBallots) {
		return targetBallotBoxes.stream().map(target -> updateBallotBox(target, electionExportBallotBoxes, votingCardSets, electionExportBallots))
				.collect(Collectors.toList());
	}

	/**
	 * Update BallotBox
	 *
	 * @param target                    the ballotbox to update
	 * @param electionExportBallotBoxes the list of ballotboxes
	 * @param electionExportBallots     the list of ballots
	 * @return updated ballobox
	 */
	private DCBallotBox updateBallotBox(final DCBallotBox target,
			final List<ch.post.it.evoting.tools.commons.model.integration.electionExport.BallotBox> electionExportBallotBoxes,
			final List<ch.post.it.evoting.tools.commons.model.integration.electionExport.VotingCardSet> votingCardSets,
			final List<Ballot> electionExportBallots) {
		LogHelper.log(LogAction.DATA_CONFIG, "Updating DC for Ballot Box " + target.getAlias(), LogSeverity.DEBUG);

		final ch.post.it.evoting.tools.commons.model.integration.electionExport.BallotBox bbEE;
		final Ballot ballot;
		final ch.post.it.evoting.tools.commons.model.integration.electionExport.VotingCardSet votingCardSet;

		try {
			bbEE = CollectionsUtils.findSingle(bb -> bb.getAlias() != null && bb.getAlias().equals(target.getAlias()), electionExportBallotBoxes,
					String.format("BallotBox with alias %s not found in election export", target.getAlias()),
					String.format("Duplicate BallotBox with alias %s found in election export", target.getAlias()));
			ballot = CollectionsUtils.findSingle(b -> b.getId() != null && b.getId().equals(bbEE.getBallot().getId()), electionExportBallots,
					String.format("Ballot with id %s not found in election export", bbEE.getBallot().getId()),
					String.format("Duplicate Ballot with alias %s found in election export", target.getAlias()));

			// Find voting card set for ballot box
			votingCardSet = CollectionsUtils
					.findSingle(vcs -> vcs.getBallotBox().getId() != null && vcs.getBallotBox().getId().equals(bbEE.getId()), votingCardSets,
							String.format("Voting cards set for ballot box %s not found in election export", bbEE.getId()),
							String.format("Duplicate voting card set for ballot box %s found in election export", bbEE.getId()));

		} catch (final ElementNotFoundException e) {
			LogHelper.log(LogAction.APP, e, LogSeverity.WARNING);
			return target;
		}

		return target.withId(bbEE.getId()).withVcsId(votingCardSet.getId())
				.withCountingCircles(countingCirclesBuilder.updateCountingCircles(target.getCountingCircles(), ballot.getContests()));
	}

	/**
	 * Get a list of counting circles without repeated counting circle in it.
	 *
	 * @param dcCCList
	 * @return
	 */
	private List<DCCountingCircle> mergeCountingCircleList(final List<DCCountingCircle> dcCCList) {

		List<DCCountingCircle> mergedList = null;

		if (dcCCList != null && !dcCCList.isEmpty()) {
			mergedList = new ArrayList<DCCountingCircle>();

			for (final DCCountingCircle cc : dcCCList) {

				if (!ccExistsInMergedList(mergedList, cc.getId())) {
					//Get a list of repeated counting circle
					final List<DCCountingCircle> subList = getSubListCountingCirclesWithId(cc.getId(), dcCCList);
					//When 1 repeated, there is only one element and it's not necessary merge the list
					if (subList != null && !subList.isEmpty() && subList.size() == 1) {
						mergedList.add(cc);
						//When more than 1 exists, then merge all counting circle in one 
					} else if (subList != null && !subList.isEmpty() && subList.size() > 1) {
						final DCCountingCircle mergedCC = mergeInOneCountingCircle(subList, cc.getId());
						mergedList.add(mergedCC);
					}
				}
			}
		}

		return mergedList;
	}

	/**
	 * Get a list of counting circles with the same id.
	 *
	 * @param ccId
	 * @param ccList
	 * @return
	 */
	private List<DCCountingCircle> getSubListCountingCirclesWithId(final String ccId, final List<DCCountingCircle> ccList) {

		List<DCCountingCircle> subList = null;

		if (ccId != null && ccList != null && !ccList.isEmpty()) {
			subList = ccList.stream().filter(cc -> cc.getId().equals(ccId)).collect(Collectors.toList());
		}

		return subList;
	}

	/**
	 * Merge a list of counting circles in one joining the domain of influence list.
	 *
	 * @param ccList
	 * @return
	 */
	private DCCountingCircle mergeInOneCountingCircle(final List<DCCountingCircle> ccList, final String ccId) {

		DCCountingCircle mergedCountingCircle = null;

		if (ccList != null && !ccList.isEmpty()) {
			mergedCountingCircle = new DCCountingCircle();
			// Set Id of counting circle
			mergedCountingCircle.setId(ccId);

			// Merge DoiList
			final List<DCDomainOfInfluence> doiList = new ArrayList<DCDomainOfInfluence>();
			for (final DCCountingCircle cc : ccList) {
				doiList.addAll(cc.getDomainOfInfluence());
			}
			mergedCountingCircle.setDomainOfInfluence(doiList);
		}

		return mergedCountingCircle;
	}

	/**
	 * Check if cc is already in the given list.
	 *
	 * @param ccList
	 * @param ccId
	 * @return
	 */
	private boolean ccExistsInMergedList(final List<DCCountingCircle> ccList, final String ccId) {

		boolean existsInMergedList = false;

		if (ccId != null && ccList != null && !ccList.isEmpty()) {
			final Optional<DCCountingCircle> optional = ccList.stream().filter(cc -> cc.getId().equals(ccId)).findFirst();
			if (optional.isPresent()) {
				existsInMergedList = true;
			}
		}

		return existsInMergedList;
	}

}
