/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.constants;

import java.util.Arrays;

/**
 * The enum Answer types enum.
 */
public enum AnswerTypesEnum {

	/**
	 * Answer yes no answer types enum.
	 */
	ANSWER_YES_NO(1, false, false),
	/**
	 * Answer yes no void answer types enum.
	 */
	ANSWER_YES_NO_VOID(2, true, false),
	/**
	 * Answer marked unmarked answer types enum.
	 */
	ANSWER_MARKED_UNMARKED(3, true, false),
	/**
	 * Answer initiative counter project answer types enum.
	 */
	ANSWER_INITIATIVE_COUNTER_PROJECT(4, true, true),
	/**
	 * Answer initiative counter proposition answer types enum.
	 */
	ANSWER_INITIATIVE_COUNTER_PROPOSITION(5, true, true),
	/**
	 * Answer object counter proposition answer types enum.
	 */
	ANSWER_OBJECT_COUNTER_PROPOSITION(6, true, true),
	/**
	 * Answer main sub proposal answer types enum.
	 */
	ANSWER_MAIN_SUB_PROPOSAL(7, true, true);

	private final int type;

	private final boolean requiresBlank;

	private final boolean tiebreakType;

	/**
	 * Instantiates a new Answer types enum.
	 *
	 * @param type          the type
	 * @param requiresBlank the requires blank
	 * @param tiebreakType  the tiebreak type
	 */
	AnswerTypesEnum(final int type, final boolean requiresBlank, final boolean tiebreakType) {
		this.type = type;
		this.requiresBlank = requiresBlank;
		this.tiebreakType = tiebreakType;
	}

	/**
	 * Value of answer types enum.
	 *
	 * @param type the type
	 * @return the answer types enum
	 */
	public static AnswerTypesEnum valueOf(final int type) {
		return Arrays.asList(AnswerTypesEnum.values()).stream().filter(x -> x.getType() == type).findFirst().get();
	}

	/**
	 * Get type int.
	 *
	 * @return the int
	 */
	public int getType() {
		return this.type;
	}

	/**
	 * Requires blank boolean.
	 *
	 * @return the boolean
	 */
	public boolean requiresBlank() {
		return this.requiresBlank;
	}

	/**
	 * Tiebreak type boolean.
	 *
	 * @return the boolean
	 */
	public boolean tiebreakType() {
		return tiebreakType;
	}
}
