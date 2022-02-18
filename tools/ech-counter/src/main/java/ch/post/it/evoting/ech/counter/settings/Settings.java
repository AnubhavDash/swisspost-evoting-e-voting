/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.counter.settings;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import com.beust.jcommander.Parameter;

import ch.post.it.evoting.ech.counter.constants.Arguments;
import ch.post.it.evoting.tools.commons.exception.ArgumentException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;

/**
 * The type Settings.
 */
public class Settings {

	private static final String DEFAULT_LOG_FOLDER = "logs" + File.separator;

	private static final String DEFAULT_LOG_EXTENSION = ".log";

	@Parameter(names = Arguments.OUTPUT, description = "Output file path for the generated file")
	private String output = "";

	@Parameter(names = Arguments.LOGGER, description = "Log file name and path")
	private String logFile = "";

	@Parameter(names = Arguments.E_VOTING_CONFIG_IN, description = "configuration-anonymized.xml input file")
	private String eVotingConfig = "";

	@Parameter(names = Arguments.E_VOTING_DECRYPT_IN, description = "evoting-decrypt.xml input file")
	private String eVotingDecryptIn = "";

	@Parameter(names = Arguments.PRIVATE_KEY, description = "Encoded private key")
	private String privateKey = "";

	@Parameter(names = Arguments.AB_CA_PATH, description = "Path of Admin Board CA certificates")
	private List<String> abCaPath = new ArrayList<>();

	@Parameter(names = Arguments.CSR_PATH, description = "Path of csr folder in sdm")
	private String csrPath = "";

	@Parameter(names = Arguments.ELECTION_EXPORT_IN, description = "config.json input file")
	private String electionExportIn = "";

	@Parameter(names = Arguments.ELECTION_EVENT_ID, description = "election event identification")
	private String eeId = "";

	@Parameter(names = Arguments.INTEGRATION_CA_PATH, description = "Path to integration trusted CA certificate")
	private String integrationCaPath = "";

	@Parameter(names = "--help", help = true, description = "Shows the description of every parameter")
	private boolean help;

	/**
	 * Instantiates a new Settings.
	 */
	public Settings() {
		setDefaultLogPath();
	}

	/**
	 * Validate arguments.
	 *
	 * @throws ArgumentException the argument exception
	 */
	public void validateArguments() throws ArgumentException {
		setLogPath();
		validateEvotingConfigArgument();
		validateOutputArgument();
		validateDecryptArgument();
		validatePrivateKeyArgument();
		validateEeIdArgument();
		validateCsrPathArgument();
		validateElectionExportArgument();
		validateIntegrationCaPathArgument();
		validateAbCaPathArgument();
	}

	/**
	 * Method to validate the eVotingConfig arguments
	 *
	 * @throws ArgumentException the argument exception
	 */
	private void validateEvotingConfigArgument() throws ArgumentException {
		if (getEVotingConfig().isEmpty()) {
			throw new ArgumentException("eVoting-config option must be specified", ErrorCode.MISSING_PARAMETER);
		}
		if (!getEVotingConfig().isEmpty()) {
			LogHelper.log(LogAction.APP, "Parameter -eVconfig_in : " + getEVotingConfig(), LogSeverity.INFO);
		}
	}

	/**
	 * Method to validate the output argument
	 *
	 * @throws ArgumentException the ech argument exception
	 */
	private void validateOutputArgument() throws ArgumentException {
		if (getOutput().isEmpty()) {
			throwArgumentException(Arguments.OUTPUT);
		}
		LogHelper.log(LogAction.APP, "Parameter -output : " + getOutput(), LogSeverity.INFO);
	}

	/**
	 * Method to throw an exception
	 *
	 * @throws ArgumentException the ech argument exception
	 */
	private void throwArgumentException(String option) throws ArgumentException {
		throw new ArgumentException(option + " option is missing", ErrorCode.MISSING_PARAMETER);
	}

	/**
	 * Method to validate the rcc_in argument
	 *
	 * @throws ArgumentException the argument exception
	 */
	private void validateDecryptArgument() throws ArgumentException {
		if (geteVotingDecryptIn().isEmpty()) {
			throwArgumentException(Arguments.E_VOTING_DECRYPT_IN);
		}
		LogHelper.log(LogAction.APP, "Parameter -eVdecrypt_in : " + geteVotingDecryptIn(), LogSeverity.INFO);
	}

