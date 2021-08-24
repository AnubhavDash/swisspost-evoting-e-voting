/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.constants;

public enum EaTypesEnum {

	YEAR_OF_BIRTH("birthYear"),

	DATE_OF_BIRTH("birthDate");

	private String value;

	EaTypesEnum(String value) {
		this.value = value;
	}

	/**
	 * @param v
	 * @return
	 */
	public static EaTypesEnum fromValue(String v) {
		for (EaTypesEnum c : EaTypesEnum.values()) {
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
