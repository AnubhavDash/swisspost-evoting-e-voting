/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(propagation = Propagation.MANDATORY)
public interface VerificationCardSetRepository extends CrudRepository<VerificationCardSetEntity, Long> {

	Optional<VerificationCardSetEntity> findByVerificationCardSetId(final String verificationCardSetId);

	@Transactional(isolation = Isolation.SERIALIZABLE)
	List<VerificationCardSetEntity> findAllByVerificationCardSetIdIn(final Set<String> verificationCardSetId);

	boolean existsByVerificationCardSetId(final String verificationCardSetId);

}
