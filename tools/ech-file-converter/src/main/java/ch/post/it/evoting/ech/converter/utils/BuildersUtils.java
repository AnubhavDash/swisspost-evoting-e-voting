/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.converter.utils;

import java.io.File;
import java.nio.file.Paths;
import java.security.cert.Certificate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ch.post.it.evoting.ech.converter.constants.Attributes;
import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.FileHandlingException;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationObjectType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.AuthorizationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ContestType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.LanguageType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListUnionDescriptionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListUnionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.VoterType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.AttributeList;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ExtraDataTypes;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Type1;
import ch.post.it.evoting.tools.commons.model.product.BallotBox;
import ch.post.it.evoting.tools.commons.model.product.ElectionInformationContents;
import ch.post.it.evoting.tools.commons.utils.JsonFileUtils;
import ch.post.it.evoting.tools.commons.utils.signature.SignatureUtils;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierJson;

public class BuildersUtils {

	/**
	 * Check if given doi has voters.
	 *
	 * @param voterCountByAuth
	 * @param doi
	 * @return
	 */
	public static boolean doiHasVoters(Map<AuthorizationType, Integer> voterCountByAuth, String doi) {

		boolean doiHasVoters = false;

		if (voterCountByAuth != null && !voterCountByAuth.isEmpty()) {
			for (AuthorizationType at : voterCountByAuth.keySet()) {
				if (at.getAuthorizationObject() != null && !at.getAuthorizationObject().isEmpty()) {
					for (AuthorizationObjectType authObj : at.getAuthorizationObject()) {
						if (authObj.getDomainOfInfluence() != null && authObj.getDomainOfInfluence().getId() != null && authObj.getDomainOfInfluence()
								.getId().equals(doi)) {
							doiHasVoters = true;
							break;
						}
					}
				}
				// to break the second loop
				if (doiHasVoters) {
					break;
				}
			}
		}

		return doiHasVoters;
	}

	/**
	 * Get the four languages supported by tool
	 *
	 * @return
	 */
	public static Set<String> getLanguageSet() {

		Set<String> setLanguages = new HashSet<>();

		setLanguages.add(LanguageType.FR.value());
		setLanguages.add(LanguageType.DE.value());
		setLanguages.add(LanguageType.RM.value());
		setLanguages.add(LanguageType.IT.value());

		return setLanguages;
	}

	/**
	 * Get election event id from contest.
	 *
	 * @param contest
	 * @return
	 */
	public static String getElectionEventId(ContestType contest) {

		String electionEventId = null;

		if (contest != null && contest.getContestIdentification() != null && !contest.getContestIdentification().isEmpty()) {
			electionEventId = contest.getContestIdentification();
		}

		return electionEventId;
	}

	/**
	 * Gets the map of voters by Authorization.
	 *
	 * @return
	 * @throws ValidationException
	 */
	public static Map<AuthorizationType, List<VoterType>> getVotersByAuthorization(Configuration eVotingConfig) throws ValidationException {

		Map<AuthorizationType, List<VoterType>> votersByAuth = new HashMap<>();

		if (eVotingConfig == null || eVotingConfig.getRegister() == null || eVotingConfig.getRegister().getVoter() == null || eVotingConfig
				.getRegister().getVoter().isEmpty()) {
			throw new ValidationException("Register or some fields in Register are empty", ErrorCode.CONTENT_NOT_VALID);
		}

		// for each voter
		for (VoterType voter : eVotingConfig.getRegister().getVoter()) {
			if (voter.getAuthorization() != null && !voter.getAuthorization().isEmpty()) {
				List<VoterType> voters = new ArrayList<>();

				AuthorizationType key = getKeyFromMap(votersByAuth, voter.getAuthorization());
				if (key != null) {
					voters = votersByAuth.get(key);
				}
				voters.add(voter);

				AuthorizationType auth = getAuthorizationFromId(eVotingConfig, voter.getAuthorization());
				if (auth == null) {
					throw new ValidationException("Authorization " + voter.getAuthorization() + " does not exist", ErrorCode.CONTENT_NOT_VALID);
				}
				votersByAuth.put(auth, voters);
			}
		}

		return votersByAuth;
	}

	/**
	 * Create list of extra data types for vote
	 *
	 * @return
	 */
	public static ExtraDataTypes getExtraDataTypesVote() {

		ExtraDataTypes extraDataType = new ExtraDataTypes();

		List<Type1> questions = new ArrayList<>();
		Type1 question = new Type1();
		question.setName(ConverterConstants.EXTRA_DATA_TYPE_OPTION);
		question.setKey(ConverterConstants.EXTRA_DATA_TYPE_OPTION);
		questions.add(question);

		List<Type1> answers = new ArrayList<>();
		Type1 answer = new Type1();
		answer.setName(ConverterConstants.EXTRA_DATA_TYPE_OPTION);
		answer.setKey(ConverterConstants.EXTRA_DATA_TYPE_OPTION);
		answers.add(answer);

		extraDataType.setQuestionType(questions);
		extraDataType.setAnswerType(answers);

		return extraDataType;
	}

