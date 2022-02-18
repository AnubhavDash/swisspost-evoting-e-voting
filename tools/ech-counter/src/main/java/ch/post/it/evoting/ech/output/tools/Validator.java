/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.output.tools;

import java.math.BigInteger;

import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.BallotResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.StandardBallotResultType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.VariantBallotResultType.TieBreak;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.VariantBallotResultType.TieBreak.CountInFavourOf;

public class Validator {

	public void validateBallot(BallotResultType ballot) throws ValidationException {

		if (ballot == null) {
			throw new ValidationException("Created ballot is null", ErrorCode.CONTENT_NOT_VALID);
		}

		validateVariantBallot(ballot);
	}

	private void validateVariantBallot(BallotResultType ballot) throws ValidationException {

		if (ballot.getVariantBallot() != null) {
			if (ballot.getVariantBallot().getQuestionInformation() != null && !ballot.getVariantBallot().getQuestionInformation().isEmpty()) {
				for (StandardBallotResultType stdQuestion : ballot.getVariantBallot().getQuestionInformation()) {
					BigInteger accountedBallotsTotal = BigInteger.ZERO;

					if (stdQuestion.getCountOfAnswerEmpty() != null && stdQuestion.getCountOfAnswerEmpty().getTotal() != null
							&& stdQuestion.getCountOfAnswerYes() != null && stdQuestion.getCountOfAnswerYes().getTotal() != null
							&& stdQuestion.getCountOfAnswerNo() != null && stdQuestion.getCountOfAnswerNo().getTotal() != null) {
						accountedBallotsTotal = stdQuestion.getCountOfAnswerYes().getTotal().add(stdQuestion.getCountOfAnswerNo().getTotal())
								.add(stdQuestion.getCountOfAnswerEmpty().getTotal());
					}

					if (!accountedBallotsTotal.equals(ballot.getCountOfAccountedBallotsTotal().getTotal())) {
						throw new ValidationException("The number of 'yes' answers plus the number of 'no' answers "
								+ "plus the number of empty answers is not equal to accounted ballots in question " + stdQuestion
								.getQuestionIdentification(), ErrorCode.CONTENT_NOT_VALID);
					}
				}
			}

			if (ballot.getVariantBallot().getTieBreak() != null && !ballot.getVariantBallot().getTieBreak().isEmpty()) {
				for (TieBreak tb : ballot.getVariantBallot().getTieBreak()) {
					BigInteger accountedBallotsTotal = BigInteger.ZERO;

					if (tb.getCountInFavourOf() != null && !tb.getCountInFavourOf().isEmpty()) {
						for (CountInFavourOf coif : tb.getCountInFavourOf()) {
							if (coif.getCountOfValidAnswers() != null && coif.getCountOfValidAnswers().getTotal() != null) {
								accountedBallotsTotal = accountedBallotsTotal.add(coif.getCountOfValidAnswers().getTotal());
							}
						}
					}

					if (tb.getCountOfAnswerEmpty() != null && tb.getCountOfAnswerEmpty().getTotal() != null) {
						accountedBallotsTotal = accountedBallotsTotal.add(tb.getCountOfAnswerEmpty().getTotal());
					}

					if (!accountedBallotsTotal.equals(ballot.getCountOfAccountedBallotsTotal().getTotal())) {
						throw new ValidationException("The number of 'yes' answers plus the number of 'no' answers "
								+ "plus the number of empty answers is not equal to accounted ballots in question " + tb.getQuestionIdentification(),
								ErrorCode.CONTENT_NOT_VALID);
					}
				}
			}
		}
	}
}
