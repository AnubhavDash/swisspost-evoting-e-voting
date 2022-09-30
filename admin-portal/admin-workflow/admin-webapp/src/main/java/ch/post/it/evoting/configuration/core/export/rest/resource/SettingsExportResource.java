/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource;

/**
 * The Class SettingsExportResource.
 */
public class SettingsExportResource implements Comparable<SettingsExportResource> {

	/**
	 * The election event.
	 */
	private ResourceId electionEvent;

	/**
	 * Gets the election event.
	 *
	 * @return the electionEvent
	 */
	public ResourceId getElectionEvent() {
		if (electionEvent == null) {
			electionEvent = new ResourceId();
		}
		return electionEvent;
	}

	/**
	 * Compare to.
	 *
	 * @param other the other
	 * @return the int
	 * @see java.lang.Comparable#compareTo(java.lang.Object)
	 */
	@Override
	public int compareTo(final SettingsExportResource other) {
		final String otherOrderInt = other.getElectionEvent().getId();
		final String thisOrderInt = getElectionEvent().getId();
		return thisOrderInt.compareTo(otherOrderInt);
	}

	/**
	 * Hash code.
	 *
	 * @return the int
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((getElectionEvent().getId() == null) ? 0 : getElectionEvent().getId().hashCode());
		return result;
	}

	/**
	 * Equals.
	 *
	 * @param obj the obj
	 * @return true, if successful
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(final Object obj) {
		boolean equals = true;

		if (this == obj) {
			equals = true;
		} else if (obj == null || getClass() != obj.getClass()) {
			equals = false;
		} else {
			final SettingsExportResource other = (SettingsExportResource) obj;
			if (getElectionEvent().getId() == null) {
				if (other.getElectionEvent().getId() != null) {
					equals = false;
				}
			} else if (!getElectionEvent().getId().equals(other.getElectionEvent().getId())) {
				equals = false;
			}

		}
		return equals;
	}

}
