/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.constants;

public enum EaTypesEnum {

	YEAR_OF_BIRTH("birthYear"),

	DATE_OF_BIRTH("birthDate");

	private final String value;

	EaTypesEnum(final String value) {
		this.value = value;
	}

	/**
	 * @param v
	 * @return
	 */
	public static EaTypesEnum fromValue(final String v) {
		for (final EaTypesEnum c : EaTypesEnum.values()) {
			if (c.value.equals(v)) {
				return c;
			}
		}
		throw new IllegalArgumentException(v);
	}

	public String getValue() {
		return value;
	}

}
