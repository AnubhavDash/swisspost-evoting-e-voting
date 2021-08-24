/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ch.post.it.evoting.ech.converter.constants.CSVHeaders;
import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.ech.converter.model.output.VotingCardsCSVRow;
import ch.post.it.evoting.ech.converter.utils.BuildersUtils;
import ch.post.it.evoting.tools.commons.constants.EaTypesEnum;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ContestType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ExtendedAuthenticationKeyType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoterType;

/**
 * The type Voting card builder.
 */
public class VotingCardBuilder extends GenericBuilder {

	/**
	 * Build voting cards alias list.
	 *
	 * @param eVotingConfig
	 * @return
	 * @throws ValidationException
	 */
	public List<VotingCardsCSVRow> buildVotingCardsAlias(final Configuration eVotingConfig) throws ValidationException {

		LogHelper.log(LogAction.VOTING_CARD_ALIAS, "Starting creation of voting card alias file", LogSeverity.DEBUG);

		List<VotingCardsCSVRow> votingCardsCSVRowList = new ArrayList<>();
		// used for validating voters uniqueness
		Set<String> votingCardAliasesSet = new HashSet<>();
		votingCardsCSVRowList.add(createHeaders());

		if (eVotingConfig == null || eVotingConfig.getContest() == null) {
			throw new ValidationException("Contest is empty in configuration", ErrorCode.CONTENT_NOT_VALID);
		}

		String electionEventId = BuildersUtils.getElectionEventId(eVotingConfig.getContest());

		Map<AuthorizationType, List<VoterType>> votersByAuth = BuildersUtils.getVotersByAuthorization(eVotingConfig);

		// Get default extended authorization of contest
		List<String> defaultExtendedAuthForContest = getDefaultExtendedAuthenticationListForContest(eVotingConfig.getContest());
		for (Map.Entry<AuthorizationType, List<VoterType>> entry : votersByAuth.entrySet()) {
			AuthorizationType auth = entry.getKey();

			List<VoterType> voterList = votersByAuth.get(auth);
			if (voterList != null && !voterList.isEmpty()) {
				for (VoterType voter : voterList) {
					// Voting Card Alias
					if (voter.getVoterIdentification() == null || voter.getVoterIdentification().isEmpty()) {
						throw new ValidationException("Voter has not identification", ErrorCode.CONTENT_NOT_VALID);
					}
					String votingCardAlias = voter.getVoterIdentification();
					if (!votingCardAliasesSet.add(votingCardAlias)) {
						throw new ValidationException("Duplicate voter found: " + votingCardAlias, ErrorCode.CONTENT_NOT_VALID);
					}

					LogHelper.log(LogAction.VOTING_CARD_ALIAS, "Creating voting card set alias for voter " + votingCardAlias, LogSeverity.DEBUG);

					// Voting Card Set Alias
					if (auth.getAuthorizationName() == null || auth.getAuthorizationName().isEmpty() || auth.getAuthorizationAlias() == null || auth
							.getAuthorizationAlias().isEmpty()) {
						throw new ValidationException("Authorization properties are empty for voter " + votingCardAlias, ErrorCode.CONTENT_NOT_VALID);
					}
					String votingCardSetAlias = limitChars(ConverterConstants.VOTING_CARD_SET_PRE + auth.getAuthorizationAlias(),
							ConverterConstants.LIMIT_ALIAS);

					if (votingCardSetAlias == null) {
						LogHelper.log(LogAction.VOTING_CARD_ALIAS, "No contests found for voter " + votingCardAlias + ". Voter ignored.",
								LogSeverity.WARNING);
					} else {
						// Extended Authentication
						String eaCode = "EMPTY";
						if (!defaultExtendedAuthForContest.isEmpty()) {
							eaCode = getExtendedAuthentication(voter, defaultExtendedAuthForContest);
						}
						votingCardsCSVRowList.add(new VotingCardsCSVRow(electionEventId, votingCardSetAlias, votingCardAlias, eaCode));
					}
				}
			}
		}

		return votingCardsCSVRowList;
	}

