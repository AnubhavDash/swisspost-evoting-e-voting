/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.commons.locale.SupportedLocale;
import ch.post.it.evoting.backoffice.election.information.export.service.bean.ExportData;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;
import ch.post.it.evoting.configuration.core.export.rest.resource.ElectionEventExportResource;

/**
 * The Class ElectionEventExportResourceListBuilderTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class ElectionEventExportResourceListBuilderTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final ElectionEventExportResourceListBuilder classUnderTest = new ElectionEventExportResourceListBuilder();
	/**
	 * The mock general settings service.
	 */
	@Mock
	private GeneralSettingsService mockGeneralSettingsService;

	/**
	 * Test build.
	 */
	@Test
	public void testBuild() throws ParseException {

		/* Preparation */
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("myID");
		electionEvent.setTitle("title");
		electionEvent.setDescription("description");
		electionEvent.setAlias("alias");
		electionEvent.setStatus(Status.LOCKED);

		final DateFormat dateTimeFormat = new SimpleDateFormat(SupportedLocale.getDateAndTimeFormatForLanguageTag(Locale.UK.toLanguageTag()),
				Locale.UK);

		final LocalDateTime dateFrom = dateTimeFormat.parse("22/10/2015 00:00").toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
		final LocalDateTime dateTo = dateTimeFormat.parse("25/10/2015 01:00").toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();

		electionEvent.setDateFrom(dateFrom);
		electionEvent.setDateTo(dateTo);

		final ExportData exportData = new ExportData();
		exportData.getElectionEvents().add(electionEvent);

		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setExportOnlyLocked(true);
		final GeneralSettingsData generalSettingsData = new GeneralSettingsData();
		generalSettingsData.setGeneralSettings(new GeneralSettings());

		/* Expectations */
		Mockito.when(mockGeneralSettingsService.getGeneralSettings()).thenReturn(generalSettingsData);

		/* Execution */
		final List<ElectionEventExportResource> electionEventExportResources = classUnderTest.build(exportData);

		/* Verifications */
		final ElectionEventExportResource electionEventExportResource = electionEventExportResources.get(0);

		assertEquals("myID", electionEventExportResource.getId());
		assertEquals("title", electionEventExportResource.getDefaultTitle());
		assertEquals("description", electionEventExportResource.getDefaultDescription());
		assertEquals("alias", electionEventExportResource.getAlias());
		assertEquals("22/10/2015 00:00", electionEventExportResource.getDateFrom());
		assertEquals("25/10/2015 01:00", electionEventExportResource.getDateTo());
	}
}
