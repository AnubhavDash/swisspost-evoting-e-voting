/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.election.event.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyString;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.validation.AbstractBindingResult;
import org.springframework.validation.FieldError;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest.MODE_TYPE;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.configuration.core.commons.error.CustomAbstractBindingResult;
import ch.post.it.evoting.configuration.core.commons.security.FieldStrictnessValidator;
import ch.post.it.evoting.configuration.core.commons.validation.TimeZoneOffset;

/**
 * The Class CreateElectionEventRequestValidatorTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventDataValidatorTest {

	/**
	 * The Constant TITLE_MAX_LENGTH.
	 */
	private static final int TITLE_MAX_LENGTH = 100;

	/**
	 * The Constant ALIAS_MAX_LENGTH.
	 */
	private static final int ALIAS_MAX_LENGTH = 50;

	/**
	 * The Constant DESCRIPTION_MAX_LENGTH.
	 */
	private static final int DESCRIPTION_MAX_LENGTH = 200;
	/**
	 * The create election event request.
	 */
	private CreateUpdateElectionEventRequest createElectionEventRequest;
	/**
	 * The custom abstract binding result.
	 */
	private AbstractBindingResult customAbstractBindingResult;
	/**
	 * The class under test.
	 */
	@InjectMocks
	private ElectionEventDataValidator classUnderTest;
	/**
	 * The mock locale service.
	 */
	@Mock
	private LocaleService mockLocaleService;
	/**
	 * The mock election event service.
	 */
	@Mock
	private ElectionEventService mockElectionEventService;
	/**
	 * The field strictness validator.
	 */
	@Spy
	private final FieldStrictnessValidator fieldStrictnessValidator = new FieldStrictnessValidator();

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		customAbstractBindingResult = new CustomAbstractBindingResult("CustomBinding");

		createElectionEventRequest = new CreateUpdateElectionEventRequest();

		createElectionEventRequest.setTitle("Paris municipalty elections 2015");
		createElectionEventRequest.setAlias("Paris mun-el 2015");
		createElectionEventRequest.setDescription("French capital elections");
		createElectionEventRequest.setTimeZone("+05:00");
		createElectionEventRequest.setDateFrom("12/05/2015 23:15");
		createElectionEventRequest.setDateTo("15/07/2015 13:15");
		createElectionEventRequest.setGracePeriod("5555");
	}

	/**
	 * Test validate.
	 */
	@Test
	public void testValidate() throws ParseException {

		/* Preparation */
		String electionEventId = "1";

		ElectionEventData electionEventData = new ElectionEventData();
		ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId(electionEventId);
		DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		Date dateFrom = df.parse("22/05/2015 10:15");
		Date dateTo = df.parse("15/07/2015 19:15");
		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);
		electionEvent.setGracePeriod(5555);
		electionEventData.getElectionEvents().add(electionEvent);

		// Expectations
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);
		Mockito.when(mockLocaleService.isValidDateString(anyString(), anyString())).thenReturn(true);

		// executing
		classUnderTest.validate(createElectionEventRequest, customAbstractBindingResult);

		// verifying
		Mockito.verify(fieldStrictnessValidator, Mockito.times(5)).fieldContainsIllegalCharacter(anyString());
		assertEquals(0, customAbstractBindingResult.getFieldErrors().size());
	}

	/**
	 * Test validate title null.
	 */
	@Test
	public void testValidateTitleNull() {
		// executing
		classUnderTest.validateTitle(null, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("election.event.title.null", fieldError.getCode());
	}

	/**
	 * Test validate title empty.
	 */
	@Test
	public void testValidateTitleEmpty() {
		// executing
		classUnderTest.validateTitle("", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("election.event.title.empty", fieldError.getCode());
	}

	/**
	 * Test validate title too long.
	 */
	@Test
	public void testValidateTitleTooLong() {
		StringBuilder str = new StringBuilder();

		for (int i = 0; i < TITLE_MAX_LENGTH + 1; i++) {
			str.append("a");
		}

		// executing
		classUnderTest.validateTitle(str.toString(), customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("election.event.title.tooLong", fieldError.getCode());
	}

	/**
	 * Test validate title html tags.
	 */
	@Test
	public void testValidateTitleHtmlTags() {
		// executing
		classUnderTest.validateTitle("lkasdj<Paris Elections>blabla", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("election.event.title.htmlTags", fieldError.getCode());
	}

	/**
	 * Test validate title with change line.
	 */
	@Test
	public void testValidateTitleWithChangeLine() {
		// executing
		classUnderTest.validateTitle("lkasdj \n Paris Electionsblabla", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("title");
		assertEquals("election.event.title.contains.illegal.character", fieldError.getCode());
	}

	/**
	 * Test validate alias null.
	 */
	@Test
	public void testValidateAliasNull() {
		// executing
		classUnderTest.validateAlias(null, MODE_TYPE.CREATE, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("alias");
		assertNull(fieldError);
	}

	/**
	 * Test validate alias too long.
	 */
	@Test
	public void testValidateAliasTooLong() {
		StringBuilder str = new StringBuilder();

		for (int i = 0; i < ALIAS_MAX_LENGTH + 1; i++) {
			str.append("a");
		}

		// executing
		classUnderTest.validateAlias(str.toString(), MODE_TYPE.CREATE, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("alias");
		assertEquals("election.event.alias.tooLong", fieldError.getCode());
	}

	/**
	 * Test validate alias html tags.
	 */
	@Test
	public void testValidateAliasHtmlTags() {
		// executing
		classUnderTest.validateAlias("lkasdj<Paris mun-el 2015>blabla", MODE_TYPE.CREATE, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("alias");
		assertEquals("election.event.alias.htmlTags", fieldError.getCode());
	}

	/**
	 * Test validate description null.
	 */
	@Test
	public void testValidateDescriptionNull() {
		// executing
		classUnderTest.validateDescription(null, MODE_TYPE.CREATE, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("description");
		assertNull(fieldError);
	}

	/**
	 * Test validate description too long.
	 */
	@Test
	public void testValidateDescriptionTooLong() {
		StringBuilder str = new StringBuilder();

		for (int i = 0; i < DESCRIPTION_MAX_LENGTH + 1; i++) {
			str.append("a");
		}

		// executing
		classUnderTest.validateDescription(str.toString(), MODE_TYPE.CREATE, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("description");
		assertEquals("election.event.description.tooLong", fieldError.getCode());
	}

	/**
	 * Test validate description html tags.
	 */
	@Test
	public void testValidateDescriptionHtmlTags() {
		// executing
		classUnderTest.validateDescription("lkasdj<French capital elections>blabla", MODE_TYPE.CREATE, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("description");
		assertEquals("election.event.description.htmlTags", fieldError.getCode());
	}

	/**
	 * Test validate date format null.
	 */
	@Test
	public void testValidateDateFormatNull() {
		// stubbings
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// executing
		classUnderTest.validateDate("dateFrom", "12-05/2015 23:15", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("dateFrom");
		assertEquals("election.event.dateFrom.invalidFormat", fieldError.getCode());
	}

	/**
	 * Test validate date invalid format.
	 */
	@Test
	public void testValidateDateInvalidFormat() {
		// stubbing
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// executing
		classUnderTest.validateDate("dateFrom", "12-05/2015 23:15", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("dateFrom");
		assertEquals("election.event.dateFrom.invalidFormat", fieldError.getCode());
	}

	/**
	 * Test validate date no time.
	 */
	@Test
	public void testValidateDateNoTime() {
		// stubbing
		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// executing
		classUnderTest.validateDate("dateFrom", "2/5/2015", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("dateFrom");
		assertEquals("election.event.dateFrom.invalidFormat", fieldError.getCode());
	}

	/**
	 * Test validate to before from.
	 */
	@Test
	public void testValidateToBeforeFrom() {
		// stubbing
		Calendar cal = Calendar.getInstance();

		cal.set(2015, Calendar.DECEMBER, 27, 11, 56);
		Date dateFrom = cal.getTime();

		cal.set(2015, Calendar.DECEMBER, 27, 10, 56);
		Date dateTo = cal.getTime();

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// executing
		classUnderTest.validateFromAndTo(dateFrom, dateTo, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("dateTo");
		assertEquals("election.event.dateTo.beforeDateFrom", fieldError.getCode());
	}

	/**
	 * Test validate from and to equal.
	 */
	@Test
	public void testValidateFromAndToEqual() {
		// stubbing
		Calendar cal = Calendar.getInstance();

		cal.set(2015, Calendar.DECEMBER, 27, 11, 56);
		Date dateFrom = cal.getTime();

		cal.set(2015, Calendar.DECEMBER, 27, 11, 56);
		Date dateTo = cal.getTime();

		Mockito.when(mockLocaleService.getCurrentUserLocale()).thenReturn(Locale.UK);

		// executing
		classUnderTest.validateFromAndTo(dateFrom, dateTo, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("dateTo");
		assertEquals("election.event.dateTo.equals.dateFrom", fieldError.getCode());
	}

	/**
	 * Test time zone correct.
	 */
	@Test
	public void testTimeZoneCorrect() {
		// executing
		for (TimeZoneOffset offset : TimeZoneOffset.values()) {
			classUnderTest.validateTimeZone(offset.getTimeZoneOffset(), customAbstractBindingResult);
		}

		// verifying
		assertFalse(customAbstractBindingResult.hasErrors());
	}

	/**
	 * Test time zone invalid.
	 */
	@Test
	public void testTimeZoneInvalid() {
		// executing
		classUnderTest.validateTimeZone("+24:00", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("timeZone");
		assertEquals("election.event.timeZone.invalid.format", fieldError.getCode());
	}

	/**
	 * Test time zone null.
	 */
	@Test
	public void testTimeZoneNull() {
		// executing
		classUnderTest.validateTimeZone(null, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("timeZone");
		assertEquals("election.event.timeZone.null", fieldError.getCode());
	}

	/**
	 * Test time zone not available.
	 */
	@Test
	public void testTimeZoneNotAvailable() {
		// executing
		classUnderTest.validateTimeZone("+04:33", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("timeZone");
		assertEquals("election.event.timeZone.not.available", fieldError.getCode());
	}

	/**
	 * Test null grace period
	 */
	@Test
	public void testNUllGracePeriod() {
		// executing
		classUnderTest.validateElectionEventGracePeriod(null, customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("gracePeriod");

		assertEquals("electionEvent.gracePeriod.null", fieldError.getCode());

	}

	/**
	 * Test null grace period
	 */
	@Test
	public void testNotNumberGracePeriod() {
		// executing
		classUnderTest.validateElectionEventGracePeriod("invalid", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("gracePeriod");

		assertEquals("electionEvent.gracePeriod.notNumberOrNumberOutOfLimits", fieldError.getCode());

	}

	/**
	 * Test null grace period
	 */
	@Test
	public void testEmptyGracePeriod() {
		// executing
		classUnderTest.validateElectionEventGracePeriod("", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("gracePeriod");

		assertEquals("electionEvent.gracePeriod.empty", fieldError.getCode());

	}

	/**
	 * Test null grace period
	 */
	@Test
	public void testOutOfRangeGracePeriod() {
		// executing
		classUnderTest.validateElectionEventGracePeriod("999999999999999", customAbstractBindingResult);

		// verifying
		FieldError fieldError = customAbstractBindingResult.getFieldError("gracePeriod");

		assertEquals("electionEvent.gracePeriod.notNumberOrNumberOutOfLimits", fieldError.getCode());

	}

}