	/**
	 * Creates default headers
	 *
	 * @return VotingCardsCSVRow
	 */
	private VotingCardsCSVRow createHeaders() {
		return new VotingCardsCSVRow(CSVHeaders.VCA_ELECTION_EVENT_ALIAS, CSVHeaders.VCA_VOTING_CARD_SET_ALIAS, CSVHeaders.VCA_VOTING_CARD_ALIAS,
				CSVHeaders.VCA_EXTENDED_AUTHENTICATION_CODE);
	}

	/**
	 * Get external authentication code.
	 *
	 * @param voter
	 * @return
	 * @throws ValidationException
	 */
	private String getExtendedAuthentication(VoterType voter, List<String> keyList) throws ValidationException {

		String eaCode = null;

		// Check that extended authentication for voter is not empty
		if (voter.getExtendedAuthenticationKeys() == null || voter.getExtendedAuthenticationKeys().getExtendedAuthenticationKey() == null || voter
				.getExtendedAuthenticationKeys().getExtendedAuthenticationKey().isEmpty()) {
			throw new ValidationException("Extended Authentication is empty for voter " + voter.getVoterIdentification(),
					ErrorCode.CONTENT_NOT_VALID);
		}

		// Check if voter has a configured extended authentication for the
		// contest
		for (ExtendedAuthenticationKeyType eaKey : voter.getExtendedAuthenticationKeys().getExtendedAuthenticationKey()) {

			if (keyList.contains(eaKey.getName())) {
				// When ea is year of birth
				if (eaKey.getName().equals(EaTypesEnum.YEAR_OF_BIRTH.getValue())) {
					eaCode = eaKey.getValue();
					// When ea is date of birth
				} else if (eaKey.getName().equals(EaTypesEnum.DATE_OF_BIRTH.getValue())) {
					eaCode = parseDateOfBirth(eaKey.getValue(), voter.getVoterIdentification());
				}
			}
		}
		// If no eaCode, then voter has no EA
		if (eaCode == null) {
			throw new ValidationException("Extended Authentication key name not valid for voter " + voter.getVoterIdentification(),
					ErrorCode.CONTENT_NOT_VALID);
		}

		return eaCode;
	}

	/**
	 * Method to parse the date of birth for extended authentication
	 *
	 * @param value
	 * @param voterId
	 * @return
	 * @throws ValidationException
	 */
	private String parseDateOfBirth(String value, String voterId) throws ValidationException {

		String code;
		SimpleDateFormat sdf = new SimpleDateFormat(ConverterConstants.PATTERN_DATE_FROM_CONFIG);
		Date date = null;

		try {
			date = sdf.parse(value);
		} catch (ParseException e) {
			throw new ValidationException("Error parsing date for voter " + voterId, ErrorCode.UNEXPECTED_ERROR);
		}

		sdf.applyPattern(ConverterConstants.PATTERN_DATE_TO_VOTING_CARD);
		code = sdf.format(date);

		return code;
	}

	/**
	 * This method return the extended authentication list from the contest. If
	 * there is not any extended authentication it shows an warning message.
	 *
	 * @param contest
	 * @return
	 * @throws ValidationException
	 */
	private List<String> getDefaultExtendedAuthenticationListForContest(ContestType contest) throws ValidationException {

		List<String> defaultExtendedAuthenticationList = new ArrayList<>();

		if (contest != null && (contest.getExtendedAuthenticationKeys() == null || contest.getExtendedAuthenticationKeys().getKeyName() == null
				|| contest.getExtendedAuthenticationKeys().getKeyName().isEmpty())) {

			LogHelper
					.log(LogAction.VOTING_CARD_ALIAS, "Contest " + contest.getContestIdentification() + " has no extended authentication configured.",
							LogSeverity.WARNING);
			return defaultExtendedAuthenticationList;
		}

		if (contest != null) {
			for (String key : contest.getExtendedAuthenticationKeys().getKeyName()) {
				defaultExtendedAuthenticationList.add(key);
			}
		}

		return defaultExtendedAuthenticationList;
	}
}
