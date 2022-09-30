/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateElectionEventResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.configuration.core.dataImport.exception.FullElectionEventDataImportProxyException;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotBoxImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.BallotImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ContestImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectionEventImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ElectoralAuthorityImport;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventDataImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventImportResponse;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportedObjectRelation;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.VotingCardSetImport;
import ch.post.it.evoting.configuration.core.dataImport.service.FullElectionEventDataImportProxy;
import ch.post.it.evoting.configuration.core.election.event.service.ElectionEventProxy;

/**
 * The Class FullElectionEventDataImportProxyImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class FullElectionEventDataImportProxyImplTest {

	public static final String TENANT_ID = "100";

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final FullElectionEventDataImportProxy classUnderTest = new FullElectionEventDataImportProxyImpl();

	/**
	 * The mock election event data import transformer.
	 */
	@Mock
	private ElectionEventDataImportTransformer mockElectionEventDataImportTransformer;
	@Mock
	private FullElectionEventDataImportValidator mockFullElectionEventDataImportValidator;
	@Mock
	private ContestFullDataImportHandler mockContestFullDataImportHandler;
	@Mock
	private BallotFullDataImportHandler mockBallotFullDataImportHandler;
	@Mock
	private ElectoralAuthorityFullDataImportHandler mockElectoralAuthorityFullDataImportHandler;
	@Mock
	private BallotBoxFullDataImportHandler mockBallotBoxFullDataImportHandler;
	@Mock
	private VotingCardSetFullDataImportHandler mockVotingCardSetFullDataImportHandler;
	@Mock
	private ElectionEventProxy mockElectionEventProxy;

	private FullElectionEventDataImportRequest fullElectionEventDataImportRequest;

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		fullElectionEventDataImportRequest = prepareRequest();
	}

	/**
	 * Test store imported data happy path.
	 *
	 * @throws FullElectionEventDataImportProxyException the full election event data import proxy exception
	 */
	@Test
	@SuppressWarnings("unchecked")
	public void testStoreImportedDataHappyPath() throws FullElectionEventDataImportProxyException {

		final CreateElectionEventResponse createElectionEventResponse = new CreateElectionEventResponse();

		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setTenantId(TENANT_ID);

		/* Expectations */
		Mockito.when(mockElectionEventProxy.createElectionEvent(Mockito.any(CreateUpdateElectionEventRequest.class)))
				.thenReturn(createElectionEventResponse);
		Mockito.when(mockElectionEventDataImportTransformer
						.fromImportToElectionEventCreateRequest(Mockito.any(ElectionEventImport.class)))
				.thenReturn(request);

		/* Execution */
		final FullElectionEventImportResponse fullElectionEventImportResponse = classUnderTest
				.storeImportedData(fullElectionEventDataImportRequest);

		/* Verification */
		assertNotNull(fullElectionEventImportResponse);

	}

	@Test(expected = FullElectionEventDataImportProxyException.class)
	@SuppressWarnings("unchecked")
	public void testStoreImportedDataCreateElectionEventErrors() throws FullElectionEventDataImportProxyException {

		/* Preparation */
		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = prepareRequest();

		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setTenantId(TENANT_ID);

		final CreateElectionEventResponse createElectionEventResponse = new CreateElectionEventResponse();
		createElectionEventResponse.getErrors().add(ResponseError.createError("test", "test", "test"));

		/* Expectations */

		Mockito.when(mockElectionEventDataImportTransformer
						.fromImportToElectionEventCreateRequest(Mockito.any(ElectionEventImport.class)))
				.thenReturn(request);
		Mockito.when(mockElectionEventProxy.createElectionEvent(Mockito.any(CreateUpdateElectionEventRequest.class)))
				.thenReturn(createElectionEventResponse);

		Mockito.doNothing().when(mockFullElectionEventDataImportValidator)
				.validate(Mockito.any(FullElectionEventDataImportRequest.class), Mockito.any(
						Errors.class));

		/* Execution */
		final FullElectionEventImportResponse fullElectionEventImportResponse = classUnderTest
				.storeImportedData(fullElectionEventDataImportRequest);

		/* Verification */
		assertNotNull(fullElectionEventImportResponse);

	}

	/**
	 * Prepare request.
	 *
	 * @return the full election event data import request
	 */
	private FullElectionEventDataImportRequest prepareRequest() {

		final FullElectionEventDataImportRequest fullElectionEventDataImportRequest = new FullElectionEventDataImportRequest();

		final List<ElectionEventImport> electionEventImports = new ArrayList<>();
		final ElectionEventImport electionEventImport = new ElectionEventImport();
		electionEventImport.setAlias("alias");
		electionEventImport.setDateFrom("12/12/2012 12:12");
		electionEventImport.setDateTo("12/12/2013 12:12");
		electionEventImport.setDescription("description");
		electionEventImport.setTimeZone("timezone");
		electionEventImport.setTitle("title");
		electionEventImport.setGracePeriod("4444");

		final List<BallotImport> ballots = new ArrayList<>();
		final BallotImport ballotImport = new BallotImport();
		ballotImport.setAlias("alias");
		ballotImport.setDescription("description");
		ballotImport.setEntityId("bid1");
		ballotImport.setTitle("title");
		final List<ImportedObjectRelation> relC1s = new ArrayList<>();
		final ImportedObjectRelation c1 = new ImportedObjectRelation();
		c1.setEntityId("vid1");
		relC1s.add(c1);
		ballotImport.setContests(relC1s);
		ballots.add(ballotImport);
		electionEventImport.setBallots(ballots);

		final List<ContestImport> contests = new ArrayList<>();
		final ContestImport contestImport = new ContestImport();
		contestImport.setAlias("alias");
		contestImport.setDescription("description");
		contestImport.setEntityId("vid1");
		contestImport.setExplanationText("ExplText");
		contestImport.setTitle("title");
		contests.add(contestImport);
		electionEventImport.setContests(contests);

		final List<BallotBoxImport> ballotBoxes = new ArrayList<>();
		final BallotBoxImport ballotBoxImport = new BallotBoxImport();
		ballotBoxImport.setAlias("alias");
		ballotBoxImport.setDateFrom("12/12/2012 12:12");
		ballotBoxImport.setDateTo("12/12/2013 12:12");
		ballotBoxImport.setDescription("description");
		ballotBoxImport.setEntityId("bbid");
		ballotBoxImport.setTimeZone("timezone");
		ballotBoxImport.setTitle("title");
		ballotBoxImport.setGracePeriod("444");
		final ImportedObjectRelation b1 = new ImportedObjectRelation();
		b1.setEntityId("bid1");
		final ImportedObjectRelation ea1 = new ImportedObjectRelation();
		ea1.setEntityId("eaid1");
		ballotBoxImport.setBallot(b1);
		ballotBoxImport.setElectoralAuthority(ea1);
		ballotBoxes.add(ballotBoxImport);
		electionEventImport.setBallotBoxes(ballotBoxes);

		final List<VotingCardSetImport> votingCardSets = new ArrayList<>();
		final VotingCardSetImport votingCardSetImport = new VotingCardSetImport();
		votingCardSetImport.setAlias("alias");
		votingCardSetImport.setDescription("description");
		votingCardSetImport.setEntityId("vcid1");
		votingCardSetImport.setNumberOfVotingCardsToGenerate("3");
		votingCardSetImport.setTitle("title");
		final ImportedObjectRelation bb1 = new ImportedObjectRelation();
		bb1.setEntityId("bbid1");
		votingCardSetImport.setBallotBox(bb1);
		votingCardSets.add(votingCardSetImport);
		electionEventImport.setVotingCardSets(votingCardSets);

		final List<ElectoralAuthorityImport> electoralAuthorities = new ArrayList<>();
		final ElectoralAuthorityImport electoralAuthorityImport = new ElectoralAuthorityImport();
		electoralAuthorityImport.setAlias("alias");
		electoralAuthorityImport.setDescription("description");
		electoralAuthorityImport.setEntityId("eaid1");
		electoralAuthorityImport.setTitle("title");
		electoralAuthorities.add(electoralAuthorityImport);
		electionEventImport.setElectoralAuthorities(electoralAuthorities);

		electionEventImports.add(electionEventImport);
		fullElectionEventDataImportRequest.setElectionEvents(electionEventImports);

		return fullElectionEventDataImportRequest;
	}

}
