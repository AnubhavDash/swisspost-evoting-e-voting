/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.ballotBox.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;

import org.apache.commons.validator.routines.DateValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.commons.locale.SupportedLocale;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;

/**
 * The Class BallotBoxDateRangesValidator.
 */
@Component
class BallotBoxDateRangesValidator {

	/**
	 * The locale service.
	 */
	private final LocaleService localeService;

	/**
	 * The field strictness validator.
	 */
	@Autowired
	private final FieldStrictnessValidator fieldStrictnessValidator;

	/**
	 * Instantiates a new ballot box date ranges validator.
	 *
	 * @param localeService            the locale service
	 * @param fieldStrictnessValidator the field strictness validator
	 */
	@Autowired
	public BallotBoxDateRangesValidator(final LocaleService localeService, final FieldStrictnessValidator fieldStrictnessValidator) {
		this.localeService = localeService;
		this.fieldStrictnessValidator = fieldStrictnessValidator;
	}

	/**
	 * Validate date.
	 *
	 * @param field   the field
	 * @param dateStr the date str
	 * @param errors  the errors
	 * @return the date
	 */
	public LocalDateTime validateDate(final String field, final String dateStr, final Errors errors) {

		if (dateStr == null) {
			LogUtil.error(field + " is null.");
			errors.rejectValue(field, "ballotBox." + field + ".null");
			return null;
		}

		final String languageTag = localeService.getCurrentUserLocale().toLanguageTag();

		if (fieldStrictnessValidator.fieldContainsIllegalCharacter(dateStr)) {
			LogUtil.error("Field contains illegal character.");
			errors.rejectValue(field, "ballotBox." + field + ".contains.illegal.character");
			return null;
		}

		final String trimDateStr = dateStr.trim();

		final String dateFormat = SupportedLocale.getDateAndTimeFormatForLanguageTag(languageTag);

		if (dateFormat == null) {
			LogUtil.error("Not supported date format");
			errors.rejectValue(field, "ballotBox." + field + ".invalidFormat");
			return null;
		}

		if (!localeService.isValidDateString(trimDateStr, languageTag)) {
			LogUtil.error("Invalid date format." + trimDateStr);
			LogUtil.error("Not supported date format");
			errors.rejectValue(field, "ballotBox." + field + ".invalidFormat");
			return null;
		}

		final Date date = DateValidator.getInstance().validate(trimDateStr, dateFormat, localeService.getCurrentUserLocale());

		if (date == null) {
			LogUtil.error("Invalid date format." + trimDateStr);
			errors.rejectValue(field, "ballotBox." + field + ".invalidFormat");
		}

		return date != null ? date.toInstant()
				.atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
	}

	/**
	 * Validate from and to.
	 *
	 * @param dateFrom the date from
	 * @param dateTo   the date to
	 * @param errors   the errors
	 */
	public void validateFromAndTo(final LocalDateTime dateFrom, final LocalDateTime dateTo, final Errors errors) {
		if (dateTo.isBefore(dateFrom)) {
			LogUtil.error("DateTo is before DateFrom.");
			errors.rejectValue("dateTo", "ballotBox.dateTo.before.dateFrom");
		}

		if (dateTo.equals(dateFrom)) {
			LogUtil.error("DateTo is equal to DateFrom.");
			errors.rejectValue("dateTo", "ballotBox.dateTo.equals.dateFrom");
		}
	}

	/**
	 * Validate whether the ballot box end date being greater than the election event end date
	 *
	 * @param ballotBoxTo     BallotBox date to.
	 * @param electionEventTo Election Event date to.
	 * @param errors          Filled, if the ballot box end date is greater than the election event end date.
	 */
	public void validateBallotBoxToAndElectionEventTo(final LocalDateTime ballotBoxTo, final LocalDateTime electionEventTo, final Errors errors) {
		if (ballotBoxTo.isAfter(electionEventTo)) {
			LogUtil.error("BallotBoxDateTo is after ElectionDateTo.");
			errors.rejectValue("BallotBoxDateTo", "ballotBox.dateTo.after.election.dateTo");
			errors.rejectValue("ElectionDateTo", electionEventTo.format(DateTimeFormatter.ISO_DATE_TIME));
		}
	}

	private Calendar normalizeDate(final Date date) {
		final Calendar calendar = Calendar.getInstance(localeService.getCurrentUserLocale());
		calendar.setTime(date);
		return calendar;
	}
}
