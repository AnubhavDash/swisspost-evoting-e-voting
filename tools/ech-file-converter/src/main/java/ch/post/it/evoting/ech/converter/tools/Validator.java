/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.io.File;
import java.math.BigInteger;
import java.util.List;
import java.util.Set;

import ch.post.it.evoting.tools.commons.constants.AnswerTypesEnum;
import ch.post.it.evoting.tools.commons.exception.DirectoryException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionEvent;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionExport;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.BallotType.VariantBallot;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.ListType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.TieBreakInformationType;

/**
 * The type Validator.
 */
public class Validator {

	/**
	 * constructor
	 */
	private Validator() {

	}

	/**
	 * Validate election export.
	 *
	 * @param electionExport the election export
	 * @throws ValidationException the validation exception
	 */
	public static void validateElectionExport(ElectionExport electionExport) throws ValidationException {

		List<ElectionEvent> eeList = electionExport.getElectionEvents();

		if (eeList.isEmpty()) {
			throw new ValidationException("There is not election events in election export file", ErrorCode.CONTENT_NOT_VALID);
		}

		ElectionEvent eeEE = eeList.get(0);
		if (eeEE.getDateFrom() == null || eeEE.getDateFrom().isEmpty()) {
			throw new ValidationException("DateFrom in election_export file is null or empty", ErrorCode.CONTENT_NOT_VALID);
		}

		if (eeEE.getDateTo() == null || eeEE.getDateTo().isEmpty()) {
			throw new ValidationException("DateTo in election_export file is null or empty", ErrorCode.CONTENT_NOT_VALID);
		}

		if (electionExport.getBallots() == null || electionExport.getBallots().isEmpty()) {
			throw new ValidationException("Ballots in election_export file is null or empty", ErrorCode.CONTENT_NOT_VALID);
		}

		if (electionExport.getBallotBoxes() == null || electionExport.getBallotBoxes().isEmpty()) {
			throw new ValidationException("BallotBoxes in election_export file is null or empty", ErrorCode.CONTENT_NOT_VALID);
		}

	}

	/**
	 * Validate directory.
	 *
	 * @param directory the directory
	 * @throws DirectoryException the directory exception
	 */
	public static void validateDirectory(File directory) throws DirectoryException {
		if (!directory.exists()) {
			throw new DirectoryException("Directory " + directory.getPath() + " not found", ErrorCode.FILE_NOT_FOUND);
		}
	}

	/**
	 * Validate variant ballot.
	 *
	 * @param variantBallot the variant ballot
	 * @param proposalList  the proposal list
	 * @throws ValidationException the validation exception
	 */
	public static void validateVariantBallot(VariantBallot variantBallot, Set<String> proposalList) throws ValidationException {

		List<TieBreakInformationType> tieBreaks = variantBallot.getTieBreakInformation();

		for (TieBreakInformationType tieBreak : tieBreaks) {

			String questionId = tieBreak.getQuestionIdentification();

			if (tieBreak.getAnswerType() == null || tieBreak.getAnswerType().getAnswerType() == null) {
				throw new ValidationException("No answer type found for question " + questionId, ErrorCode.CONTENT_NOT_VALID);
			}

			//validate answertype is != 1,2,3
			int answerTypeValue = tieBreak.getAnswerType().getAnswerType().intValue();
			if (!AnswerTypesEnum.valueOf(answerTypeValue).tiebreakType()) {
				throw new ValidationException("Wrong answer type  (" + answerTypeValue + ") found in tiebreak question " + questionId,
						ErrorCode.CONTENT_NOT_VALID);
			}

			if (!proposalList.contains(tieBreak.getReferencedQuestion1())) {
				throw new ValidationException("Referenced question 1 " + tieBreak.getReferencedQuestion1() + " is not a proposal",
						ErrorCode.CONTENT_NOT_VALID);
			}

			if (!proposalList.contains(tieBreak.getReferencedQuestion2())) {
				throw new ValidationException("Referenced question 2 " + tieBreak.getReferencedQuestion2() + " is not a proposal",
						ErrorCode.CONTENT_NOT_VALID);
			}
		}
	}

	/**
	 * Is blank list boolean.
	 *
	 * @param list  the list
	 * @param seats the seats
	 * @return the boolean
	 */
	public static boolean isBlankList(ListType list, BigInteger seats) {

		/* A list is the blank list if:
		 *
		 * 1. totalPositionsOnList = emptyPositions = seats
		 * 2. Has no candidatePositions
		 *
		 * */

		return !(list.getCandidatePosition() != null && !list.getCandidatePosition().isEmpty()) && checkNumberOfSeats(seats,
				list.getEmptyListPositions(), list.getTotalPositionsOnList());

	}

	/**
	 * Method to validate the number of seats
	 *
	 * @param seats
	 * @param empty
	 * @param totalPositions
	 * @return the boolean
	 */
	private static boolean checkNumberOfSeats(BigInteger seats, BigInteger empty, BigInteger totalPositions) {

		return !(empty == null || totalPositions == null) && empty.equals(totalPositions) && empty.equals(seats);

	}

}
