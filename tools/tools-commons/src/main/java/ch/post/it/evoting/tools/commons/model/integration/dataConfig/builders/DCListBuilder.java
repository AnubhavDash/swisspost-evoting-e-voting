/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCList;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Contest;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Option;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Attribute;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.EIContest;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ExtraDataTypes;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Question;

/**
 * The RCCPRListsBuilder type
 */
public class DCListBuilder {

	private final DCCandidatePositionBuilder candidatePositionBuilder = new DCCandidatePositionBuilder();

	/**
	 * Build lists list.
	 *
	 * @param contest
	 * @return the list
	 */
	public List<DCList> buildLists(final EIContest contest) {

		final List<DCList> dcLists = new ArrayList<>();

		if (contest != null && contest.getAttributes() != null && !contest.getAttributes().isEmpty()) {
			for (final Attribute list : contest.getAttributes()) {
				dcLists.add(buildList(list, contest.getQuestions(), contest.getExtraDataTypes()));
			}
		}

		if (contest != null && contest.getQuestions() != null && !contest.getQuestions().isEmpty()) {
			final DCList blankList = buildBlankList(contest.getQuestions());
			if (blankList != null) {
				dcLists.add(blankList);
			}
		}

		return dcLists;
	}

	/**
	 * This method builds a list.
	 *
	 * @param eiList
	 * @param questions
	 * @return
	 */
	private DCList buildList(final Attribute eiList, final List<Question> questions, final ExtraDataTypes extraDataTypes) {
		LogHelper.log(LogAction.DATA_CONFIG, "Building DC for List " + eiList.getAlias(), LogSeverity.DEBUG);

		boolean isBlank = false;
		if (questions != null && !questions.isEmpty()) {
			for (final Question q : questions) {
				if (q.getAlias().equals(Constants.QUESTION_LIST) && q.getBlankAlias() != null && q.getBlankAlias().equals(eiList.getAlias())) {
					isBlank = true;
				}
			}
		}

		return new DCList().withAlias(eiList.getAlias()).withIsBlank(isBlank)
				.withCandidatePositions(candidatePositionBuilder.buildCandidatePositions(eiList.getChildren(), questions, extraDataTypes));

	}

	/**
	 * This method builds the blank list.
	 *
	 * @param questions
	 * @return
	 */
	private DCList buildBlankList(final List<Question> questions) {
		LogHelper.log(LogAction.DATA_CONFIG, "Building DC for blank list", LogSeverity.DEBUG);

		DCList blankList = null;

		if (questions != null && !questions.isEmpty()) {

			final Optional<Question> opQ = questions.stream()
					.filter(q -> q.getAlias() != null && q.getAlias().equals(Constants.QUESTION_LIST) && q.getBlankAlias() != null).findFirst();

			if (opQ.isPresent()) {
				blankList = new DCList();
				blankList.setAlias(opQ.get().getBlankAlias());
				blankList.isBlank(true);
				blankList.setCandidatePositions(candidatePositionBuilder.buildBlankCandidateList(opQ.get()));
			}
		}

		return blankList;
	}

	/**
	 * Update lists list.
	 *
	 * @param targetLists        the target lists
	 * @param electionExpContest the election exp contest
	 * @return the list
	 */
	public List<DCList> updateLists(final List<DCList> targetLists, final Contest electionExpContest) {

		final List<DCList> updatedLists = new ArrayList<>();

		if (targetLists != null && !targetLists.isEmpty()) {
			for (final DCList target : targetLists) {
				if (target.isBlank()) {
					updatedLists.add(updateBlankList(target, electionExpContest));
				} else {
					updatedLists.add(updateList(target, electionExpContest));
				}
			}
		}

		return updatedLists;
	}

	/**
	 * Update a list.
	 *
	 * @param target
	 * @param electionExpContest
	 * @return
	 */
	public DCList updateList(final DCList target, final Contest electionExpContest) {
		LogHelper.log(LogAction.DATA_CONFIG, "Updating DC for list " + target.getAlias(), LogSeverity.DEBUG);

		// Search in attributes
		final Optional<ch.post.it.evoting.tools.commons.model.integration.electionExport.Attribute> opAtt = electionExpContest.getAttributes().stream()
				.filter(att -> att.getAlias() != null && att.getAlias().equals(target.getAlias())).findFirst();
		// Search in option
		if (opAtt.isPresent()) {
			final Optional<Option> opOption = electionExpContest.getOptions().stream()
					.filter(op -> op.getAttribute() != null && op.getAttribute().equals(opAtt.get().getId())).findFirst();
			// Update target with found prime numbers
			if (opOption.isPresent()) {
				return target.withPrimeNumber(new BigInteger(opOption.get().getRepresentation())).withCandidatePositions(
						candidatePositionBuilder.updateCandidatePositions(target.getCandidatePositions(), electionExpContest));
			} else {
				LogHelper.log(LogAction.DATA_CONFIG, "Option with attribute " + opAtt.get() + " not found in election_config.json",
						LogSeverity.WARNING);
			}
		} else {
			LogHelper.log(LogAction.DATA_CONFIG, "Attribute " + target.getAlias() + " not found in election_config.json", LogSeverity.WARNING);
		}

		return target;
	}

	/**
	 * Update blank list.
	 *
	 * @param target
	 * @param electionExpContest
	 * @return
	 */
	private DCList updateBlankList(final DCList target, final Contest electionExpContest) {

		// Search in attributes
		final Optional<ch.post.it.evoting.tools.commons.model.integration.electionExport.Attribute> opAtt = electionExpContest.getAttributes().stream()
				.filter(att -> att.getAlias() != null && att.getAlias().equals(Constants.QUESTION_LIST)).findFirst();
		// Search in questions
		if (opAtt.isPresent()) {
			final Optional<ch.post.it.evoting.tools.commons.model.integration.electionExport.Question> opQ = electionExpContest.getQuestions().stream()
					.filter(q -> q.getAttribute() != null && q.getAttribute().equals(opAtt.get().getId())).findFirst();
			// Search in options
			if (opQ.isPresent()) {
				final Optional<Option> opOption = electionExpContest.getOptions().stream()
						.filter(op -> op.getAttribute() != null && op.getAttribute().equals(opQ.get().getBlankAttribute())).findFirst();
				return target.withPrimeNumber(new BigInteger(opOption.get().getRepresentation())).withCandidatePositions(
						candidatePositionBuilder.updateBlankCandidatePositions(target.getCandidatePositions(), electionExpContest));
			}
		}
		return target;
	}
}
