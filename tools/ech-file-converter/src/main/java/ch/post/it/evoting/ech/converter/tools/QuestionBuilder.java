/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.converter.tools;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidatePositionType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidateTextInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.CandidateType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListDescriptionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ListType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Question;

public class QuestionBuilder {

	private String language;

	/**
	 * Instantiates a new Lists builder.
	 *
	 * @param language the language
	 */
	public QuestionBuilder(String language) {
		this.language = language;
	}

	/**
	 * Method to create a list of questions for the election
	 *
	 * @param electionInformation
	 * @param hasInitialCumul
	 * @param onlyCandidates
	 * @return list of questions
	 */
	public List<Question> createQuestions(final ElectionInformationType electionInformation, final boolean hasInitialCumul,
			final boolean onlyCandidates) {

		List<Question> questionList = new ArrayList<>();

		if (!onlyCandidates) {
			Question questionForList = createQuestionForList(electionInformation);
			questionList.add(questionForList);
		}

		Question questionForCandidate = createQuestionForCandidate(electionInformation, hasInitialCumul, onlyCandidates);
		questionList.add(questionForCandidate);

		return questionList;
	}

	/**
	 * Create a question for list.
	 *
	 * @param electionInformation
	 * @return the question
	 */
	private Question createQuestionForList(final ElectionInformationType electionInformation) {
		Question question = new Question();

		// Set default value
		question.setAlias(Constants.QUESTION_LIST);
		question.setAccumulation(ConverterConstants.DEFAULT_ACCUMULATION);
		// write in for list always false
		question.setWriteIn(ConverterConstants.QUESTION_WRITE_IN);
		question.setMin(ConverterConstants.DEFAULT_MIN_LISTS);
		question.setMax(ConverterConstants.QUESTION_MAX);
		question.setFusions(new ArrayList<>());

		// Set variable value
		List<String> choicesForList = new ArrayList<>();
		for (ListType list : electionInformation.getList()) {
			if (!list.isListEmpty()) {
				choicesForList.add(list.getListIdentification());
			} else {
				// List identification
				question.setBlankAlias(list.getListIdentification());
				// Text for blank list
				question.setBlankText(getBlankTextForList(list));
				// Set blank alias candidate list
				if (list.getCandidatePosition() != null && !list.getCandidatePosition().isEmpty()) {
					question.setBlankAliasCandidateList(
							list.getCandidatePosition().stream().map(c -> c.getCandidateListIdentification()).collect(Collectors.toList()));
				}
			}
		}
		question.setChoices(choicesForList);

		return question;
	}

	/**
	 * Create a question for candidate.
	 *
	 * @param electionInformation
	 * @param hasInitialCumul
	 * @param onlyCandidates
	 * @return the question
	 */
	private Question createQuestionForCandidate(final ElectionInformationType electionInformation, final boolean hasInitialCumul,
			final boolean onlyCandidates) {
		Question question = new Question();

		// Default value depending on the election
		question.setAlias(Constants.QUESTION_CANDIDATE);
		question.setAccumulation(String.valueOf(electionInformation.getElection().getCandidateAccumulation()));
		question.setWriteIn(String.valueOf(electionInformation.getElection().isWriteInsAllowed()));
		question.setMin(electionInformation.getElection().getMinimalCandidateSelectionInList().toString());
		question.setMax(String.valueOf(electionInformation.getElection().getNumberOfMandates()));
		question.setFusions(new ArrayList<List<String>>());

		// Variable value
		List<String> choicesForCandidates = new ArrayList<>();
		if (onlyCandidates) {
			// Question for only candidates
			choicesForCandidates.addAll(getChoicesForCandidates(null, electionInformation.getCandidate()));
			for (ListType list : electionInformation.getList()) {
				if (list.isListEmpty()) {
					// Text for blank candidate
					question.setBlankText(getBlankTextForCandidate(list));

					// Set blank alias candidate list
					if (list.getCandidatePosition() != null && !list.getCandidatePosition().isEmpty()) {
						question.setBlankAliasCandidateList(
								list.getCandidatePosition().stream().map(c -> c.getCandidateListIdentification()).collect(Collectors.toList()));
					}
				}
			}
		} else {
			// Question when list and candidates
			for (ListType list : electionInformation.getList()) {
				if (!list.isListEmpty()) {
					choicesForCandidates.addAll(getChoicesForCandidates(list.getCandidatePosition(), null));

				} else {
					// Text for blank candidate
					question.setBlankText(getBlankTextForCandidate(list));
				}
			}

			// Checking alliance
			List<List<String>> fusions = null;
			if (!hasInitialCumul) {
				fusions = getFusions(electionInformation.getList());
				if (fusions != null) {
					question.setFusions(fusions);
				}
			}
		}
		question.setChoices(choicesForCandidates);

		return question;
	}

