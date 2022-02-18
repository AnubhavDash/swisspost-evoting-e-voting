/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.constants;

import java.math.BigInteger;
import java.util.Arrays;

/**
 * The OptionTypesEnum type
 */
public enum OptionTypesEnum {

	/**
	 * Yes option types enum.
	 */
	YES(1),
	/**
	 * No option types enum.
	 */
	NO(2),
	/**
	 * Blank option types enum.
	 */
	BLANK(3);

	private final int type;

	/**
	 * Instantiates a new Option types enum.
	 *
	 * @param type the type
	 */
	OptionTypesEnum(final int type) {
		this.type = type;
	}

	/**
	 * Instantiates a new Option types enum.
	 *
	 * @param type the type
	 */
	OptionTypesEnum(final BigInteger type) {
		this.type = type.intValue();
	}

	/**
	 * Value of option types enum.
	 *
	 * @param type the type
	 * @return the option types enum
	 */
	public static OptionTypesEnum valueOf(final int type) {
		return Arrays.asList(OptionTypesEnum.values()).stream().filter(x -> x.getType() == type).findFirst().get();
	}

	/**
	 * Get type int.
	 *
	 * @return the int
	 */
	public int getType() {
		return type;
	}
}
