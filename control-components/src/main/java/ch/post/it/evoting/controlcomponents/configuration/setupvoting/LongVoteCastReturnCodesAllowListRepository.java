/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.setupvoting;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(propagation = Propagation.MANDATORY)
public interface LongVoteCastReturnCodesAllowListRepository extends CrudRepository<LongVoteCastReturnCodesAllowListEntity, Long> {

	@Query("select e from LongVoteCastReturnCodesAllowListEntity e where e.verificationCardSetEntity.verificationCardSetId = ?1")
	Optional<LongVoteCastReturnCodesAllowListEntity> findByVerificationCardSetId(final String verificationCardSetId);
}
