/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.domain.model.ballotbox;

import java.util.List;

import ch.post.it.evoting.securedatamanager.services.application.exception.DatabaseException;
import ch.post.it.evoting.securedatamanager.services.domain.model.EntityRepository;

/**
 * Interface providing operations on ballot boxes.
 */
public interface BallotBoxRepository extends EntityRepository {

	/**
	 * Returns the ballot id from the ballot box identified by the given ballotBoxId.
	 *
	 * @param ballotBoxId identifies the ballot box where to search.
	 * @return the ballot identifier.
	 */
	String getBallotId(String ballotBoxId);

	/**
	 * Lists the aliases of the ballot boxes which belongs to the specified ballot.
	 *
	 * @param ballotId the ballot identifier
	 * @return the aliases
	 * @throws DatabaseException failed to list aliases.
	 */
	List<String> listAliases(String ballotId);

	/**
	 * Updates the content of a ballotBox with the alias of its related ballot
	 *
	 * @param id - the id of the ballot box to update
	 */
	void updateRelatedBallotAlias(List<String> id);

	/**
	 * Returns the ballot boxes corresponding to a specific electoral authority ID
	 *
	 * @param id the electoralAuthorityId
	 * @return the ballot boxes in JSON format
	 */
	String findByElectoralAuthority(String id);

	/**
	 * Lists the ballot boxes corresponding to a specific election event ID
	 *
	 * @param electionEventId the election event identifier
	 * @return the ballot boxes in JSON format
	 * @throws DatabaseException failed to list the ballot boxes
	 */
	String listByElectionEvent(String electionEventId);
}
