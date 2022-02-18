/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.ech.converter.utils.BuildersUtils;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ContestDescriptionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ContestType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectoralAuthorityType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoterType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ElectionEvent;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ElectionImport;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ElectoralAuthority_;

/**
 * The type Election import builder.
 */
public class ElectionImportBuilder extends GenericBuilder {

	private String defaultLanguage = ConverterConstants.LANGUAGE_FRENCH;

	private String dateFrom;

	private String dateTo;

	private String timeZone;

	/**
	 * Build election import election import.
	 *
	 * @param eVotingConfig
	 * @param electoralAuthorities
	 * @return the election import
	 * @throws BaseException
	 */
	public ElectionImport buildElectionImport(final Configuration eVotingConfig, boolean electoralAuthorities) throws BaseException {

		LogHelper.log(LogAction.ELECTION_IMPORT, "Starting creation of election_import file", LogSeverity.DEBUG);
		ElectionImport electionImport = new ElectionImport();

		if (eVotingConfig != null) {
			electionImport.getElectionEvents().add(buildElectionEvent(eVotingConfig, electoralAuthorities));
		}

		return electionImport;
	}

	/**
	 * Method to build an election event object
	 *
	 * @param eVotingConfig
	 * @param electoralAuthorities
	 * @return the election event
	 * @throws ValidationException
	 */
	private ElectionEvent buildElectionEvent(Configuration eVotingConfig, boolean electoralAuthorities) throws ValidationException {

		ElectionEvent electionEvent = null;

		if (eVotingConfig.getContest() != null) {
			setDatesFromContest(eVotingConfig.getContest());

			electionEvent = createElectionEvent(eVotingConfig.getContest());
			setInfoForElectionEvent(electionEvent, eVotingConfig, electoralAuthorities);
		}

		return electionEvent;

	}

	/**
	 * Method to set info for the election event
	 *
	 * @param electionEvent
	 * @param eVotingConfig
	 * @param hasElectoralAuthorities
	 * @throws ValidationException
	 */
	private void setInfoForElectionEvent(ElectionEvent electionEvent, Configuration eVotingConfig, boolean hasElectoralAuthorities)
			throws ValidationException {

		if (eVotingConfig == null || eVotingConfig.getAuthorizations() == null || eVotingConfig.getAuthorizations().getAuthorization() == null
				|| eVotingConfig.getAuthorizations().getAuthorization().isEmpty()) {
			throw new ValidationException("Authorization is empty, creating election events", ErrorCode.CONTENT_NOT_VALID);
		}

		Map<AuthorizationType, Integer> totalVotersByAuth = getVoterCountByAuthorization(eVotingConfig);

		// Set contests
		ContestsBuilder contestBuilder = new ContestsBuilder(getDefaultLanguage(), eVotingConfig);
		electionEvent.setContests(contestBuilder.generateContests());

		if (contestBuilder.getContestsByAuth().isEmpty() || totalVotersByAuth.isEmpty()) {
			throw new ValidationException("Contests haven't been created correctly", ErrorCode.UNEXPECTED_ERROR);
		}

		// Set ballots
		BallotsBuilder ballotsBuilder = new BallotsBuilder();
		electionEvent
				.setBallots(ballotsBuilder.getBallotLlist(eVotingConfig.getAuthorizations().getAuthorization(), contestBuilder.getContestsByAuth()));

		// Set electoral authorities
		List<ElectoralAuthority_> electoralAuthorities = null;
		if (hasElectoralAuthorities) {
			electoralAuthorities = getElectoralAuthorities(eVotingConfig.getContest());
			electionEvent.setElectoralAuthorities(electoralAuthorities);
		}

		// Set ballot boxes
		// Electoral authority list has only one element
		BallotBoxesBuilder ballotBoxesBuilder = new BallotBoxesBuilder();
		if (electoralAuthorities == null) {
			electionEvent.setBallotBoxes(ballotBoxesBuilder
					.getBallotBoxList(eVotingConfig.getAuthorizations().getAuthorization(), ballotsBuilder.getIdBallotByAuth(),
							hasElectoralAuthorities, null, contestBuilder.getContestsByDoi()));
		} else {
			electionEvent.setBallotBoxes(ballotBoxesBuilder
					.getBallotBoxList(eVotingConfig.getAuthorizations().getAuthorization(), ballotsBuilder.getIdBallotByAuth(),
							hasElectoralAuthorities, electoralAuthorities.get(0), contestBuilder.getContestsByDoi()));
		}

		// Set voting card sets
		VotingCardSetsBuilder vcsBuilder = new VotingCardSetsBuilder();
		electionEvent.setVotingCardSets(vcsBuilder.getVotingCardSetList(eVotingConfig.getAuthorizations().getAuthorization(), totalVotersByAuth));

		// Set translations
		TranslationsBuilder translationBuilder = new TranslationsBuilder();
		electionEvent.setTranslations(translationBuilder.getTranslationList(eVotingConfig));

		electionEvent.setGracePeriod(getMaxGracePeriod(eVotingConfig));
	}

