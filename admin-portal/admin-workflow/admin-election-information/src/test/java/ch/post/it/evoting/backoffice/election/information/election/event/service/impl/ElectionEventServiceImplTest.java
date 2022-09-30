/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.event.service.impl;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Sort.Order;
import org.springframework.data.mapping.PropertyReferenceException;

import ch.post.it.evoting.backoffice.election.information.binding.service.AdministrationAuthorityAndElectionEventsBindingService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventCountersService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.ElectionEventService;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateElectionEventResponse;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.CreateUpdateElectionEventRequest;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventData;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventOverview;
import ch.post.it.evoting.backoffice.election.information.election.event.service.bean.ElectionEventPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventCounters;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventCountersRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.settings.service.ElectionEventSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.backoffice.election.information.tenant.TenantService;

/**
 * The Class ElectionEventServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventServiceImplTest {

	private static final String DEFAULT_WRITE_IN_ALPHABET = "I8Ohw6LDpsOgw6XDo8Okw6fDqcOqw6jDq8Otw67DrMOvw7HDs8O0w7LDuMO1w7bFk8O6w7vDucO8w7/DgcOCw4bDgMOFw4PDhMOHw4nDisOIw4vDjcONw4zDj8ORw5PDlMOYw5XDlsWSw5/DmsObw5nDnMW4QUJDREVGR0hJSktMTU7DkU9QUVJTw59UVVZXWFlaLWFiY2RlZmdoaWprbG1uw7FvcHFyc8OfdHV2d3h5eg==";

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEventService classUnderTest = new ElectionEventServiceImpl();
	/**
	 * The events.
	 */
	private final List<ElectionEvent> events = new ArrayList<>();
	/**
	 * The mocked election event repository.
	 */
	@Mock
	private ElectionEventRepository mockElectionEventRepository;
	/**
	 * The mocked election event.
	 */
	@Mock
	private ElectionEvent mockElectionEvent;
	/**
	 * The election event counters repository.
	 */
	@Mock
	private ElectionEventCountersRepository mockElectionEventCountersRepository;
	@Mock
	private TenantService mockTenantService;
	@Mock
	private GeneralSettingsService mockGeneralSettingsService;
	/**
	 * The mock election event settings service.
	 */
	@Mock
	private ElectionEventSettingsService mockElectionEventSettingsService;
	@Mock
	private AdministrationAuthorityAndElectionEventsBindingService administrationAuthorityAndElectionEventsBindingService;

	@Spy
	private ElectionEventCountersService spyedElectionEventCountersService = new ElectionEventCountersServiceImpl();

	/**
	 * Setup.
	 */
	@Before
	public void setup() {
		prepareElectionEvents();
	}

	/**
	 * Test get election events.
	 */
	@SuppressWarnings("unchecked")
	@Test
	public void testGetElectionEvents() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		final List<Order> orders = new ArrayList<>();
		orders.add(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		orders.add(new Order(Direction.ASC, "id").ignoreCase());

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, Sort.by(orders));
		final Page<ElectionEvent> pageResults = new PageImpl<>(events, pageRequest, 2);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findAll(pageRequest)).thenReturn(pageResults);

		/* Execution */
		final ElectionEventPage result = classUnderTest.getElectionEvents(pageNumber, pageSize, orderFieldNames, orderDirections);

		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(2, result.getTotalElements());
		assertEquals(5, result.getSize());
		assertEquals(2, result.getElectionEvents().size());
		assertThat(result.getElectionEvents(), hasItems(hasProperty("id", is("1")), hasProperty("id", is("2"))));

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findAll(pageRequest);
	}

	/**
	 * Test get election events null result.
	 */
	@Test
	public void testGetElectionEventsNullResult() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		final List<Order> orders = new ArrayList<>();
		orders.add(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		orders.add(new Order(Direction.ASC, "id").ignoreCase());

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, Sort.by(orders));

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findAll(pageRequest)).thenReturn(null);

		/* Execution */
		final ElectionEventPage result = classUnderTest.getElectionEvents(pageNumber, pageSize, orderFieldNames, orderDirections);

		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getElectionEvents().size());

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findAll(pageRequest);
	}

	/**
	 * Test get election events exception.
	 */
	@Test
	public void testGetElectionEventsException() {

		/* Preparation */
		final int pageNumber = 0;
		final int pageSize = 5;

		final String[] orderFieldNames = new String[1];
		orderFieldNames[0] = "title";

		final String[] orderDirections = new String[1];
		orderDirections[0] = "ASC";

		final List<Order> orders = new ArrayList<>();
		orders.add(new Order(Direction.ASC, orderFieldNames[0]).ignoreCase());
		orders.add(new Order(Direction.ASC, "id").ignoreCase());

		final PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, Sort.by(orders));

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findAll(pageRequest)).thenThrow(PropertyReferenceException.class);

		/* Execution */
		final ElectionEventPage result = classUnderTest.getElectionEvents(pageNumber, pageSize, orderFieldNames, orderDirections);

		assertNotNull(result);
		assertEquals(0, result.getNumber());
		assertEquals(0, result.getTotalElements());
		assertEquals(0, result.getSize());
		assertEquals(0, result.getElectionEvents().size());

		/* Verify */
		Mockito.verify(mockElectionEventRepository).findAll(pageRequest);
	}

	/**
	 * Test create election event happy path1.
	 */
	@Test
	public void testCreateElectionEventHappyPath1() {

		/* Preparation */
		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setTitle("Title");
		request.setDateFrom("12/12/2013 12:15");
		request.setDateTo("14/12/2015 12:15");
		request.setAlias("Alias");
		request.setDescription("Description");
		request.setGracePeriod("5555");

		final GeneralSettingsData generalSettingsData = prepareGeneralSettingsData();

		final ElectionEventCounters electionEventCounters = new ElectionEventCounters();

		/* Expectations */
		Mockito.when(mockElectionEvent.getId()).thenReturn("1");
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);
		Mockito.when(mockElectionEventRepository.save(Mockito.any(ElectionEvent.class))).thenReturn(mockElectionEvent);
		Mockito.when(mockElectionEventCountersRepository.save(Mockito.any(ElectionEventCounters.class))).thenReturn(electionEventCounters);

		/* Execution */
		final CreateElectionEventResponse response = classUnderTest.createElectionEvent(request, "en-GB");
		assertEquals("1", response.getId());

		/* Verify */
		Mockito.verify(mockElectionEvent, Mockito.atLeastOnce()).getId();
		Mockito.verify(spyedElectionEventCountersService, Mockito.times(1)).initialize(Mockito.any(ElectionEvent.class));

		Mockito.verify(mockTenantService).getTenantById(null);
	}

	/**
	 * Test create election event invalid from date.
	 */
	@Test
	public void testCreateElectionEventInvalidFromDate() {

		/* Preparation */
		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setDateFrom("invalid");
		request.setDateTo("14/12/2015");
		request.setAlias("Alias");
		request.setDescription("Description");

		final GeneralSettingsData generalSettingsData = prepareGeneralSettingsData();

		final ElectionEventSettings electionEventSettings = new ElectionEventSettings();

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		Mockito.when(mockElectionEventSettingsService.createFromGeneralSettings(generalSettingsData.getGeneralSettings()))
				.thenReturn(electionEventSettings);

		/* Execution */
		final CreateElectionEventResponse result = classUnderTest.createElectionEvent(request, "en-GB");
		assertEquals(1, result.getErrors().size());
	}

	/**
	 * Test create election event invalid to date.
	 */
	@Test
	public void testCreateElectionEventInvalidToDate() {

		/* Preparation */
		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setDateFrom("14/12/2015");
		request.setDateTo("invalid");
		request.setAlias("Alias");
		request.setDescription("Description");

		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setId("0");
		generalSettings.setDefaultAuthTokenExpirationTime(1);
		generalSettings.setDefaultCertificatesValidityPeriod(2);
		generalSettings.setDefaultChallengeLength(3);
		generalSettings.setDefaultChallengeResponseExpirationTime(4);
		generalSettings.setDefaultMaximumNumberOfAttempts(5);
		generalSettings.setDefaultNumberVotesPerAuthToken(6);
		generalSettings.setDefaultNumberVotesPerVotingCard(7);
		generalSettings.setDefaultTranslationLocale("en_US");
		generalSettings.setDefaultWriteInAlphabet(DEFAULT_WRITE_IN_ALPHABET);
		generalSettingsData.setGeneralSettings(generalSettings);

		final ElectionEventSettings electionEventSettings = new ElectionEventSettings();

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		Mockito.when(mockElectionEventSettingsService.createFromGeneralSettings(generalSettingsData.getGeneralSettings()))
				.thenReturn(electionEventSettings);

		/* Execution */
		final CreateElectionEventResponse result = classUnderTest.createElectionEvent(request, "en-GB");
		assertEquals(1, result.getErrors().size());
	}

	/**
	 * Test create election event null from date.
	 */
	@Test
	public void testCreateElectionEventNullFromDate() {

		/* Preparation */
		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setTitle("Title");
		request.setDateFrom(null);
		request.setDateTo("14/12/2015");
		request.setAlias("Alias");
		request.setDescription("Description");
		request.setGracePeriod("5555");

		final GeneralSettingsData generalSettingsData = prepareGeneralSettingsData();

		final ElectionEventSettings electionEventSettings = new ElectionEventSettings();

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		Mockito.when(mockElectionEventSettingsService.createFromGeneralSettings(generalSettingsData.getGeneralSettings()))
				.thenReturn(electionEventSettings);

		/* Execution */
		final CreateElectionEventResponse result = classUnderTest.createElectionEvent(request, "en-GB");
		assertEquals(1, result.getErrors().size());
	}

	/**
	 * Test create election event null to date.
	 */
	@Test
	public void testCreateElectionEventNullToDate() {

		/* Preparation */
		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setDateFrom("14/12/2015");
		request.setDateTo(null);
		request.setTenantId("100");
		request.setAlias("Alias");
		request.setDescription("Description");
		request.setTitle("Test title");

		final Tenant tenant = new Tenant();
		tenant.setId("100");
		tenant.setName("Swiss Post");

		final GeneralSettingsData generalSettingsData = prepareGeneralSettingsData();

		final ElectionEventSettings electionEventSettings = new ElectionEventSettings();
		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		Mockito.when(mockElectionEventSettingsService.createFromGeneralSettings(generalSettingsData.getGeneralSettings()))
				.thenReturn(electionEventSettings);

		Mockito.when(mockTenantService.getTenantById("100")).thenReturn(tenant);

		/* Execution */
		final CreateElectionEventResponse result = classUnderTest.createElectionEvent(request, "en-GB");

		assertEquals(1, result.getErrors().size());
	}

	/**
	 * Test create election event null grace period.
	 */
	@Test
	public void testCreateElectionEventNullGracePeriod() {

		/* Preparation */
		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setDateFrom("14/12/2015");
		request.setDateTo("14/12/2016");
		request.setAlias("Alias");
		request.setTitle("Test Title");
		request.setDescription("Description");
		request.setGracePeriod(null);

		final Tenant tenant = new Tenant();
		tenant.setId("100");
		tenant.setName("Swiss Post");

		request.setTenantId("100");

		final GeneralSettingsData generalSettingsData = prepareGeneralSettingsData();

		final ElectionEventSettings electionEventSettings = new ElectionEventSettings();

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		Mockito.when(mockElectionEventSettingsService.createFromGeneralSettings(generalSettingsData.getGeneralSettings()))
				.thenReturn(electionEventSettings);

		Mockito.when(mockTenantService.getTenantById("100")).thenReturn(tenant);

		/* Execution */
		final CreateElectionEventResponse result = classUnderTest.createElectionEvent(request, "en-GB");

		/* Verification */
		assertEquals(1, result.getErrors().size());

	}

	/**
	 * Test update election event happy path test1.
	 */
	@Test
	public void testUpdateElectionEventHappyPathTest1() {

		/* Preparation */
		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setDateFrom("14/12/2015 14:45");
		request.setDateTo("14/12/2015 14:50");
		request.setAlias("Alias");
		request.setDescription("Description");
		request.setTitle("Title1");
		request.setGracePeriod("5555");
		final ElectionEvent electionEvent = prepareElectionEvent();

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findById("1")).thenReturn(Optional.of(electionEvent));

		Mockito.when(mockElectionEventRepository.save(electionEvent)).thenReturn(electionEvent);

		Mockito.doNothing().when(administrationAuthorityAndElectionEventsBindingService)
				.bindAdministrationAuthorityToElectionEvent(electionEvent, null);

		/* Execution */
		final ElectionEventData result = classUnderTest.updateElectionEventById(request, "1", "en-GB");

		assertNotNull(result);
		assertEquals("1", result.getElectionEvents().get(0).getId());
	}

	/**
	 * Test update election event missing title field test1.
	 */
	@Test
	public void testUpdateElectionEventMissingTitleFieldTest1() {

		/* Preparation */
		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setDateFrom("14/12/2015 14:45");
		request.setDateTo("14/12/2015 14:50");
		request.setAlias("Alias");
		request.setDescription("Description");

		final ElectionEvent electionEvent = prepareElectionEvent();

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findById("1")).thenReturn(Optional.of(electionEvent));

		/* Execution */
		final ElectionEventData result = classUnderTest.updateElectionEventById(request, "1", "en-GB");

		assertNotNull(result);
		assertEquals("system.election.event.could.not.update", result.getErrors().get(0).getCode());
		assertEquals("ElectionEvent", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update election event null request test1.
	 */
	@Test
	public void testUpdateElectionEventNullRequestTest1() {

		/* Preparation */
		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setDateFrom("14/12/2015 14:45");
		request.setDateTo("14/12/2015 14:50");
		request.setAlias("Alias");
		request.setDescription("Description");

		final ElectionEvent electionEvent = prepareElectionEvent();

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findById("1")).thenReturn(Optional.of(electionEvent));

		/* Execution */
		final ElectionEventData result = classUnderTest.updateElectionEventById(null, "1", "en-GB");

		assertNotNull(result);
		assertEquals("entity.not.found", result.getErrors().get(0).getCode());
		assertEquals("ElectionEvent", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test update election event null election event test1.
	 */
	@Test
	public void testUpdateElectionEventNullElectionEventTest1() {

		/* Preparation */
		final CreateUpdateElectionEventRequest request = new CreateUpdateElectionEventRequest();
		request.setDateFrom("14/12/2015 14:45");
		request.setDateTo("14/12/2015 14:50");
		request.setAlias("Alias");
		request.setDescription("Description");

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findById("1")).thenReturn(Optional.empty());

		/* Execution */
		final ElectionEventData result = classUnderTest.updateElectionEventById(null, "1", "en-GB");

		assertNotNull(result);
		assertEquals("entity.not.found", result.getErrors().get(0).getCode());
		assertEquals("ElectionEvent", result.getErrors().get(0).getResource());
		assertEquals("N/A", result.getErrors().get(0).getField());
	}

	/**
	 * Test get election event by id happy path1.
	 */
	@Test
	public void testGetElectionEventByIdHappyPath1() {
		/* Preparation */
		final Calendar date = Calendar.getInstance();
		date.set(2015, Calendar.JANUARY, 1);

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findById("1")).thenReturn(Optional.of(prepareElectionEvent()));

		/* Execution */
		final ElectionEventData result = classUnderTest.getElectionEventById("1");

		assertNotNull(result);
		assertNotNull(result.getElectionEvents());
		assertEquals(0, result.getErrors().size());
		assertEquals("1", result.getElectionEvents().get(0).getId());
		assertEquals("Title 1", result.getElectionEvents().get(0).getTitle());
		assertEquals("Alias1", result.getElectionEvents().get(0).getAlias());
		assertEquals(Status.NEW, result.getElectionEvents().get(0).getStatus());
		assertEquals("dec1", result.getElectionEvents().get(0).getDescription());
	}

	/**
	 * Test get election event by id not found.
	 */
	@Test
	public void testGetElectionEventByIdNotFound() {

		/* Expectations */
		Mockito.when(mockElectionEventRepository.findById("1")).thenReturn(Optional.empty());

		/* Execution */
		final ElectionEventData result = classUnderTest.getElectionEventById("1");

		assertNotNull(result);
		assertEquals(0, result.getElectionEvents().size());
		assertEquals("ElectionEvent", result.getErrors().get(0).getResource());
		assertEquals("id", result.getErrors().get(0).getField());
		assertEquals("system.election.event.not.found", result.getErrors().get(0).getCode());

	}

	/**
	 * Test get election event overview no election event.
	 */
	@Test
	public void testGetElectionEventOverviewNoElectionEvent() {

		// Preparation
		final String electionEventId = "1";

		// Stubbing
		when(mockElectionEventCountersRepository.findByElectionEventId(electionEventId)).thenReturn(null);

		// Execution
		final ElectionEventOverview electionEventOverview = classUnderTest.getElectionEventOverview(electionEventId);

		// Verification
		assertEquals("system.election.event.not.found", electionEventOverview.getErrors().get(0).getCode());
	}

	/**
	 * Prepare election events.
	 */
	private void prepareElectionEvents() {
		final Calendar date = Calendar.getInstance();
		date.set(2015, Calendar.JANUARY, 1);

		final ElectionEvent e1 = new ElectionEvent();
		e1.setId("1");
		e1.setAlias("Alias1");
		e1.setStatus(Status.NEW);
		e1.setDescription("dec1");
		e1.setCreated(date.getTime());
		e1.setLastModified(date.getTime());
		e1.setTitle("Title 1");

		final ElectionEvent e2 = new ElectionEvent();
		e2.setId("2");
		e2.setAlias("Alias2");
		e2.setStatus(Status.NEW);
		e2.setDescription("dec2");
		e2.setCreated(date.getTime());
		e2.setLastModified(date.getTime());
		e2.setTitle("Title 2");

		events.add(e1);
		events.add(e2);
	}

	/**
	 * Prepare election event.
	 *
	 * @return the election event
	 */
	private ElectionEvent prepareElectionEvent() {
		final Calendar date = Calendar.getInstance();
		date.set(2015, Calendar.JANUARY, 1);
		final ElectionEvent e1 = new ElectionEvent();
		e1.setId("1");
		e1.setAlias("Alias1");
		e1.setStatus(Status.NEW);
		e1.setDescription("dec1");
		e1.setCreated(date.getTime());
		e1.setLastModified(date.getTime());
		e1.setTitle("Title 1");
		return e1;
	}

	private GeneralSettingsData prepareGeneralSettingsData() {
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setId("0");
		generalSettings.setDefaultAuthTokenExpirationTime(1);
		generalSettings.setDefaultCertificatesValidityPeriod(2);
		generalSettings.setDefaultChallengeLength(3);
		generalSettings.setDefaultChallengeResponseExpirationTime(4);
		generalSettings.setDefaultMaximumNumberOfAttempts(5);
		generalSettings.setDefaultNumberVotesPerAuthToken(6);
		generalSettings.setDefaultNumberVotesPerVotingCard(7);
		generalSettings.setDefaultTranslationLocale("en_US");
		generalSettings.setDefaultWriteInAlphabet(DEFAULT_WRITE_IN_ALPHABET);
		generalSettingsData.setGeneralSettings(generalSettings);

		return generalSettingsData;
	}
}
