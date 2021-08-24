/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.LanguageType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.EIContest;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Question;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Texts;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.Translation;

/**
 * The type Translations builder.
 */
public class TranslationsBuilder {

	private static String LOCALE = "-CH";

	private List<String> languagesUsed;

	private List<String> languageToUse;

	public TranslationsBuilder() {
		languageToUse = new ArrayList<>();
		languageToUse.add(LanguageType.DE.value());
		languageToUse.add(LanguageType.FR.value());
		languageToUse.add(LanguageType.RM.value());
		languageToUse.add(LanguageType.IT.value());

		languagesUsed = new ArrayList<>();
	}

	/**
	 * Create a list of translations.
	 *
	 * @param eVotingConfig
	 * @return the list of translations of contests
	 */
	public List<Translation> getTranslationList(Configuration eVotingConfig) throws ValidationException {

		List<Translation> translationList = new ArrayList<>();

		// Get default language as first translation to add
		String nextLanguage = eVotingConfig.getContest().getContestDefaultLanguage().value();
		languagesUsed.add(nextLanguage);

		while (nextLanguage != null) {
			ContestsBuilder contestBuilder = new ContestsBuilder(nextLanguage, eVotingConfig);
			List<EIContest> contests = contestBuilder.generateContests();
			for (EIContest contest : contests) {
				Translation translation = createTranslation(contest, nextLanguage);
				translationList.add(translation);
			}
			nextLanguage = getNextLanguage();
		}

		return translationList;
	}

	/**
	 * Create a Translation for a contest in a language
	 *
	 * @param contest
	 * @param language
	 * @return the translation
	 */
	private Translation createTranslation(EIContest contest, String language) {

		Translation translation = new Translation();

		translation.setEntityId(contest.getEntityId());
		translation.setLocale(language + LOCALE);

		Texts texts = new Texts();
		texts.setDescription(contest.getDescription());
		texts.setTitle(contest.getTitle());
		texts.setExplanationText(contest.getExplanationText());
		texts.setAttributes(contest.getAttributes());
		deleteChoicesFromQuestion(contest.getQuestions());
		texts.setQuestions(contest.getQuestions());
		texts.setExtraDataTypes(contest.getExtraDataTypes());

		translation.setTexts(texts);

		return translation;
	}

	/**
	 * This method delete choices from given question.
	 *
	 * @param questionList
	 */
	private void deleteChoicesFromQuestion(List<Question> questionList) {

		if (questionList != null && !questionList.isEmpty()) {
			questionList.stream().forEach(q -> q.getChoices().clear());
		}
	}

	/**
	 * Get a language not used yet in translations.
	 *
	 * @return the language
	 */
	private String getNextLanguage() {

		String nextLanguage = null;

		for (String language : languageToUse) {
			if (!languagesUsed.contains(language)) {
				nextLanguage = language;
				languagesUsed.add(nextLanguage);
				break;
			}
		}

		return nextLanguage;
	}
}
