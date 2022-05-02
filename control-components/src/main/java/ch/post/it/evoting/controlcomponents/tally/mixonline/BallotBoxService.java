/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.tally.mixonline;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.post.it.evoting.controlcomponents.VerificationCardSetEntity;
import ch.post.it.evoting.controlcomponents.VerificationCardSetService;

@Service
public class BallotBoxService {

	private final BallotBoxRepository ballotBoxRepository;
	private final VerificationCardSetService verificationCardSetService;

	public BallotBoxService(final BallotBoxRepository ballotBoxRepository,
			final VerificationCardSetService verificationCardSetService) {
		this.ballotBoxRepository = ballotBoxRepository;
		this.verificationCardSetService = verificationCardSetService;
	}

	@Transactional
	public BallotBoxEntity save(final String ballotBoxId, final String verificationCardSetId, final boolean testBallotBox) {
		validateUUID(ballotBoxId);
		checkNotNull(verificationCardSetId);

		final VerificationCardSetEntity verificationCardSetEntity = verificationCardSetService.getVerificationCardSet(
				verificationCardSetId);
		final BallotBoxEntity ballotBoxEntity = new BallotBoxEntity(ballotBoxId, verificationCardSetEntity, testBallotBox);
		return ballotBoxRepository.save(ballotBoxEntity);
	}

	@Transactional
	public boolean exists(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		return ballotBoxRepository.existsByBallotBoxId(ballotBoxId);
	}

	@Transactional
	public BallotBoxEntity getBallotBox(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		return ballotBoxRepository.findByBallotBoxId(ballotBoxId)
				.orElseThrow(() -> new IllegalStateException(String.format("Ballot box not found. [ballotBoxId: %s]", ballotBoxId)));
	}

	@Transactional
	public boolean isMixed(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		final BallotBoxEntity ballotBoxEntity = getBallotBox(ballotBoxId);
		return ballotBoxEntity.isMixed();
	}

	@Transactional
	public BallotBoxEntity setMixed(final String ballotBoxId) {
		validateUUID(ballotBoxId);

		final BallotBoxEntity ballotBoxEntity = getBallotBox(ballotBoxId);
		ballotBoxEntity.setMixed(true);

		return ballotBoxRepository.save(ballotBoxEntity);
	}
}
