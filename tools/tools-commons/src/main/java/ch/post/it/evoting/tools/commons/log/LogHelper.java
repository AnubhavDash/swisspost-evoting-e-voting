/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.log;

import org.slf4j.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.tools.commons.exception.ErrorCode;

/**
 * The type Log helper.
 */
public class LogHelper {

	private static final Logger FILE_LOGGER = LoggerFactory.getLogger("FILE_LOGGER");

	private static final Logger ERROR_LOGGER = LoggerFactory.getLogger("ERROR_LOGGER");

	private static final Logger STD_LOGGER = LoggerFactory.getLogger("STD_LOGGER");

	/**
	 * constructor
	 */
	private LogHelper() {

	}

	/**
	 * Log.
	 *
	 * @param action   the action
	 * @param msg      the msg
	 * @param severity the severity
	 */
	public static void log(final LogAction action, final String msg, final LogSeverity severity) {
		log(action, msg, null, severity);
	}

	/**
	 * Log.
	 *
	 * @param action
	 * @param e
	 * @param severity
	 */
	public static void log(final LogAction action, final Exception e, final LogSeverity severity) {
		log(action, e.getMessage(), null, severity);
	}

	/**
	 * Log.
	 *
	 * @param action    the action
	 * @param msg       the msg
	 * @param errorCode the error code
	 * @param severity  the severity
	 */
	public static void log(final LogAction action, final String msg, final ErrorCode errorCode, final LogSeverity severity) {

		putParam(LogKey.SEVERITY, severity.getText());
		putParam(LogKey.ACTION, action.name());
		putParam(LogKey.TEXT, action.getText());

		switch (severity) {
		case DEBUG:
			FILE_LOGGER.debug(action.getMessage(), msg);
			break;
		case INFO:
			FILE_LOGGER.info(action.getMessage(), msg);
			if (errorCode != null) {
				String code = String.valueOf(errorCode.getNumber());
				STD_LOGGER.info(code);
			}
			break;
		case WARNING:
			FILE_LOGGER.warn(action.getMessage(), msg);
			break;
		case ERROR:
			FILE_LOGGER.error(action.getMessage(), msg);
			if (errorCode != null) {
				String code = String.valueOf(errorCode.getNumber());
				ERROR_LOGGER.error(code);
			} else {
				STD_LOGGER.error(action.getMessage(), "ERROR: " + msg);
			}

			break;

		}
	}

	/**
	 * Log.
	 *
	 * @param action
	 * @param e
	 * @param errorCode
	 * @param severity
	 */
	public static void log(final LogAction action, final Exception e, final ErrorCode errorCode, final LogSeverity severity) {

		putParam(LogKey.SEVERITY, severity.getText());
		putParam(LogKey.ACTION, action.name());
		putParam(LogKey.TEXT, action.getText());

		switch (severity) {
		case DEBUG:
			FILE_LOGGER.debug(action.getMessage(), e.getMessage());
			break;
		case INFO:
			FILE_LOGGER.info(action.getMessage(), e.getMessage());
			if (errorCode != null) {
				String code = String.valueOf(errorCode.getNumber());
				STD_LOGGER.info(code);
			}
			break;
		case WARNING:
			FILE_LOGGER.warn(action.getMessage(), e.getMessage());
			break;
		case ERROR:
			FILE_LOGGER.error(action.getMessage(), e);
			if (errorCode != null) {
				String code = String.valueOf(errorCode.getNumber());
				ERROR_LOGGER.error(code);
			} else {
				STD_LOGGER.error(action.getMessage(), "ERROR: " + e.getMessage());
			}

			break;

		}
	}

	private static void putParam(final LogKey key, final String value) {
		if (value == null) {
			MDC.remove(key.name());
		} else {
			MDC.put(key.name(), value);
		}
	}
}
