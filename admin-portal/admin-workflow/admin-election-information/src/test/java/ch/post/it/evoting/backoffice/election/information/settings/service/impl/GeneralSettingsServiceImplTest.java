/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.settings.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.Optional;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.model.entity.GeneralSettings;
import ch.post.it.evoting.backoffice.election.information.model.repository.GeneralSettingsRepository;
import ch.post.it.evoting.backoffice.election.information.settings.service.GeneralSettingsService;
import ch.post.it.evoting.backoffice.election.information.settings.service.bean.GeneralSettingsData;

/**
 * The Class GeneralSettingsServiceImplTest.
 */
@RunWith(MockitoJUnitRunner.class)
public class GeneralSettingsServiceImplTest {

	/**
	 * The class under test.
	 */
	@InjectMocks
	private final GeneralSettingsService classUnderTest = new GeneralSettingsServiceImpl();

	/**
	 * The mock general settings repository.
	 */
	@Mock
	private GeneralSettingsRepository mockGeneralSettingsRepository;

	/**
	 * Test get general settings.
	 */
	@Test
	public void testGetGeneralSettings() {

		/* Preparation */
		final GeneralSettings generalSettings = new GeneralSettings();
		generalSettings.setId("0");
		generalSettings.setDefaultAuthTokenExpirationTime(0);
		generalSettings.setDefaultCertificatesValidityPeriod(1);
		generalSettings.setDefaultChallengeLength(2);
		generalSettings.setDefaultChallengeResponseExpirationTime(3);
		generalSettings.setDefaultMaximumNumberOfAttempts(4);
		generalSettings.setDefaultNumberVotesPerAuthToken(5);
		generalSettings.setDefaultNumberVotesPerVotingCard(6);
		generalSettings.setDefaultTranslationLocale("en-US");

		/* Expectations */
		Mockito.when(mockGeneralSettingsRepository.findById("0")).thenReturn(Optional.of(generalSettings));

		/* Execution */
		final GeneralSettingsData generalSettingsData = classUnderTest.getGeneralSettings();

		/* Verification */
		Mockito.verify(mockGeneralSettingsRepository).findById("0");
		assertNotNull(generalSettingsData);
		assertNotNull(generalSettingsData.getGeneralSettings());
		assertEquals("0", generalSettingsData.getGeneralSettings().getId());
	}

}
