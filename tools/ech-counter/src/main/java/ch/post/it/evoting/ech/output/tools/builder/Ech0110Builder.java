/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.output.tools.builder;

import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import ch.post.it.evoting.ech.results.counter.constants.Headers;
import ch.post.it.evoting.ech.results.counter.model.dto.CCountingCircle;
import ch.post.it.evoting.ech.results.counter.model.dto.ResultCounter;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ContestDescriptionInformationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0058._5.HeaderType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0058._5.SendingApplicationType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.Delivery;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.EventResultDelivery;
import ch.post.it.evoting.tools.commons.model.standard.ech_0110._3.ReportingBodyType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.ContestDescriptionInformationType.ContestDescriptionInfo;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.ContestType;
import ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.LanguageType;

/**
 * The type Ech 0110 builder.
 */
public class Ech0110Builder {

	/**
	 * Build delivery.
	 *
	 * @param eVotingConfig the eVotingConfig
	 * @param results       the results
	 * @return the delivery
	 * @throws BaseException the ech base exception
	 */
	public Delivery build(Configuration eVotingConfig, ResultCounter results) throws BaseException {

		try {
			LogHelper.log(LogAction.BUILD_ECH0110, "Starting creation of eCH-0110", LogSeverity.INFO);
			Delivery delivery = new Delivery();
			EventResultDelivery eventResult = new EventResultDelivery();
			eventResult.setReportingBody(getReportingBody());

			eventResult.setContestInformation(getContestInformation(eVotingConfig));

			// For each counting circle we will create results
			for (CCountingCircle customCC : results.getCountingCircles()) {
				LogHelper.log(LogAction.BUILD_ECH0110, "Building Counting circle " + customCC.getIdCountingCircle(), LogSeverity.INFO);

				CountingCircleBuilder builder = new CountingCircleBuilder();
				eventResult.getCountingCircleResults().add(builder.build(customCC, eVotingConfig));
			}

			delivery.setDeliveryHeader(getDeliveryHead());
			delivery.setResultDelivery(eventResult);

			LogHelper.log(LogAction.BUILD_ECH0110, "Creation of eCH-0110 finished", LogSeverity.INFO);

			return delivery;

		} catch (DatatypeConfigurationException e) {
			throw new BaseException("Error generating dates " + e, ErrorCode.GENERAL_ERROR);
		}
	}

	/**
	 * Method to get the reporting body info
	 *
	 * @return the reporting body info
	 * @throws DatatypeConfigurationException
	 */
	private ReportingBodyType getReportingBody() throws DatatypeConfigurationException {
		ReportingBodyType reportingBody = new ReportingBodyType();

		GregorianCalendar calendar = new GregorianCalendar();
		calendar.setTime(new Date());
		XMLGregorianCalendar date = DatatypeFactory.newInstance().newXMLGregorianCalendar(calendar);
		reportingBody.setCreationDateTime(date);
		reportingBody.setReportingBodyIdentification(Headers.REPORTING_BODY);
		return reportingBody;

	}

	/**
	 * Method to get the delivery head info
	 *
	 * @return the delivery head info
	 * @throws DatatypeConfigurationException
	 */
	private HeaderType getDeliveryHead() throws DatatypeConfigurationException {
		HeaderType header = new HeaderType();

		header.setSenderId(Headers.HEADER_SENDER_ID);
		header.setMessageId(String.valueOf(System.currentTimeMillis()));
		header.setMessageType(Headers.HEADER_MESSAGE_TYPE);
		GregorianCalendar calendar = new GregorianCalendar();
		calendar.setTime(new Date());
		XMLGregorianCalendar date = DatatypeFactory.newInstance().newXMLGregorianCalendar(calendar);
		header.setMessageDate(date);
		header.setAction(Headers.HEADER_ACTION);
		SendingApplicationType sat = new SendingApplicationType();
		sat.setManufacturer(Headers.HEADER_SAT_MANUFACTURER);
		sat.setProduct(Headers.HEADER_SAT_PRODUCT);
		sat.setProductVersion(Headers.HEADER_SAT_VERSION);
		header.setSendingApplication(sat);
		header.setTestDeliveryFlag(false);
		return header;

	}

	/**
	 * Method to get the contest information
	 *
	 * @param eVotingConfig
	 * @return
	 */
	private ContestType getContestInformation(Configuration eVotingConfig) {

		ContestType contestInformation = new ContestType();

		if (eVotingConfig != null && eVotingConfig.getContest() != null) {
			// Contest identification
			contestInformation.setContestIdentification(eVotingConfig.getContest().getContestIdentification());

			// Contest date
			contestInformation.setContestDate(eVotingConfig.getContest().getContestDate());

			// Contest description
			ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.ContestDescriptionInformationType contestDescription = new ch.post.it.evoting.tools.commons.model.standard.ech_0155._3.ContestDescriptionInformationType();
			List<ContestDescriptionInfo> descriptions = new ArrayList<ContestDescriptionInfo>();
			// Transform from description of config to description of ech0110
			for (ContestDescriptionInformationType.ContestDescriptionInfo desc : eVotingConfig.getContest().getContestDescription()
					.getContestDescriptionInfo()) {
				ContestDescriptionInfo descriptionToList = new ContestDescriptionInfo();
				// Set language
				LanguageType language = LanguageType.fromValue(desc.getLanguage().value());
				descriptionToList.setLanguage(language);
				// Set description
				descriptionToList.setContestDescription(desc.getContestDescription());
				descriptions.add(descriptionToList);
			}
			contestDescription.setContestDescriptionInfo(descriptions);
			contestInformation.setContestDescription(contestDescription);
		}

		return contestInformation;
	}
}
