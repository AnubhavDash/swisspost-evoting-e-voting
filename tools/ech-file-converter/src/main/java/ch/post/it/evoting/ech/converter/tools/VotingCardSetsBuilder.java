/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.BallotBox_;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.VotingCardSet;

public class VotingCardSetsBuilder extends GenericBuilder {

	public List<VotingCardSet> getVotingCardSetList(List<AuthorizationType> authorizations, Map<AuthorizationType, Integer> voterCountByAuth)
			throws ValidationException {

		List<VotingCardSet> votingCardSetList = new ArrayList<>();

		if (authorizations == null || authorizations.isEmpty()) {
			throw new ValidationException("Authorization content is not valid, creating ballots", ErrorCode.CONTENT_NOT_VALID);
		}

		LogHelper.log(LogAction.ELECTION_IMPORT, "Creating voting card sets", LogSeverity.DEBUG);

		for (AuthorizationType auth : authorizations) {

			if (auth == null || auth.getAuthorizationIdentification() == null || auth.getAuthorizationAlias() == null
					|| auth.getAuthorizationName() == null) {
				throw new ValidationException("Authorization content is not vaild", ErrorCode.CONTENT_NOT_VALID);
			}

			VotingCardSet votingCardSet = new VotingCardSet();
			votingCardSet
					.setEntityId(limitChars(ConverterConstants.VOTING_CARD_SET_PRE + auth.getAuthorizationName(), ConverterConstants.LIMIT_ALIAS));
			votingCardSet.setAlias(limitChars(ConverterConstants.VOTING_CARD_SET_PRE + auth.getAuthorizationAlias(), ConverterConstants.LIMIT_ALIAS));
			votingCardSet.setTitle(limitChars(ConverterConstants.VOTING_CARD_SET_PRE + auth.getAuthorizationName(), ConverterConstants.LIMIT_TITLE));
			votingCardSet.setDescription(
					limitChars(ConverterConstants.VOTING_CARD_SET_PRE + auth.getAuthorizationName() + auth.getAuthorizationAlias(),
							ConverterConstants.LIMIT_DESCRIPTION));

			votingCardSet.setNumberOfVotingCardsToGenerate(getNumberOfVoters(auth, voterCountByAuth));

			BallotBox_ ballotBoxVotingCard = new BallotBox_();
			ballotBoxVotingCard.setEntityId(auth.getAuthorizationIdentification());
			votingCardSet.setBallotBox(ballotBoxVotingCard);
			votingCardSetList.add(votingCardSet);
		}

		return votingCardSetList;
	}

	private Integer getNumberOfVoters(AuthorizationType auth, Map<AuthorizationType, Integer> voterCountByAuth) {

		Integer numberOfVoters = 0;

		for (Map.Entry<AuthorizationType, Integer> entry : voterCountByAuth.entrySet()) {
			AuthorizationType a = entry.getKey();

			if (a.getAuthorizationIdentification().equals(auth.getAuthorizationIdentification())) {
				numberOfVoters = voterCountByAuth.get(a);
				break;
			}
		}

		return numberOfVoters;
	}
}
