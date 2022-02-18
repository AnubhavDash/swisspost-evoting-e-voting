/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.exception;

/**
 * Enum for error codes
 */
public enum ErrorCode {
	/**
	 * Unexpected error error code.
	 */
	UNEXPECTED_ERROR(99),
	/**
	 * General error error code.
	 */
	GENERAL_ERROR(100),
	/**
	 * Invalid action error code.
	 */
	INVALID_ACTION(101),
	/**
	 * Missing parameter error code.
	 */
	MISSING_PARAMETER(102),
	/**
	 * Parameter not valid error code.
	 */
	PARAMETER_NOT_VALID(103),
	/**
	 * File not found error code.
	 */
	FILE_NOT_FOUND(104),
	/**
	 * Error parsing file error code.
	 */
	ERROR_PARSING_FILE(105),
	/**
	 * Content not valid error code.
	 */
	CONTENT_NOT_VALID(106),
	/**
	 * Usb not found error code.
	 */
	USB_NOT_FOUND(107),
	/**
	 * Success error code.
	 */
	SUCCESS(200);

	private final int number;

	/**
	 * Instantiates a new Error code.
	 *
	 * @param number the number
	 */
	ErrorCode(final int number) {
		this.number = number;
	}

	/**
	 * Gets number.
	 *
	 * @return the number
	 */
	public int getNumber() {
		return number;
	}

}