	/**
	 * Get fusion list
	 *
	 * @param lists
	 * @return the list of lists
	 */
	private List<List<String>> getFusions(List<ListType> lists) {

		List<List<String>> fusions = null;

		if (lists != null && !lists.isEmpty()) {
			fusions = new ArrayList<>();

			// If there is initialAccumulation too
			// this solution is not valid
			List<CandidatePositionType> candidateList = lists.stream().filter(list -> !list.isListEmpty()).map(l -> l.getCandidatePosition())
					.flatMap(List::stream).collect(Collectors.toList());

			for (CandidatePositionType candidateToTest : candidateList) {
				List<String> fusionForACandidate = new ArrayList<>();
				if (candidateToTest.getCandidateListIdentification() != null && candidateToTest.getCandidateIdentification() != null) {
					for (CandidatePositionType c : candidateList) {
						if (c.getCandidateIdentification() != null && c.getCandidateIdentification()
								.equals(candidateToTest.getCandidateIdentification()) && c.getCandidateListIdentification() != null && !c
								.getCandidateListIdentification().equals(candidateToTest.getCandidateListIdentification()) && !isAnAddedCandidate(
								c.getCandidateListIdentification(), fusions)) {
							fusionForACandidate.add(c.getCandidateListIdentification());
						}
					}
					if (!fusionForACandidate.isEmpty()) {
						fusionForACandidate.add(candidateToTest.getCandidateListIdentification());
						fusions.add(fusionForACandidate);
					}
				}
			}
		}

		return fusions;
	}

	/**
	 * Check if candidate was added in list.
	 *
	 * @param candidateListIdentification
	 * @param fusions
	 * @return isInList
	 */
	private boolean isAnAddedCandidate(String candidateListIdentification, List<List<String>> fusions) {

		boolean isInList = false;

		if (candidateListIdentification != null && fusions != null && !fusions.isEmpty()) {
			for (List<String> f : fusions) {
				for (String s : f) {
					if (candidateListIdentification.equals(s)) {
						isInList = true;
						break;
					}
				}
			}
		}

		return isInList;
	}

	/**
	 * Method to get a list of candidates ids
	 *
	 * @param candidatePositionList
	 * @param candidateList
	 * @return the list of strings
	 */
	private List<String> getChoicesForCandidates(List<CandidatePositionType> candidatePositionList, List<CandidateType> candidateList) {
		List<String> candidatesList = new ArrayList<>();

		if (candidatePositionList != null) {
			for (CandidatePositionType candPosition : candidatePositionList) {
				candidatesList.add(candPosition.getCandidateListIdentification());
			}
		}
		if (candidateList != null) {
			for (CandidateType candidate : candidateList) {
				candidatesList.add(candidate.getCandidateIdentification());
			}
		}

		return candidatesList;
	}

	/**
	 * Get blank text of list
	 *
	 * @param list
	 * @return the blank text
	 */
	private String getBlankTextForList(ListType list) {

		String blankText = "";

		for (ListDescriptionInformationType.ListDescriptionInfo listDescriptionInfo : list.getListDescription().getListDescriptionInfo()) {
			if (listDescriptionInfo.getLanguage() != null && listDescriptionInfo.getLanguage().value().equals(getLanguage())) {
				blankText = listDescriptionInfo.getListDescription();
			}
		}

		return blankText;
	}

	/**
	 * Get blank text of candidates
	 *
	 * @param list
	 * @return the blank text
	 */
	private String getBlankTextForCandidate(ListType list) {

		String blankText = "";

		if (list.getCandidatePosition() != null && !list.getCandidatePosition().isEmpty()) {
			// All descriptions of candidates are equals, so
			// first description is get as reference
			CandidatePositionType blankCandidate = list.getCandidatePosition().get(0);
			// Search language
			for (CandidateTextInformationType.CandidateTextInfo candDescriptionInfo : blankCandidate.getCandidateTextOnPosition()
					.getCandidateTextInfo()) {
				if (candDescriptionInfo.getLanguage() != null && candDescriptionInfo.getLanguage().value().equals(getLanguage())) {
					blankText = candDescriptionInfo.getCandidateText();
				}
			}
		}

		return blankText;
	}

	/**
	 * @return the language
	 */
	public String getLanguage() {
		return language;
	}

}
