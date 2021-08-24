/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.csv;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;

/**
 * The type Printing data csv row.
 */
public class PrintingDataCSVRow implements Serializable {
	/**
	 * The constant COMMA_DELIMITER.
	 */
	public static final String COMMA_DELIMITER = ",";
	/**
	 * The constant PAIR_DELIMITER.
	 */
	public static final String PAIR_DELIMITER = ":";
	/**
	 * The constant OPEN_BRAKET.
	 */
	public static final String OPEN_BRAKET = "{";
	/**
	 * The constant EMPTY_STRING.
	 */
	public static final String EMPTY_STRING = "";
	/**
	 * The constant CLOSE_BRAKET.
	 */
	public static final String CLOSE_BRAKET = "}";
	/**
	 *
	 */
	private static final long serialVersionUID = 1191692980379426020L;
	private String ballotId;

	private String ballotCastingKey;

	private String electionEventId;

	private String voteCastCode;

	private String verificationCardId;

	private String startVotingKey;

	private List<ChoiceCode> choiceCodes;

	private String votingCardId;

	private String votingCardAlias;

	/**
	 * Instantiates a new Printing data csv row.
	 */
	public PrintingDataCSVRow() {
		//Do nothing
	}

	/**
	 * Instantiates a new Printing data csv row.
	 *
	 * @param fields the fields
	 * @throws ECHValidationException the ech validation exception
	 */
	public PrintingDataCSVRow(String[] fields) throws ValidationException {

		if (fields.length < 8) {
			throw new ValidationException("Invalid printing data row found with incomplete data", ErrorCode.CONTENT_NOT_VALID);
		}

		this.votingCardId = fields[0].trim();
		if (getVotingCardId().isEmpty()) {
			throw new ValidationException("Printing data row with no VotingCardId", ErrorCode.CONTENT_NOT_VALID);
		}

		this.verificationCardId = fields[1].trim();
		if (getVerificationCardId().isEmpty()) {
			throw new ValidationException("Printing data row with no VerificationCardId", ErrorCode.CONTENT_NOT_VALID);
		}

		this.electionEventId = fields[2].trim();
		if (getElectionEventId().isEmpty()) {
			throw new ValidationException(
					"Printing data row for Voter with VerificationCardId " + getVerificationCardId() + " with no ElectionEventId",
					ErrorCode.CONTENT_NOT_VALID);
		}

		this.choiceCodes = getChoiceCodeMap(fields[3].trim());
		if (getChoiceCodes().isEmpty()) {
			throw new ValidationException("Printing data row for Voter with VerificationCardId " + getVerificationCardId() + " with no ChoiceCodes",
					ErrorCode.CONTENT_NOT_VALID);
		}

		this.ballotCastingKey = fields[4].trim();
		if (getBallotCastingKey().isEmpty()) {
			throw new ValidationException(
					"Printing data row for Voter with VerificationCardId " + getVerificationCardId() + " with no BallotCastingKey",
					ErrorCode.CONTENT_NOT_VALID);
		}

		this.voteCastCode = fields[5].trim();
		if (getVoteCastCode().isEmpty()) {
			throw new ValidationException("Printing data row for Voter with VerificationCardId " + getVerificationCardId() + " with no VoteCastCode",
					ErrorCode.CONTENT_NOT_VALID);
		}

		this.ballotId = fields[6].trim();
		if (getBallotId().isEmpty()) {
			throw new ValidationException("Printing data row for Voter with VerificationCardId " + getVerificationCardId() + " with no BallotId",
					ErrorCode.CONTENT_NOT_VALID);
		}

		this.startVotingKey = fields[7].trim();
		if (getStartVotingKey().isEmpty()) {
			throw new ValidationException(
					"Printing data row for Voter with VerificationCardId " + getVerificationCardId() + " with no StartVotingKey",
					ErrorCode.CONTENT_NOT_VALID);
		}

		if (fields.length == 9) {
			this.votingCardAlias = fields[8].trim();
			if (getVotingCardAlias().isEmpty()) {
				throw new ValidationException("Printing data row with no VotingCardAlias", ErrorCode.CONTENT_NOT_VALID);
			}
		}
	}

	/**
	 * Gets ballot id.
	 *
	 * @return the ballot id
	 */
	public String getBallotId() {
		return ballotId;
	}

	/**
	 * Gets election event id.
	 *
	 * @return the election event id
	 */
	public String getElectionEventId() {
		return electionEventId;
	}

	/**
	 * Gets choice codes.
	 *
	 * @return the choice codes
	 */
	public List<ChoiceCode> getChoiceCodes() {
		return choiceCodes;
	}

	/**
	 * Gets verification card id.
	 *
	 * @return the verification card id
	 */
	public String getVerificationCardId() {
		return verificationCardId;
	}

	/**
	 * Gets vote cast code.
	 *
	 * @return the vote cast code
	 */
	public String getVoteCastCode() {
		return voteCastCode;
	}

	/**
	 * Gets start voting key.
	 *
	 * @return the start voting key
	 */
	public String getStartVotingKey() {
		return startVotingKey;
	}

	/**
	 * Gets ballot casting key.
	 *
	 * @return the ballot casting key
	 */
	public String getBallotCastingKey() {
		return ballotCastingKey;
	}

	private List<ChoiceCode> getChoiceCodeMap(String field) throws ValidationException {
		List<ChoiceCode> choiceCodeMap = new ArrayList<>();
		ChoiceCode choiceCode;
		String[] choiceCodeList = cleanChoiceCodeList(field).split(COMMA_DELIMITER);
		for (String pair : choiceCodeList) {
			if (pair.trim().isEmpty()) {
				throw new ValidationException(
						"Empty return code and prime number pair found for Voter with VerificationCardId " + getVerificationCardId(),
						ErrorCode.CONTENT_NOT_VALID);
			}
			String[] pairList = pair.split(PAIR_DELIMITER);
			choiceCode = new ChoiceCode(pairList);
			choiceCodeMap.add(choiceCode);
		}
		return choiceCodeMap;
	}

	private String cleanChoiceCodeList(String field) {
		return field.replace(OPEN_BRAKET, EMPTY_STRING).replace(CLOSE_BRAKET, EMPTY_STRING);
	}

	/**
	 * Gets voting card id.
	 *
	 * @return the voting card id
	 */
	public String getVotingCardId() {
		return votingCardId;
	}

	/**
	 * Gets voting card alias.
	 *
	 * @return the voting card alias
	 */
	public String getVotingCardAlias() {
		return votingCardAlias;
	}

}
