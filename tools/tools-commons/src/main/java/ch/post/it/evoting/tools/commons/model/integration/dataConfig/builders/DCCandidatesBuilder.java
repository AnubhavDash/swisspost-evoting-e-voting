/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCCandidate;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.utils.CandidateUtils;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Contest;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Option;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Attribute;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.EIContest;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Question;

public class DCCandidatesBuilder {

	/**
	 * Build DCCandidates.
	 *
	 * @param contest
	 * @return
	 */
	public List<DCCandidate> buildDCCandidates(final EIContest contest) {

		LogHelper.log(LogAction.DATA_CONFIG, "Building DC Candidates for only candidates", LogSeverity.DEBUG);

		final List<DCCandidate> dcCandidates = new ArrayList<>();

		if (contest != null && contest.getAttributes() != null && !contest.getAttributes().isEmpty()) {

			contest.getAttributes().forEach(att -> {
				final DCCandidate dcCandidate = buildCandidate(att);
				dcCandidates.add(dcCandidate);
			});

			final List<DCCandidate> blankList = buildBlankCandidates(contest.getQuestions());
			if (!blankList.isEmpty()) {
				dcCandidates.addAll(blankList);
			}
		}

		return dcCandidates;
	}

	/**
	 * Build a candidate from attributes properties.
	 *
	 * @param attribute
	 * @return
	 */
	public DCCandidate buildCandidate(final Attribute attribute) {
		LogHelper.log(LogAction.DATA_CONFIG, "Building DC Candidate: " + attribute.getAlias(), LogSeverity.DEBUG);

		final DCCandidate dcCandidate = new DCCandidate();

		// Check if the attribute is a created list for only candidates
		if (attribute != null && attribute.getAlias() != null && attribute.getAlias().startsWith(Constants.PREFIX_ONLY_CAND_LIST)) {

			// Get the unique candidate in list
			final Optional<Attribute> opAtt = attribute.getChildren().stream().findFirst();
			if (opAtt.isPresent()) {
				dcCandidate.setAlias(opAtt.get().getAlias());
				dcCandidate.setBlank(false);
			}
		}
		return dcCandidate;
	}

	/**
	 * Build all blank candidates
	 *
	 * @param questions
	 * @return
	 */
	private List<DCCandidate> buildBlankCandidates(final List<Question> questions) {

		LogHelper.log(LogAction.DATA_CONFIG, "Building blank DC Candidates for only candidates", LogSeverity.DEBUG);

		final List<DCCandidate> blankCandidates = new ArrayList<>();

		if (questions != null && !questions.isEmpty()) {
			final Optional<Question> opQ = questions.stream()
					.filter(q -> q.getAlias() != null && q.getAlias().equals(Constants.QUESTION_CANDIDATE) && q.getBlankAliasCandidateList() != null)
					.findFirst();
			if (opQ.isPresent()) {
				opQ.get().getBlankAliasCandidateList().stream().forEach(blankAlias -> {
					final DCCandidate blankCandidate = new DCCandidate();
					blankCandidate.setAlias(blankAlias);
					blankCandidate.setBlank(true);
					blankCandidates.add(blankCandidate);
				});
			}
		}

		return blankCandidates;
	}

	public List<DCCandidate> updateDCCandidates(final List<DCCandidate> targetList, final Contest electionExpContest) {

		LogHelper.log(LogAction.DATA_CONFIG, "Updating DC Candidates for only candidates", LogSeverity.DEBUG);

		final List<DCCandidate> updatedDcCandidate = new ArrayList<>();

		if (targetList != null && !targetList.isEmpty()) {
			targetList.stream().filter(target -> !target.isBlank()).forEach(target -> {
				updatedDcCandidate.add(updateCandidate(target, electionExpContest));
			});

			// Blank Candidates
			final List<DCCandidate> blankCandidates = targetList.stream().filter(target -> target.isBlank()).collect(Collectors.toList());
			updatedDcCandidate.addAll(updateBlankCandidates(blankCandidates, electionExpContest));
		}

		return updatedDcCandidate;
	}

	/**
	 * Update blank candidates
	 *
	 * @param blankTargets
	 * @param electionExpContest
	 * @return
	 */
	private List<DCCandidate> updateBlankCandidates(final List<DCCandidate> blankTargets, final Contest electionExpContest) {

		LogHelper.log(LogAction.DATA_CONFIG, "Updating blank DC Candidates for only candidates", LogSeverity.DEBUG);

		final List<DCCandidate> updatedCandidate = new ArrayList<>();

		if (blankTargets != null && !blankTargets.isEmpty()) {
			final List<Option> blankOptions = CandidateUtils.getBlankCandidateOptions(electionExpContest);

			if (blankOptions != null && !blankOptions.isEmpty()) {
				int i = 0;
				for (final DCCandidate blankCandidate : blankTargets) {
					final List<BigInteger> primeNumbers = new ArrayList<>();
					primeNumbers.add(new BigInteger(blankOptions.get(i).getRepresentation()));
					updatedCandidate.add(blankCandidate.withPrimeNumber(primeNumbers));
					i++;
				}
			}
		}
		return updatedCandidate;
	}

	/**
	 * Update candidate with prime numbers
	 *
	 * @param target
	 * @param electionExpContest
	 * @return
	 */
	private DCCandidate updateCandidate(final DCCandidate target, final Contest electionExpContest) {

		LogHelper.log(LogAction.DATA_CONFIG, "Updating DC Candidate: " + target.getAlias(), LogSeverity.DEBUG);

		// Searching for attributes
		final Optional<ch.post.it.evoting.tools.commons.model.integration.electionExport.Attribute> opAtt = electionExpContest.getAttributes().stream()
				.filter(att -> att.getAlias() != null && att.getAlias().equals(target.getAlias())).findFirst();

		if (opAtt.isPresent()) {
			// Searching in options
			final List<Option> optionList = electionExpContest.getOptions().stream()
					.filter(op -> op.getAttribute() != null && op.getAttribute().equals(opAtt.get().getId())).collect(Collectors.toList());
			if (optionList != null && !optionList.isEmpty()) {
				final List<BigInteger> primeNumberList = new ArrayList<>();
				for (final Option op : optionList) {
					primeNumberList.add(new BigInteger(op.getRepresentation()));
				}
				return target.withPrimeNumber(primeNumberList);
			}
		} else {
			LogHelper.log(LogAction.DATA_CONFIG, "Attribute with alias " + target.getAlias() + " is not found in election_config.json",
					LogSeverity.WARNING);
		}

		return target;
	}

}
