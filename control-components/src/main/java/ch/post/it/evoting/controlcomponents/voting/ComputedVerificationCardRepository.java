/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting;

import org.springframework.data.repository.CrudRepository;

public interface ComputedVerificationCardRepository extends CrudRepository<ComputedVerificationCard, ComputedVerificationCardPrimaryKey> {
}
