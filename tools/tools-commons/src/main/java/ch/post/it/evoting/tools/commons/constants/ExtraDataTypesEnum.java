/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.constants;

public enum ExtraDataTypesEnum {

	LIST("listType"),

	CANDIDATE("candidateType"),

	QUESTION("questionType"),

	ANSWER("answerType");

	private String value;

	ExtraDataTypesEnum(String value) {
		this.value = value;
	}

	/**
	 * @param v
	 * @return
	 */
	public static ExtraDataTypesEnum fromValue(String v) {
		for (ExtraDataTypesEnum c : ExtraDataTypesEnum.values()) {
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
