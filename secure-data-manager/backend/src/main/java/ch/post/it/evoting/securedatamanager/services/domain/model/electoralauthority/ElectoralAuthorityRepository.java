/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.domain.model.electoralauthority;

import java.util.List;

import ch.post.it.evoting.securedatamanager.services.application.exception.DatabaseException;
import ch.post.it.evoting.securedatamanager.services.domain.model.EntityRepository;

/**
 * Interface for operations on the repository of electoral authority.
 */
public interface ElectoralAuthorityRepository extends EntityRepository {

	/**
	 * Updates the related ballot box(es).
	 *
	 * @param list The list of identifiers of the electoral authorities where to update the
	 *             identifiers of the related ballot boxes.
	 */
	void updateRelatedBallotBox(List<String> list);

	/**
	 * Lists the electoral authorities matching a specific election event ID.
	 *
	 * @param electionEventId the election event identifier
	 * @return the electoral authorities in JSON format
	 * @throws DatabaseException failed to list the electoral authorities
	 */
	String listByElectionEvent(String electionEventId);
}