	/**
	 * Create list of extra data types for election
	 *
	 * @return
	 */
	public static ExtraDataTypes getExtraDataTypesElection(Map<String, String> attributeListMap, Map<String, String> attributeCandidateMap,
			Map<String, String> attributesAppMap, Map<String, String> attributesSousAppMap, Map<String, String> attributesInitialAccumulMap,
			Map<String, String> attributesPositionOnListMap, boolean onlyCandidates, String language) {

		ExtraDataTypes extraDataType = new ExtraDataTypes();

		// All attributes for Lists
		List<Type1> listTypes = new ArrayList<>();
		if (onlyCandidates) {
			Type1 type = new Type1();
			type.setKey(Attributes.ATT + 1);
			switch (language) {
			case ConverterConstants.LANGUAGE_FRENCH:
				type.setName(ConverterConstants.description_FR);
				break;
			case ConverterConstants.LANGUAGE_GERMAN:
				type.setName(ConverterConstants.description_DE);
				break;
			case ConverterConstants.LANGUAGE_ITALIAN:
				type.setName(ConverterConstants.description_IT);
				break;
			case ConverterConstants.LANGUAGE_ROMAN:
				type.setName(ConverterConstants.description_RM);
				break;
			}
			listTypes.add(type);
		} else {
			if (attributeListMap != null && !attributeListMap.isEmpty()) {

				for (int i = Attributes.MIN_LIST_ATT; i < Attributes.MAX_LIST_ATT + 1; i++) {
					if (attributeListMap.get(Attributes.ATT + i) != null) {
						Type1 list = new Type1();
						list.setKey(Attributes.ATT + i);
						list.setName(attributeListMap.get(Attributes.ATT + i));
						listTypes.add(list);
					}
				}
			}
		}

		// All attributes for Candidates
		List<Type1> candidateTypes = new ArrayList<>();
		if (attributeCandidateMap != null && !attributeCandidateMap.isEmpty()) {
			for (int i = Attributes.MIN_CAND_ATT; i < Attributes.MAX_CAND_ATT + 1; i++) {
				if (attributeCandidateMap.get(Attributes.ATT + i) != null) {
					Type1 candidate = new Type1();
					candidate.setKey(Attributes.ATT + i);
					candidate.setName(attributeCandidateMap.get(Attributes.ATT + i));
					candidateTypes.add(candidate);
				}
			}
		}

		// The attribute for Apparentment in listType
		if (attributesAppMap != null && !attributesAppMap.isEmpty()) {
			Type1 apparentment = new Type1();
			apparentment.setKey(Attributes.APPARENTMTENT_ATT);
			apparentment.setName(attributesAppMap.get(Attributes.APPARENTMTENT_ATT));
			listTypes.add(apparentment);
		}

		// The attribute for Sous-Apparentment in listType
		if (attributesSousAppMap != null && !attributesSousAppMap.isEmpty()) {

			Type1 sousApp = new Type1();
			sousApp.setKey(Attributes.SOUS_APPARENTMTENT_ATT);
			sousApp.setName(attributesSousAppMap.get(Attributes.SOUS_APPARENTMTENT_ATT));
			listTypes.add(sousApp);
		}

		// The attribute for Initial accumulation in candidatesType
		if (attributesInitialAccumulMap != null && !attributesInitialAccumulMap.isEmpty()) {
			Type1 initAcumul = new Type1();
			initAcumul.setKey(Attributes.INITIAL_CUMUL_ATT);
			initAcumul.setName(attributesInitialAccumulMap.get(Attributes.INITIAL_CUMUL_ATT));
			candidateTypes.add(initAcumul);
		}

		// The attribute for Position on List in candidatesType
		if (attributesPositionOnListMap != null && !attributesPositionOnListMap.isEmpty()) {
			Type1 positionOnList = new Type1();
			positionOnList.setKey(Attributes.POSITION_ON_LIST_ATT);
			positionOnList.setName(attributesPositionOnListMap.get(Attributes.POSITION_ON_LIST_ATT));
			candidateTypes.add(positionOnList);
		}

		extraDataType.setListType(listTypes);
		extraDataType.setCandidateType(candidateTypes);

		return extraDataType;
	}

	/**
	 * Get key of AuthorizationType from a given id.
	 *
	 * @param voterCountByAuth
	 * @param authIdentification
	 * @return
	 */
	private static AuthorizationType getKeyFromMap(Map<AuthorizationType, List<VoterType>> voterCountByAuth, String authIdentification) {

		AuthorizationType key = null;

		if (voterCountByAuth != null && !voterCountByAuth.isEmpty()) {
			for (AuthorizationType k : voterCountByAuth.keySet()) {
				if (k != null && k.getAuthorizationIdentification().equals(authIdentification)) {
					key = k;
					break;
				}
			}
		}

		return key;
	}

