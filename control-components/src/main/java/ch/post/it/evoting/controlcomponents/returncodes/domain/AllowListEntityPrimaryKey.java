/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.domain;

import java.io.Serializable;
import java.util.Objects;

public class AllowListEntityPrimaryKey implements Serializable {

	String electionEventID;

	String verificationCardSetID;

	public AllowListEntityPrimaryKey(String electionEventID, String verificationCardSetID) {
		this.electionEventID = electionEventID;
		this.verificationCardSetID = verificationCardSetID;
	}

	public AllowListEntityPrimaryKey() {
		// Needed by the repository.
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		AllowListEntityPrimaryKey that = (AllowListEntityPrimaryKey) o;
		return Objects.equals(electionEventID, that.electionEventID) && Objects.equals(verificationCardSetID,
				that.verificationCardSetID);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventID, verificationCardSetID);
	}
}
