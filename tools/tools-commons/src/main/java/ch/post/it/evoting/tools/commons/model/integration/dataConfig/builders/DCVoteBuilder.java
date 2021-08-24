/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders;

import java.util.List;

import ch.post.it.evoting.tools.commons.exception.ElementNotFoundException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DCVote;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.Contest;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.EIContest;
import ch.post.it.evoting.tools.commons.utils.CollectionsUtils;

/**
 * The DCVoteBuilder type
 */
public class DCVoteBuilder {

	private DCQuestionsBuilder questionsBuilder = new DCQuestionsBuilder();

	public DCVote buildVote(EIContest contest) {

		LogHelper.log(LogAction.DATA_CONFIG, "Building configuration for contest " + contest.getAlias(), LogSeverity.DEBUG);

		DCVote vote = new DCVote();
		vote.setAlias(contest.getAlias());
		vote.setQuestions(questionsBuilder.buildQuestions(contest.getAttributes(), contest.getQuestions()));

		return vote;
	}

	public DCVote updateVote(DCVote target, List<Contest> electionExportContests) {

		LogHelper.log(LogAction.DATA_CONFIG, "Updating DC for contest " + target.getAlias(), LogSeverity.DEBUG);

		Contest electionExpContest;

		try {
			electionExpContest = CollectionsUtils
					.findSingle(contest -> contest.getAlias() != null && contest.getAlias().equals(target.getAlias()), electionExportContests,
							String.format("Contest with alias %s not found in election export", target.getAlias()),
							String.format("Duplicate Contest with alias %s found in election export", target.getAlias()));

			return new DCVote().withId(electionExpContest.getId()).withAlias(target.getAlias())
					.withQuestions(questionsBuilder.updateQuestions(target.getQuestions(), electionExpContest));

		} catch (ElementNotFoundException e) {
			LogHelper.log(LogAction.APP, e, LogSeverity.WARNING);
			return target;
		}
	}
}
