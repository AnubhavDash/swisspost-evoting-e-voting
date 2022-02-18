/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.ElementNotFoundException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCElection;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Attribute;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Contest;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.EIContest;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Question;
import ch.post.it.evoting.tools.commons.utils.CollectionsUtils;

/**
 * The DCVoteBuilder type
 */
public class DCElectionBuilder {

	private final DCListBuilder listsBuilder = new DCListBuilder();

	private final DCCandidatesBuilder candidatesBuilder = new DCCandidatesBuilder();

	/**
	 * Build election
	 *
	 * @param contest
	 * @return
	 */
	public DCElection buildElection(final EIContest contest) {

		LogHelper.log(LogAction.DATA_CONFIG, "Building configuration for contest " + contest.getAlias(), LogSeverity.DEBUG);

		final DCElection election = new DCElection();
		election.setAlias(contest.getAlias());
		if (isOnlyCandidates(contest)) {
			election.setCandidates(candidatesBuilder.buildDCCandidates(contest));
		} else {
			election.setLists(listsBuilder.buildLists(contest));
		}
		election.setNumberOfSeats(getNumberOfSeats(contest));

		return election;
	}

	/**
	 * Get number of seats from questions in contest.
	 *
	 * @param contest
	 * @return
	 */
	private BigInteger getNumberOfSeats(final EIContest contest) {

		BigInteger numberOfSeats = BigInteger.ZERO;

		if (contest != null && contest.getQuestions() != null && !contest.getQuestions().isEmpty()) {
			final Optional<Question> opQ = contest.getQuestions().stream()
					.filter(q -> q.getAlias() != null && q.getAlias().equals(Constants.QUESTION_CANDIDATE)).findFirst();
			if (opQ.isPresent()) {
				numberOfSeats = new BigInteger(opQ.get().getMax());
			}
		}

		return numberOfSeats;
	}

	/**
	 * Update contest
	 *
	 * @param target
	 * @param electionExportContests
	 * @return
	 */
	public DCElection updateContest(final DCElection target, final List<Contest> electionExportContests) {

		LogHelper.log(LogAction.DATA_CONFIG, "Updating DC for contest " + target.getAlias(), LogSeverity.DEBUG);

		Contest electionExpContest = null;

		try {
			electionExpContest = CollectionsUtils
					.findSingle(contest -> contest.getAlias() != null && contest.getAlias().equals(target.getAlias()), electionExportContests,
							String.format("Contest with alias %s not found in election export", target.getAlias()),
							String.format("Duplicate Contest with alias %s found in election export", target.getAlias()));

		} catch (final ElementNotFoundException e) {
			LogHelper.log(LogAction.APP, e, LogSeverity.WARNING);
			return target;
		}

		DCElection toReturn = target;

		if (electionExpContest != null) {
			// Id
			toReturn = toReturn.withId(electionExpContest.getId());

			if (target.getCandidates() != null && !target.getCandidates().isEmpty()) {
				// Only candidates
				toReturn = toReturn.withCandidates(candidatesBuilder.updateDCCandidates(target.getCandidates(), electionExpContest));
			} else {
				// Lists&Candidates
				toReturn = toReturn.withLists(listsBuilder.updateLists(target.getLists(), electionExpContest));
			}
			// WriteIns
			final List<String> writeInsChoices = getChoiceCodeOfWriteIns(electionExpContest);
			if (writeInsChoices != null && !writeInsChoices.isEmpty()) {
				toReturn = toReturn.withWriteIns(writeInsChoices);
			}
		}

		return toReturn;
	}

	/**
	 * Get choice code of write ins.
	 *
	 * @param electionContest
	 * @return
	 */
	private List<String> getChoiceCodeOfWriteIns(final Contest electionContest) {

		List<String> choiceCodeWriteIns = null;

		if (electionContest != null && electionContest.getAttributes() != null && !electionContest.getAttributes().isEmpty()
				&& electionContest.getQuestions() != null && !electionContest.getQuestions().isEmpty() && electionContest.getOptions() != null
				&& !electionContest.getOptions().isEmpty()) {
			final Optional<Attribute> opAtt = electionContest.getAttributes().stream()
					.filter(at -> at.getAlias() != null && at.getAlias().equals(Constants.QUESTION_CANDIDATE)).findFirst();
			if (opAtt.isPresent()) {
				final Optional<ch.post.it.evoting.tools.commons.model.integration.electionExport.Question> opQ = electionContest.getQuestions().stream()
						.filter(q -> q.getAttribute() != null && q.getAttribute().equals(opAtt.get().getId())).findFirst();
				if (opQ.isPresent()) {
					choiceCodeWriteIns = electionContest.getOptions().stream()
							.filter(op -> op.getAttribute() != null && op.getAttribute().equals(opQ.get().getWriteInAttribute()))
							.map(o -> o.getRepresentation()).collect(Collectors.toList());
				}
			}
		}

		return choiceCodeWriteIns;
	}

	/**
	 * Check if contest is an only canidate contest.
	 *
	 * @param contest
	 * @return
	 */
	private boolean isOnlyCandidates(final EIContest contest) {

		boolean onlyCandidates = true;

		if (contest != null && contest.getQuestions() != null && !contest.getQuestions().isEmpty()) {
			final Optional<Question> opQ = contest.getQuestions().stream().filter(q -> q.getAlias() != null && q.getAlias().equals(Constants.QUESTION_LIST))
					.findFirst();
			if (opQ.isPresent()) {
				onlyCandidates = false;
			}
		}

		return onlyCandidates;
	}
}
