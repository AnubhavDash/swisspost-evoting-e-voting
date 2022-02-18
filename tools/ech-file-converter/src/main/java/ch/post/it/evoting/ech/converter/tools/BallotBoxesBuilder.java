/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationObjectType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.BallotBox;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.BallotBoxCCWrapper;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Ballot_;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.EIContest;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ElectoralAuthority;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ElectoralAuthority_;

/**
 * The type Ballot boxes builder.
 */
public class BallotBoxesBuilder extends GenericBuilder {

	/**
	 * Instantiates a new Ballot boxes builder.
	 */
	public BallotBoxesBuilder() {
		super();
	}

	/**
	 * Create a Ballot Box list.
	 *
	 * @param authorizations
	 * @param idBallotByAuth
	 * @param hasElectoralAuthorities
	 * @return the list of ballot boxes
	 * @throws ValidationException
	 */
	public List<BallotBox> getBallotBoxList(List<AuthorizationType> authorizations, Map<String, String> idBallotByAuth,
			boolean hasElectoralAuthorities, ElectoralAuthority_ electoralAuthority, Map<String, List<EIContest>> contestsByDoi)
			throws ValidationException {

		List<BallotBox> ballotBoxList = new ArrayList<>();

		LogHelper.log(LogAction.ELECTION_IMPORT, "Creating ballot boxes", LogSeverity.DEBUG);

		if (authorizations == null || authorizations.isEmpty()) {
			throw new ValidationException("Authorization content is not vaild", ErrorCode.CONTENT_NOT_VALID);
		}

		if (idBallotByAuth == null || idBallotByAuth.isEmpty()) {
			throw new ValidationException("There is not any ballot", ErrorCode.CONTENT_NOT_VALID);
		}

		for (AuthorizationType auth : authorizations) {
			BallotBox bb = createBallotBox(auth, idBallotByAuth, hasElectoralAuthorities, electoralAuthority, contestsByDoi);
			ballotBoxList.add(bb);
		}

		if (!ballotBoxList.isEmpty() && ballotBoxList.size() > 1) {
			validateBallotBoxList(ballotBoxList);
		}

		return ballotBoxList;
	}

	/**
	 * Create a Ballot Box
	 *
	 * @param auth
	 * @param idBallotByAuth
	 * @param hasElectoralAuthorities
	 * @return the ballot box
	 * @throws ValidationException
	 */
	private BallotBox createBallotBox(AuthorizationType auth, Map<String, String> idBallotByAuth, boolean hasElectoralAuthorities,
			ElectoralAuthority_ electoralAuthority, Map<String, List<EIContest>> contestsByDoi) throws ValidationException {

		BallotBox ballotBox = new BallotBox();

		if (auth == null || auth.getAuthorizationName() == null || auth.getAuthorizationAlias() == null
				|| auth.getAuthorizationIdentification() == null) {
			throw new ValidationException("Fields of authorization are empty", ErrorCode.CONTENT_NOT_VALID);
		}

		ballotBox.setEntityId(limitChars(auth.getAuthorizationIdentification(), ConverterConstants.LIMIT_ALIAS));
		ballotBox.setAlias(limitChars(auth.getAuthorizationAlias(), ConverterConstants.LIMIT_ALIAS));
		ballotBox.setTitle(limitChars(auth.getAuthorizationName(), ConverterConstants.LIMIT_TITLE));
		String ballotBoxName = auth.getAuthorizationName() + auth.getAuthorizationAlias();
		ballotBox.setDescription(limitChars(ballotBoxName, ConverterConstants.LIMIT_DESCRIPTION));

		Calendar calStart = auth.getAuthorizationFromDate().toGregorianCalendar();
		Calendar calEnd = auth.getAuthorizationToDate().toGregorianCalendar();

		SimpleDateFormat sdf = new SimpleDateFormat(ConverterConstants.DATE_FORMAT_SHORT);
		sdf.setTimeZone(TimeZone.getTimeZone(calStart.getTimeZone().getID()));

		ballotBox.setDateFrom(sdf.format(calStart.getTime()));
		ballotBox.setDateTo(sdf.format(calEnd.getTime()));
		ballotBox.setGracePeriod(auth.getAuthorizationGracePeriod().intValue());

		ballotBox.setTimeZone(getTimeZone(auth.getAuthorizationFromDate()));

		ballotBox.setTest(auth.isAuthorizationTest());

		Ballot_ ballot = new Ballot_();
		ballot.setEntityId(limitChars(idBallotByAuth.get(auth.getAuthorizationIdentification()), ConverterConstants.LIMIT_ALIAS));
		ballotBox.setBallot(ballot);

		if (hasElectoralAuthorities) {
			ElectoralAuthority electoralAuthorityForBB = new ElectoralAuthority();
			if (electoralAuthority == null || electoralAuthority.getEntityId() == null) {
				throw new ValidationException("Electoral Authority is empty to set it in Ballot Box element", ErrorCode.CONTENT_NOT_VALID);
			}
			electoralAuthorityForBB.setEntityId(electoralAuthority.getEntityId());
			ballotBox.setElectoralAuthority(electoralAuthorityForBB);
		}

		List<BallotBoxCCWrapper> list = new ArrayList<>();
		for (AuthorizationObjectType obj : auth.getAuthorizationObject()) {
			String countingCircle = obj.getCountingCircle().getId();
			String doi = obj.getDomainOfInfluence().getId();
			BallotBoxCCWrapper wrapper = new BallotBoxCCWrapper().withCountingCircleID(countingCircle).withDomainOfInfluenceId(doi)
					.withContestsList(contestsByDoi.get(doi));

			list.add(wrapper);
		}

		ballotBox.setCountingCirclesList(list);

		return ballotBox;
	}

	/**
	 * Validate received ballot box list.
	 *
	 * @param ballotBoxList
	 * @throws ValidationException
	 */
	private void validateBallotBoxList(List<BallotBox> ballotBoxList) throws ValidationException {

		List<String> aliasBallotBoxes = new ArrayList<>();

		for (BallotBox bb : ballotBoxList) {
			if (aliasBallotBoxes.contains(bb.getAlias())) {
				throw new ValidationException("Repeated authorization alias (" + bb.getAlias() + ") for authorization : " + bb.getEntityId()
						+ ". Remember authorization alias will be truncated to 50 char.", ErrorCode.CONTENT_NOT_VALID);
			} else {
				aliasBallotBoxes.add(bb.getAlias());
			}
		}
	}
}