	/**
	 * Method to validate the -privateKey argument
	 *
	 * @throws ArgumentException
	 */
	private void validatePrivateKeyArgument() throws ArgumentException {
		if (getPrivateKey().isEmpty()) {
			throwArgumentException(Arguments.PRIVATE_KEY);
		}
		// NO log private key
	}

	/**
	 * Method to validate the -eeId argument
	 *
	 * @throws ArgumentException
	 */
	private void validateEeIdArgument() throws ArgumentException {
		if (getEeId().isEmpty()) {
			throwArgumentException(Arguments.ELECTION_EVENT_ID);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.ELECTION_EVENT_ID + " : " + getEeId(), LogSeverity.INFO);
	}

	/**
	 * Method to validate the -csrPath argument
	 *
	 * @throws ArgumentException
	 */
	private void validateCsrPathArgument() throws ArgumentException {
		if (getCsrPath().isEmpty()) {
			throwArgumentException(Arguments.CSR_PATH);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.CSR_PATH + " : " + getCsrPath(), LogSeverity.INFO);
	}

	/**
	 * Method to validate -election_export_in argument
	 *
	 * @throws ArgumentException
	 */
	private void validateElectionExportArgument() throws ArgumentException {
		if (getElectionExportIn().isEmpty()) {
			throwArgumentException(Arguments.ELECTION_EXPORT_IN);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.ELECTION_EXPORT_IN + " : " + getElectionExportIn(), LogSeverity.INFO);
	}

	/**
	 * Method to validate integration ca path certificate.
	 *
	 * @throws ArgumentException
	 */
	private void validateIntegrationCaPathArgument() throws ArgumentException {
		if (getIntegrationCaPath().isEmpty()) {
			throwArgumentException(Arguments.INTEGRATION_CA_PATH);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.INTEGRATION_CA_PATH + " : " + getIntegrationCaPath(), LogSeverity.INFO);
	}

	/**
	 * Method to validate AB CA path
	 *
	 * @throws ArgumentException
	 */
	private void validateAbCaPathArgument() throws ArgumentException {
		if (getAbCaPath().isEmpty()) {
			throwArgumentException(Arguments.AB_CA_PATH);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.AB_CA_PATH + " : " + getAbCaPath(), LogSeverity.INFO);
	}

	/**
	 * Gets output.
	 *
	 * @return the output
	 */
	public String getOutput() {
		return output;
	}

	/**
	 * Gets log file.
	 *
	 * @return the log file
	 */
	public String getLogFile() {
		return logFile;
	}

	/**
	 * @return the eVotingConfig
	 */
	public String getEVotingConfig() {
		return eVotingConfig;
	}

	/**
	 * @return the eVotingDecryptIn
	 */
	public String geteVotingDecryptIn() {
		return eVotingDecryptIn;
	}

	/**
	 * Method to set the log path
	 */
	private void setLogPath() {
		System.setProperty("logPath", getLogFile());
	}

	/**
	 * Method to set the default log path
	 */
	private void setDefaultLogPath() {

		String logName = "ech-counter";
		logFile = DEFAULT_LOG_FOLDER + logName + DEFAULT_LOG_EXTENSION;
		System.setProperty("logPath", getLogFile());
	}

	/**
	 * @return the privateKey
	 */
	public String getPrivateKey() {
		return privateKey;
	}

	/**
	 * @return the abCaPath
	 */
	public List<String> getAbCaPath() {
		return abCaPath;
	}

	/**
	 * @return the csrPath
	 */
	public String getCsrPath() {
		return csrPath;
	}

	/**
	 * @return the electionExportIn
	 */
	public String getElectionExportIn() {
		return electionExportIn;
	}

	/**
	 * @return the eeId
	 */
	public String getEeId() {
		return eeId;
	}

	/**
	 * Is help boolean.
	 *
	 * @return the boolean
	 */
	public boolean isHelp() {
		return help;
	}

	/**
	 * @return the integrationCaPath
	 */
	public String getIntegrationCaPath() {
		return integrationCaPath;
	}
}
