/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.returncodes;

import java.util.Objects;
import java.util.UUID;

/**
 * Basic implementation of {@link Correlated}:
 */
public class CorrelatedSupport implements Correlated {
	private UUID correlationId;

	/**
	 * Constructor.
	 */
	public CorrelatedSupport() {
	}

	/**
	 * Constructor.
	 *
	 * @param correlationId the correlation identifier.
	 */
	public CorrelatedSupport(UUID correlationId) {
		setCorrelationId(correlationId);
	}

	@Override
	public UUID getCorrelationId() {
		return correlationId;
	}

	@Override
	public void setCorrelationId(UUID correlationId) {
		this.correlationId = correlationId;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final CorrelatedSupport that = (CorrelatedSupport) o;
		return Objects.equals(correlationId, that.correlationId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(correlationId);
	}
}
