/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.output.tools.builder;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.ech.output.tools.Utils;
import ch.post.it.evoting.ech.results.counter.model.dto.CElection;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ListInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ListResultsType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.LanguageType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.ListDescriptionInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.ListDescriptionInformationType.ListDescriptionInfo;

public class ListResultBuilder {

	private Utils utils = new Utils();

	/**
	 * This method creates a party for eCH0110.
	 *
	 * @param listFromConfig
	 * @param election
	 * @return
	 */
	public ListResultsType createParty(final ListType listFromConfig, final CElection election) {

		ListResultsType party = null;

		if (listFromConfig != null && listFromConfig.getListIdentification() != null && election != null) {
			LogHelper.log(LogAction.BUILD_ECH0110, "Building party " + listFromConfig.getListIdentification(), LogSeverity.INFO);

			party = new ListResultsType();

			// Set information of list
			party.setListInformation(getListInformation(listFromConfig));

			String key = listFromConfig.getListIdentification();

			// Set additional votes of list
			BigInteger additionalVotes = BigInteger.ZERO;
			if (election.getAdditionalVotesLists() != null && election.getAdditionalVotesLists().containsKey(key)) {

				additionalVotes = election.getAdditionalVotesLists().get(key);
				party.setCountOfAdditionalVotes(utils.getResultDetail(additionalVotes));
			} else {

				party.setCountOfAdditionalVotes(utils.getResultDetail(BigInteger.ZERO));
			}

			// Set candidate votes of list
			BigInteger candidateVotes = BigInteger.ZERO;
			if (election.getCandidateVotesLists() != null && election.getCandidateVotesLists().containsKey(key)) {

				candidateVotes = election.getCandidateVotesLists().get(key);
				party.setCountOfCandidateVotes(utils.getResultDetail(candidateVotes));
			} else {

				party.setCountOfCandidateVotes(utils.getResultDetail(BigInteger.ZERO));
			}

			// Set changed ballots
			if (election.getChangedBallotsLists() != null && election.getChangedBallotsLists().containsKey(key)) {

				party.setCountOfChangedBallots(utils.getResultDetail(election.getChangedBallotsLists().get(key)));
			} else {

				party.setCountOfChangedBallots(utils.getResultDetail(BigInteger.ZERO));
			}

			// Set count of party votes
			party.setCountOfPartyVotes(utils.getResultDetail(additionalVotes.add(candidateVotes)));
		}

		return party;
	}

	/**
	 * Get the list information for eCH0110.
	 *
	 * @param listFromConfig
	 * @return
	 */
	private ListInformationType getListInformation(ListType listFromConfig) {

		ListInformationType listInformation = new ListInformationType();

		if (listFromConfig != null) {

			listInformation.setListIdentification(listFromConfig.getListIdentification());
			listInformation.setListIndentureNumber(listFromConfig.getListIndentureNumber());
			listInformation.setListDescription(getDescriptionInformation(listFromConfig));
		}

		return listInformation;
	}

	/**
	 * Get description information for party.
	 *
	 * @param listFromConfig
	 * @return
	 */
	private ListDescriptionInformationType getDescriptionInformation(ListType listFromConfig) {

		ListDescriptionInformationType descriptionInformation = new ListDescriptionInformationType();

		if (listFromConfig.getListDescription() != null && listFromConfig.getListDescription().getListDescriptionInfo() != null && !listFromConfig
				.getListDescription().getListDescriptionInfo().isEmpty()) {

			List<ListDescriptionInfo> descripList = new ArrayList<>();
			listFromConfig.getListDescription().getListDescriptionInfo().forEach(descConfig -> {
				ListDescriptionInfo descToList = new ListDescriptionInfo();
				descToList.setLanguage(LanguageType.fromValue(descConfig.getLanguage().value()));
				descToList.setListDescription(descConfig.getListDescription());
				descToList.setListDescriptionShort(descConfig.getListDescriptionShort());

				descripList.add(descToList);
			});

			descriptionInformation.setListDescriptionInfo(descripList);
		}

		return descriptionInformation;
	}

}
