/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.csv;

import java.io.Serializable;

import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;

/**
 * The type Choice code.
 */
public class ChoiceCode implements Serializable {
	/**
	 * The constant QUOTATION_MARK.
	 */
	public static final String QUOTATION_MARK = "\"";
	/**
	 * The constant EMPTY_STRING.
	 */
	public static final String EMPTY_STRING = "";
	/**
	 *
	 */
	private static final long serialVersionUID = -8287199498068914873L;
	private String returnCode;

	private String primeNumber;

	/**
	 * Instantiates a new Choice code.
	 */
	public ChoiceCode() {
		//DO nothing
	}

	/**
	 * Instantiates a new Choice code.
	 *
	 * @param pair the pair
	 * @throws ValidationException the validation exception
	 */
	public ChoiceCode(String[] pair) throws ValidationException {
		if (pair.length < 2) {
			throw new ValidationException("Invalid return code and prime number pair found", ErrorCode.CONTENT_NOT_VALID);
		}
		setReturnCode(cleanReturnCode(pair[0]));
		if (getReturnCode().isEmpty()) {
			throw new ValidationException("Invalid return code and prime number pair found with no Return Code", ErrorCode.CONTENT_NOT_VALID);
		}
		setPrimeNumber(pair[1]);
		if (getPrimeNumber().isEmpty()) {
			throw new ValidationException("Invalid return code and prime number pair found with no Prime Number", ErrorCode.CONTENT_NOT_VALID);
		}
	}

	/**
	 * Gets return code.
	 *
	 * @return the return code
	 */
	public String getReturnCode() {
		return returnCode;
	}

	/**
	 * Sets return code.
	 *
	 * @param returnCode the return code
	 */
	public void setReturnCode(String returnCode) {
		this.returnCode = returnCode;
	}

	/**
	 * Gets prime number.
	 *
	 * @return the prime number
	 */
	public String getPrimeNumber() {
		return primeNumber;
	}

	/**
	 * Sets prime number.
	 *
	 * @param primeNumber the prime number
	 */
	public void setPrimeNumber(String primeNumber) {
		this.primeNumber = primeNumber;
	}

	private String cleanReturnCode(String s) {
		return s.replace(QUOTATION_MARK, EMPTY_STRING);
	}
}