	/**
	 * Method to create an election event given an election
	 *
	 * @param election - the election
	 * @return the election event
	 * @throws ValidationException
	 */
	private ElectionEvent createElectionEvent(final ContestType election) throws ValidationException {

		LogHelper.log(LogAction.ELECTION_IMPORT, "Creating election event", LogSeverity.DEBUG);
		ElectionEvent electionEvent = new ElectionEvent();
		boolean isLanguageFound = false;

		electionEvent.setAlias(BuildersUtils.getElectionEventId(election));

		if (election == null || election.getContestDefaultLanguage() == null) {
			throw new ValidationException("Default language for contest not found", ErrorCode.CONTENT_NOT_VALID);
		}

		defaultLanguage = election.getContestDefaultLanguage().value();

		for (ContestDescriptionInformationType.ContestDescriptionInfo descriptionInfo : election.getContestDescription()
				.getContestDescriptionInfo()) {
			if (descriptionInfo.getLanguage().value().equals(getDefaultLanguage())) {

				if (descriptionInfo.getContestDescription() == null || descriptionInfo.getContestDescription().isEmpty()) {
					throw new ValidationException(
							"Contest description for " + election.getContestIdentification() + " in language " + defaultLanguage + " is missing",
							ErrorCode.CONTENT_NOT_VALID);
				} else {
					electionEvent.setTitle(descriptionInfo.getContestDescription());
					electionEvent.setDescription(descriptionInfo.getContestDescription());
				}
				isLanguageFound = true;
				break;
			}
		}

		if (!isLanguageFound) {
			throw new ValidationException(
					"Contest description for " + election.getContestIdentification() + " in language " + defaultLanguage + " is missing",
					ErrorCode.CONTENT_NOT_VALID);
		}

		electionEvent.setDateFrom(getDateFrom());
		electionEvent.setDateTo(getDateTo());
		electionEvent.setTimeZone(getTimeZone());

		return electionEvent;
	}

	/**
	 * Method to set the dates from a extension
	 *
	 * @param contest - the contest - the time
	 * @throws ValidationException
	 */
	private void setDatesFromContest(ContestType contest) throws ValidationException {

		Calendar calStart = contest.getEvotingFromDate().toGregorianCalendar();
		Calendar calEnd = contest.getEvotingToDate().toGregorianCalendar();

		timeZone = getTimeZone(contest.getEvotingFromDate());
		SimpleDateFormat sdf = new SimpleDateFormat(ConverterConstants.DATE_FORMAT_SHORT);
		sdf.setTimeZone(TimeZone.getTimeZone(calStart.getTimeZone().getID()));
		dateFrom = sdf.format(calStart.getTime());
		dateTo = sdf.format(calEnd.getTime());
	}

	/**
	 * Method to get the electoral authorities
	 *
	 * @param contest
	 * @return the list of electoral authorities
	 */
	private List<ElectoralAuthority_> getElectoralAuthorities(ContestType contest) throws ValidationException {

		LogHelper.log(LogAction.ELECTION_IMPORT, "Creating electoral authorities", LogSeverity.DEBUG);

		List<ElectoralAuthority_> electoralAuthorities = getDefaultElectoralAuthorities();
		if (contest != null && contest.getElectoralAuthority() != null) {
			electoralAuthorities = getElectoralAuthoritiesFromConfig(contest.getElectoralAuthority());
		}

		return electoralAuthorities;
	}

	/**
	 * This method returns the default electoral authorities.
	 *
	 * @return the list of electoral authorities
	 */
	private List<ElectoralAuthority_> getDefaultElectoralAuthorities() {

		List<ElectoralAuthority_> electoralAuthorities = new ArrayList<>();
		ElectoralAuthority_ electoralAuthority = new ElectoralAuthority_();
		electoralAuthority.setEntityId(ConverterConstants.ELECTORAL_AUTHORITY);
		electoralAuthority.setAlias(ConverterConstants.ELECTORAL_AUTHORITY);
		electoralAuthority.setTitle(ConverterConstants.ELECTORAL_AUTHORITY);
		electoralAuthority.setDescription(ConverterConstants.ELECTORAL_AUTHORITY);
		electoralAuthority.setMinimumThreshold(ConverterConstants.MINIMUM_THRESHOLD);
		List<String> electoralBoard = new ArrayList<>();
		electoralBoard.add(ConverterConstants.MEMBER_1);
		electoralBoard.add(ConverterConstants.MEMBER_2);
		electoralAuthority.setElectoralBoard(electoralBoard);

		electoralAuthorities.add(electoralAuthority);

		return electoralAuthorities;
	}

