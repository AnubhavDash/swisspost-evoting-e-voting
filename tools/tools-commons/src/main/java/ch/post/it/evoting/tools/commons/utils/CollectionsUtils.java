/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import ch.post.it.evoting.tools.commons.exception.DuplicateElementException;
import ch.post.it.evoting.tools.commons.exception.ElementNotFoundException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;

public class CollectionsUtils {
	/**
	 * constructor
	 */
	private CollectionsUtils() {

	}

	/**
	 * Find single t.
	 *
	 * @param <T>              the type parameter
	 * @param predicate        the predicate
	 * @param list             the list
	 * @param notFoundMessage  the not found message
	 * @param duplicateMessage the duplicate message
	 * @return the t
	 * @throws DuplicateElementException the ech duplicate element exception
	 * @throws ElementNotFoundException  the element not found exception
	 */
	public static <T> T findSingle(Predicate<? super T> predicate, List<T> list, String notFoundMessage, String duplicateMessage) {

		List<T> filtered = list.stream().filter(predicate).limit(2).collect(Collectors.toList());
		if (filtered.size() == 2) {
			throw new DuplicateElementException(duplicateMessage, ErrorCode.CONTENT_NOT_VALID);
		}
		if (filtered.isEmpty()) {
			throw new ElementNotFoundException(notFoundMessage, ErrorCode.CONTENT_NOT_VALID);
		}
		return filtered.get(0);
	}
}