	/**
	 * Gets authorization from a given id.
	 *
	 * @param authIdentification
	 * @return
	 */
	private static AuthorizationType getAuthorizationFromId(Configuration eVotingConfig, String authIdentification) {

		AuthorizationType authorization = null;

		if (eVotingConfig != null && eVotingConfig.getAuthorizations() != null && eVotingConfig.getAuthorizations().getAuthorization() != null
				&& !eVotingConfig.getAuthorizations().getAuthorization().isEmpty()) {
			for (AuthorizationType at : eVotingConfig.getAuthorizations().getAuthorization()) {
				if (at.getAuthorizationIdentification() != null && at.getAuthorizationIdentification().equals(authIdentification)) {
					authorization = at;
					break;
				}
			}
		}

		return authorization;
	}

	/**
	 * Get a map of attributes with translations.
	 *
	 * @param attributeList
	 * @param electionId
	 * @param language
	 * @return
	 * @throws ValidationException
	 */
	public static Map<String, String> getAttributeForListMap(List<AttributeList> attributeList, String language, String electionId)
			throws ValidationException {

		Map<String, String> attributeMap = new HashMap<>();

		if (attributeList != null && !attributeList.isEmpty()) {
			for (AttributeList att : attributeList) {
				if (att.getTranslation() != null && att.getTranslation().get(language) != null) {
					attributeMap.put(att.getKey(), att.getTranslation().get(language));
				} else {
					throw new ValidationException(
							"Missing translations for attribute " + att.getType() + " in uiProperties tag for election " + electionId,
							ErrorCode.CONTENT_NOT_VALID);

				}
			}
		}

		return attributeMap;
	}

	/**
	 * This method returns a map of apparentments. TypeApparentment parameter
	 * indicates if it returns apparentements or sousApparentments.
	 *
	 * @param electionInformation
	 * @param typeApparentment
	 * @return
	 */
	public static Map<String, ListUnionDescriptionType> getApparentments(ElectionInformationType electionInformation, int typeApparentment) {

		Map<String, ListUnionDescriptionType> unionListsByIdApp = new HashMap<>();

		if (electionInformation != null && electionInformation.getListUnion() != null && !electionInformation.getListUnion().isEmpty()) {
			for (ListUnionType listUnion : electionInformation.getListUnion()) {
				if (listUnion.getListUnionType().intValue() == typeApparentment && listUnion.getReferencedList() != null && !listUnion
						.getReferencedList().isEmpty()) {
					for (String list : listUnion.getReferencedList()) {
						unionListsByIdApp.put(list, listUnion.getListUnionDescription());
					}
				}
			}
		}

		return unionListsByIdApp;
	}

	/**
	 * This method returns the included certificate in the ballot box json file.
	 *
	 * @param ballotBoxPath
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param ballotBoxFilename
	 * @param electionInformationContentPath
	 * @param abCaChainPath
	 * @return
	 * @throws BaseException
	 */
	public static Map<String, String[]> getCertificateFromBallotBox(String ballotBoxPath, final String csrPath, final String electionExportPath,
			final String electionEventId, final String ballotBoxFilename, final String electionInformationContentPath,
			final List<String> abCaChainPath) throws BaseException {

		Map<String, String[]> certificateMap = new HashMap<>();
		VerifierJson verifierBB = new VerifierJson();

		// Get AB certificate
		String abCertificatePath = SignatureUtils.getCertificatePath(electionExportPath, electionEventId, csrPath);
		Certificate abCertificate = SignatureUtils.getCertificateFromPath(abCertificatePath);

		// Verify ballot box json
		String ballotBoxJsonPath = ballotBoxPath + File.separator + ballotBoxFilename;
		verifierBB.verifySignedJson(abCertificate, Paths.get(ballotBoxJsonPath), BallotBox.class, abCaChainPath);

		// Verify election information content json
		verifierBB.verifySignedJson(abCertificate, Paths.get(electionInformationContentPath), ElectionInformationContents.class, abCaChainPath);

		JsonFileUtils jsonUtils = new JsonFileUtils();
		try {
			// Ballot box
			BallotBox bb = jsonUtils.readFromFile(Paths.get(ballotBoxJsonPath), BallotBox.class);
			String[] signerCertificate = { bb.getBallotBoxCert() };
			certificateMap.put(ConverterConstants.SIGNER_CERTIFICATE, signerCertificate);

		} catch (FileHandlingException e) {
			String msg = "Getting certificate from:" + ballotBoxJsonPath + ". Cause: " + e.getLocalizedMessage();
			LogHelper.log(LogAction.SVV_KO, msg, LogSeverity.ERROR);
			throw new ValidationException(msg, ErrorCode.CONTENT_NOT_VALID);

		}

		try {
			// Election Information Content
			ElectionInformationContents eic = jsonUtils.readFromFile(Paths.get(electionInformationContentPath), ElectionInformationContents.class);
			String[] chainCertificates = { eic.getServicesCA(), eic.getElectionRootCA() };
			certificateMap.put(ConverterConstants.CHAIN_CERTIFICATES, chainCertificates);
		} catch (FileHandlingException e) {
			String msg = "Getting certificates from: " + electionInformationContentPath + ". Cause: " + e.getLocalizedMessage();
			LogHelper.log(LogAction.SVV_KO, msg, LogSeverity.ERROR);
			throw new ValidationException(msg, ErrorCode.CONTENT_NOT_VALID);
		}
		return certificateMap;
	}
}