	/**
	 * This method returns electoral authorities from the given one in config
	 * file.
	 *
	 * @param eaFromConfig
	 * @return the list of electoral authority.
	 * @throws ValidationException
	 */
	private List<ElectoralAuthority_> getElectoralAuthoritiesFromConfig(ElectoralAuthorityType eaFromConfig) throws ValidationException {

		List<ElectoralAuthority_> electoralAuthorities = new ArrayList<>();

		if (eaFromConfig == null) {
			throw new ValidationException("Election authority is empty in configuration file", ErrorCode.CONTENT_NOT_VALID);
		}
		if (eaFromConfig.getElectoralAuthorityIdentification() == null) {
			throw new ValidationException("electoralAuthorityIdentification of election authority is empty in configuration file",
					ErrorCode.CONTENT_NOT_VALID);
		}
		if (eaFromConfig.getElectoralAuthorityName() == null) {
			throw new ValidationException("electoralAuthorityName of election authority is empty in configuration file", ErrorCode.CONTENT_NOT_VALID);
		}
		if (eaFromConfig.getElectoralAuthorityDescription() == null) {
			throw new ValidationException("electoralAuthority of election authority is empty in configuration file", ErrorCode.CONTENT_NOT_VALID);
		}
		if (eaFromConfig.getElectoralAuthorityThresholdValue() == null) {
			throw new ValidationException("electoralAuthorityThresholdValue of election authority is empty in configuration file",
					ErrorCode.CONTENT_NOT_VALID);
		}
		if (eaFromConfig.getElectoralAuthorityMembers() == null) {
			throw new ValidationException("electoralAuthorityMembers of election authority is empty in configuration file",
					ErrorCode.CONTENT_NOT_VALID);
		}

		ElectoralAuthority_ electoralAuthority = new ElectoralAuthority_();
		electoralAuthority.setEntityId(eaFromConfig.getElectoralAuthorityIdentification());
		electoralAuthority.setAlias(eaFromConfig.getElectoralAuthorityName());
		electoralAuthority.setTitle(eaFromConfig.getElectoralAuthorityName());
		electoralAuthority.setDescription(eaFromConfig.getElectoralAuthorityDescription());
		electoralAuthority.setMinimumThreshold(eaFromConfig.getElectoralAuthorityThresholdValue().toString());
		List<String> electoralBoard = new ArrayList<>();
		for (String member : eaFromConfig.getElectoralAuthorityMembers().getElectoralAuthorityMemberName()) {
			electoralBoard.add(member);
		}
		electoralAuthority.setElectoralBoard(electoralBoard);
		electoralAuthorities.add(electoralAuthority);

		return electoralAuthorities;
	}

	/**
	 * Gets the total number of voters of each authorization.
	 *
	 * @return map(authorization, total voters)
	 * @throws ValidationException
	 */
	private Map<AuthorizationType, Integer> getVoterCountByAuthorization(Configuration eVotingConfig) throws ValidationException {

		Map<AuthorizationType, Integer> voterCountByAuth = new HashMap<>();

		// Get the list of voters by authorization
		Map<AuthorizationType, List<VoterType>> votersByAuth = BuildersUtils.getVotersByAuthorization(eVotingConfig);

		if (!votersByAuth.isEmpty()) {
			// For each authorization, set the size of the list
			for (Map.Entry<AuthorizationType, List<VoterType>> entry : votersByAuth.entrySet()) {
				AuthorizationType keyAuth = entry.getKey();
				voterCountByAuth.put(keyAuth, entry.getValue().size());
			}
		}

		return voterCountByAuth;
	}

	/**
	 * Get the grace period from configuration.
	 *
	 * @param eVotingConfig
	 * @return the grace period
	 */
	private int getMaxGracePeriod(Configuration eVotingConfig) {

		int maxGracePeriod = 0;

		if (eVotingConfig != null && eVotingConfig.getAuthorizations() != null && eVotingConfig.getAuthorizations().getAuthorization() != null
				&& !eVotingConfig.getAuthorizations().getAuthorization().isEmpty()) {
			maxGracePeriod = eVotingConfig.getAuthorizations().getAuthorization().stream().map(AuthorizationType::getAuthorizationGracePeriod)
					.max(Comparator.naturalOrder()).get().intValue();
		}

		return maxGracePeriod;
	}

	/**
	 * Gets default language.
	 *
	 * @return the default language
	 */
	public String getDefaultLanguage() {
		return this.defaultLanguage;
	}

	/**
	 * Sets default language.
	 *
	 * @param language the language
	 */
	public void setDefaultLanguage(String language) {
		this.defaultLanguage = language;
	}

	/**
	 * Gets date from.
	 *
	 * @return the date from
	 */
	public String getDateFrom() {
		return dateFrom;
	}

	/**
	 * Sets date from.
	 *
	 * @param dateFrom the date from
	 */
	public void setDateFrom(String dateFrom) {
		this.dateFrom = dateFrom;
	}

	/**
	 * Gets date to.
	 *
	 * @return the date to
	 */
	public String getDateTo() {
		return dateTo;
	}

	/**
	 * Sets date to.
	 *
	 * @param dateTo the date to
	 */
	public void setDateTo(String dateTo) {
		this.dateTo = dateTo;
	}

	/**
	 * Gets time zone.
	 *
	 * @return the time zone
	 */
	public String getTimeZone() {
		return timeZone;
	}

	/**
	 * Sets time zone.
	 *
	 * @param timeZone the time zone
	 */
	public void setTimeZone(String timeZone) {
		this.timeZone = timeZone;
	}

}
