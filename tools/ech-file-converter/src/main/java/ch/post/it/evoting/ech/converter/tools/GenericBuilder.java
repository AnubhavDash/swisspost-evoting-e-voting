/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.util.Calendar;

import javax.xml.datatype.XMLGregorianCalendar;

import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;

/**
 * The type Generic builder.
 */
public class GenericBuilder {

	/**
	 * Limit the characters of a string.
	 *
	 * @param name       the name
	 * @param characters the characters
	 * @return the string
	 */
	public String limitChars(String name, int characters) {
		if (name.length() > characters) {
			return name.substring(0, characters) + "...";
		} else {
			return name;
		}
	}

	/**
	 * Gets time zone.
	 *
	 * @param date the date
	 * @return the time zone
	 * @throws ValidationException the validation exception
	 */
	public String getTimeZone(XMLGregorianCalendar date) throws ValidationException {

		Calendar cal = date.toGregorianCalendar();
		String timeZone = cal.getTimeZone().getID();
		if (timeZone.contains(ConverterConstants.GMT)) {
			return timeZone.replace(ConverterConstants.GMT, "");
		} else {
			throw new ValidationException("No timezone found in dates", ErrorCode.CONTENT_NOT_VALID);
		}

	}

}
