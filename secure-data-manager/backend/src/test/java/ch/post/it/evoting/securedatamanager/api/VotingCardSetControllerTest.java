/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.api;

import static ch.post.it.evoting.securedatamanager.services.domain.model.status.Status.COMPUTING;
import static ch.post.it.evoting.securedatamanager.services.domain.model.status.Status.PRECOMPUTED;
import static ch.post.it.evoting.securedatamanager.services.domain.model.status.Status.SIGNED;
import static ch.post.it.evoting.securedatamanager.services.domain.model.status.Status.VCS_DOWNLOADED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.security.SignatureException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.util.ReflectionTestUtils;

import ch.post.it.evoting.securedatamanager.services.application.exception.ResourceNotFoundException;
import ch.post.it.evoting.securedatamanager.services.application.service.IdleStatusService;
import ch.post.it.evoting.securedatamanager.services.application.service.VotingCardSetComputationService;
import ch.post.it.evoting.securedatamanager.services.application.service.VotingCardSetDownloadService;
import ch.post.it.evoting.securedatamanager.services.application.service.VotingCardSetPrecomputationService;
import ch.post.it.evoting.securedatamanager.services.application.service.VotingCardSetPreparationService;
import ch.post.it.evoting.securedatamanager.services.application.service.VotingCardSetSignService;
import ch.post.it.evoting.securedatamanager.services.domain.model.votingcardset.VotingCardSetUpdateInputData;
import ch.post.it.evoting.securedatamanager.services.infrastructure.cc.PayloadStorageException;
import ch.post.it.evoting.securedatamanager.services.infrastructure.votingcardset.VotingCardSetRepository;

@ExtendWith(MockitoExtension.class)
@ContextConfiguration
class VotingCardSetControllerTest {

	private final String VALID_ELECTION_EVENT_ID = "17ccbe962cf341bc93208c26e911090c";
	private final String VALID_VOTING_CARD_SET_ID = "17ccbe962cf341bc93208c26e911090c";

	@Mock
	VotingCardSetDownloadService votingCardSetDownloadService;

	@Mock
	IdleStatusService idleStatusService;

	@Mock
	VotingCardSetRepository votingCardSetRepository;

	@Mock
	VotingCardSetPrecomputationService votingCardSetPrecomputationService;

	@Mock
	VotingCardSetSignService votingCardSetSignService;

	@Mock
	VotingCardSetComputationService votingCardSetComputationService;

	@Mock
	VotingCardSetPreparationService votingCardSetPreparationService;

	@InjectMocks
	VotingCardSetController votingCardSetController;

	@Test
	void testCorrectStatusTransition()
			throws PayloadStorageException, ResourceNotFoundException, IOException, SignatureException {

		ReflectionTestUtils.setField(votingCardSetController, "votingCardSetPrecomputationService", votingCardSetPrecomputationService);

		final HttpStatus statusCodePrecomputed = votingCardSetController.setVotingCardSetStatusPrecomputed(VALID_ELECTION_EVENT_ID,
				VALID_VOTING_CARD_SET_ID, new VotingCardSetUpdateInputData(null, null)).getStatusCode();
		assertEquals(HttpStatus.NO_CONTENT, statusCodePrecomputed);

		final HttpStatus statusCodeComputing = votingCardSetController.setVotingCardSetStatusComputing(VALID_ELECTION_EVENT_ID,
				VALID_VOTING_CARD_SET_ID).getStatusCode();
		assertEquals(HttpStatus.NO_CONTENT, statusCodeComputing);

		final HttpStatus statusCodeDownloaded = votingCardSetController.setVotingCardSetStatusDownloaded(VALID_ELECTION_EVENT_ID,
				VALID_VOTING_CARD_SET_ID).getStatusCode();
		assertEquals(HttpStatus.NO_CONTENT, statusCodeDownloaded);
	}
}
