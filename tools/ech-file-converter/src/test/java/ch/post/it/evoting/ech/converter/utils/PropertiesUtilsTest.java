/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.converter.utils;

import java.nio.file.Paths;
import java.util.Set;

import org.junit.Assert;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.AttributeProperties;
import ch.post.it.evoting.tools.commons.utils.XmlFileUtils;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class PropertiesUtilsTest {

	private final XmlFileUtils xmlFileUtils = new XmlFileUtils();
	private final Set<String> languageSet = BuildersUtils.getLanguageSet();
	private final PropertiesUtils propertiesUtils = new PropertiesUtils();

	@Test
	public void successfulReadingPropInContest() throws BaseException {

		String eVotingConfigPath = Paths.get("src/test/resources/utils/propertiesUtils/correctReading/configuration-anonymized.xml").toString();

		Configuration eVotingConfig = xmlFileUtils
				.parseXML(eVotingConfigPath, xmlFileUtils.getSchema(Constants.E_VOTING_CONFIG_XSD), Configuration.class);
		String electionId = "7673AAF9-A4D5-11E6-ACC2-00155D28151E";

		AttributeProperties properties = propertiesUtils.read(eVotingConfig, electionId, languageSet);

		Assert.assertNotNull(properties);
	}

	@Test
	public void successfulReadingPropInElection() throws BaseException {

		String eVotingConfigPath = Paths.get("src/test/resources/utils/propertiesUtils/correctReadingElection/configuration-anonymized.xml")
				.toString();

		Configuration eVotingConfig = xmlFileUtils
				.parseXML(eVotingConfigPath, xmlFileUtils.getSchema(Constants.E_VOTING_CONFIG_XSD), Configuration.class);
		String electionId = "7673AAF9-A4D5-11E6-ACC2-00155D28151E";

		AttributeProperties properties = propertiesUtils.read(eVotingConfig, electionId, languageSet);

		Assert.assertNotNull(properties);
	}

	@Test(expected = ValidationException.class)
	public void testShouldFailListAttributesNotStartingOne() throws BaseException {

		String eVotingConfigPath = Paths.get("src/test/resources/utils/propertiesUtils/listAttributeNotStartingFrom1/configuration-anonymized.xml")
				.toString();

		Configuration eVotingConfig = xmlFileUtils
				.parseXML(eVotingConfigPath, xmlFileUtils.getSchema(Constants.E_VOTING_CONFIG_XSD), Configuration.class);
		String electionId = "7673AAF9-A4D5-11E6-ACC2-00155D28151E";

		propertiesUtils.read(eVotingConfig, electionId, languageSet);
	}

	@Test(expected = ValidationException.class)
	public void testShouldFailCandidateAttributesNotStartingOne() throws BaseException {

		String eVotingConfigPath = Paths
				.get("src/test/resources/utils/propertiesUtils/candidateAttributeNotStartingFrom1/configuration-anonymized.xml").toString();

		Configuration eVotingConfig = xmlFileUtils
				.parseXML(eVotingConfigPath, xmlFileUtils.getSchema(Constants.E_VOTING_CONFIG_XSD), Configuration.class);
		String electionId = "7673AAF9-A4D5-11E6-ACC2-00155D28151E";

		propertiesUtils.read(eVotingConfig, electionId, languageSet);
	}

	@Test(expected = ValidationException.class)
	public void testShouldFailTranslationMissing() throws BaseException {

		String eVotingConfigPath = Paths.get("src/test/resources/utils/propertiesUtils/translationMissing/configuration-anonymized.xml").toString();

		Configuration eVotingConfig = xmlFileUtils
				.parseXML(eVotingConfigPath, xmlFileUtils.getSchema(Constants.E_VOTING_CONFIG_XSD), Configuration.class);
		String electionId = "7673AAF9-A4D5-11E6-ACC2-00155D28151E";

		propertiesUtils.read(eVotingConfig, electionId, languageSet);
	}

	@Test
	public void testApparentmentMissing() throws BaseException {

		String eVotingConfigPath = Paths.get("src/test/resources/utils/propertiesUtils/apparentmentPropMissing/configuration-anonymized.xml")
				.toString();

		Configuration eVotingConfig = xmlFileUtils
				.parseXML(eVotingConfigPath, xmlFileUtils.getSchema(Constants.E_VOTING_CONFIG_XSD), Configuration.class);
		String electionId = "7673AAF9-A4D5-11E6-ACC2-00155D28151E";

		AttributeProperties properties = propertiesUtils.read(eVotingConfig, electionId, languageSet);

		Assert.assertNotNull(properties);
		Assert.assertNotNull(properties.getApparentmentList());
		Assert.assertNotNull(properties.getApparentmentList().get(0));
		Assert.assertNull(properties.getApparentmentList().get(0).getTranslation());
	}

	@Test
	public void testInitialCumulMissing() throws BaseException {

		String eVotingConfigPath = Paths.get("src/test/resources/utils/propertiesUtils/initialCumulPropMissing/configuration-anonymized.xml")
				.toString();

		Configuration eVotingConfig = xmlFileUtils
				.parseXML(eVotingConfigPath, xmlFileUtils.getSchema(Constants.E_VOTING_CONFIG_XSD), Configuration.class);
		String electionId = "7673AAF9-A4D5-11E6-ACC2-00155D28151E";

		AttributeProperties properties = propertiesUtils.read(eVotingConfig, electionId, languageSet);

		Assert.assertNotNull(properties);
		Assert.assertNotNull(properties.getInitialAccumulationList());
		Assert.assertNotNull(properties.getInitialAccumulationList().get(0));
		Assert.assertNull(properties.getInitialAccumulationList().get(0).getTranslation());
	}
}
