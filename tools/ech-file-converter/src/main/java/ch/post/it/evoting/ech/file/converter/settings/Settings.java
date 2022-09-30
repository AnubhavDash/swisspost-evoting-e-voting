/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.file.converter.settings;

import java.io.File;

import com.beust.jcommander.Parameter;

import ch.post.it.evoting.ech.file.converter.constants.Actions;
import ch.post.it.evoting.ech.file.converter.constants.Arguments;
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

	@Parameter(names = Arguments.ACTION, description = "Action to perform", required = true)
	private String action = "";

	@Parameter(names = Arguments.OUTPUT, description = "Output file path for the generated file")
	private String output = "";

	@Parameter(names = Arguments.LOGGER, description = "Log file name and path")
	private String logFile = "";

	@Parameter(names = Arguments.FOLDER, description = "Folder path that contains the input files to process")
	private String folder = "";

	@Parameter(names = Arguments.FILENAME, description = "Identical name of the file to process")
	private String filename = "";

	@Parameter(names = Arguments.PATTERN, description = "Pattern for the name of the file to process")
	private String pattern = "";

	@Parameter(names = Arguments.ELECTION_EXPORT_IN, description = "config.json input file")
	private String electionExportIn = "";

	@Parameter(names = Arguments.VOTING_CARD_ALIAS_IN, description = "voting_card_alias.csv input file")
	private String votingCardAliasIn = "";

	@Parameter(names = Arguments.VOTING_CARD_ALIAS_TO_ID_IN, description = "voting_card_alias_to_id.csv input file")
	private String votingCardAliasToIdIn = "";

	@Parameter(names = Arguments.ELECTORAL_AUTHORITIES, description = "If present will set the electoral authority fields")
	private boolean electoralAuthorities = false;

	@Parameter(names = "--help", help = true, description = "Shows the description of every parameter")
	private boolean help;

	@Parameter(names = Arguments.PRIVATE_KEY, description = "Encoded private key")
	private String privateKey = "";

	@Parameter(names = Arguments.E_VOTING_CONFIG, description = "configuration-anonymized.xml input file")
	private String eVotingConfig = "";

	@Parameter(names = Arguments.P12_PATH, description = "Path of p12 file")
	private String p12Path = "";

	@Parameter(names = Arguments.INTEGRATION_CA_PATH, description = "Path of Integration Trusted CA certificate")
	private String integrationCaPath = "";

	/**
	 * Instantiates a new Settings.
	 */
	public Settings() {
		setDefaultLogPath();
	}

	/**
	 * Validate arguments.
	 *
	 * @throws ArgumentException the ech argument exception
	 */
	public void validateArguments() throws ArgumentException {
		setLogPath();
		validateActionArgument();

		if (Actions.AP_ELECTION_IMPORT.equals(action)) {
			validateElectionImportArguments();
		}
	}

	/**
	 * Method to validate no file name argument
	 */
	private void validateNoFilenameArgument() throws ArgumentException {
		if (!getFilename().isEmpty()) {
			throwWrongArgumentException(Arguments.FILENAME);
		}
	}

	/**
	 * Method to validate no pattern argument
	 */
	private void validateNoPatternArgument() throws ArgumentException {
		if (!getPattern().isEmpty()) {
			throwWrongArgumentException(Arguments.PATTERN);
		}
	}

	/**
	 * Method to validate no folder argument
	 */
	private void validateNoFolderArgument() throws ArgumentException {
		if (!getFolder().isEmpty()) {
			throwWrongArgumentException(Arguments.FOLDER);
		}
	}

	/**
	 * Method to validate no voting card alias to id argument
	 */
	private void validateNoVotingCardAliasToIdArgument() throws ArgumentException {
		if (!getVotingCardAliasToIdIn().isEmpty()) {
			throwWrongArgumentException(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		}
	}

	/**
	 * Method to validate no voting card alias argument
	 */
	private void validateNoVotingCardAliasArgument() throws ArgumentException {
		if (!getVotingCardAliasIn().isEmpty()) {
			throwWrongArgumentException(Arguments.VOTING_CARD_ALIAS_IN);
		}
	}

	/**
	 * Method to validate no election export argument
	 */
	private void validateNoElectionExportArgument() throws ArgumentException {
		if (!getElectionExportIn().isEmpty()) {
			throwWrongArgumentException(Arguments.ELECTION_EXPORT_IN);
		}
	}

	/**
	 * Method to validate evoting-config argument
	 */
	private void validateEvotingConfigArgument() throws ArgumentException {
		if (getEVotingConfig().isEmpty()) {
			throwArgumentException(Arguments.E_VOTING_CONFIG);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.E_VOTING_CONFIG + " : " + getEVotingConfig(), LogSeverity.INFO);
	}

	/**
	 * Method to validate action argument
	 */
	private void validateActionArgument() throws ArgumentException {
		if (getAction().isEmpty()) {
			throwArgumentException(Arguments.ACTION);
		}

		LogHelper.log(LogAction.APP, "Parameter " + Arguments.ACTION + " : " + getAction(), LogSeverity.INFO);
	}

	/**
	 * Method to throw argument exception
	 */
	private void throwArgumentException(String option) throws ArgumentException {
		throw new ArgumentException(option + " option is missing", ErrorCode.MISSING_PARAMETER);
	}

	/**
	 * Method to throw argument exception
	 */
	private void throwWrongArgumentException(String option) throws ArgumentException {
		throw new ArgumentException(option + " option is not allowed", ErrorCode.PARAMETER_NOT_VALID);
	}

	private void validateElectionImportArguments() throws ArgumentException {
		try {
			validateEvotingConfigArgument();
			validateP12PathArgument();
			validateIntegrationCaPathArgument();

			validateNoFilenameArgument();
			validateNoFolderArgument();
			validateNoPatternArgument();
			validateNoVotingCardAliasArgument();
			validateNoVotingCardAliasToIdArgument();
			validateNoElectionExportArgument();
		} catch (ArgumentException e) {
			throw new ArgumentException(e, null);
		}
	}

	/**
	 * Method to validate p12 path Argument
	 */
	private void validateP12PathArgument() throws ArgumentException {
		if (getP12Path().isEmpty()) {
			throwArgumentException(Arguments.P12_PATH);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.P12_PATH + " : " + getP12Path(), LogSeverity.INFO);
	}

	/**
	 * Method to validate integration ca path
	 */
	private void validateIntegrationCaPathArgument() throws ArgumentException {
		if (getIntegrationCaPath().isEmpty()) {
			throwArgumentException(Arguments.INTEGRATION_CA_PATH);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.INTEGRATION_CA_PATH + " : " + getIntegrationCaPath(), LogSeverity.INFO);
	}

	/**
	 * Gets action.
	 *
	 * @return the action
	 */
	public String getAction() {
		return action;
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
	 * Gets voting card alias to id in.
	 *
	 * @return the voting card alias to id in
	 */
	public String getVotingCardAliasToIdIn() {
		return votingCardAliasToIdIn;
	}

	/**
	 * Gets election export in.
	 *
	 * @return the election export in
	 */
	public String getElectionExportIn() {
		return electionExportIn;
	}

	/**
	 * Gets voting card alias in.
	 *
	 * @return the voting card alias in
	 */
	public String getVotingCardAliasIn() {
		return votingCardAliasIn;
	}

	/**
	 * Gets folder.
	 *
	 * @return the folder
	 */
	public String getFolder() {
		return folder;
	}

	/**
	 * Gets filename.
	 *
	 * @return the filename
	 */
	public String getFilename() {
		return filename;
	}

	/**
	 * Gets pattern.
	 *
	 * @return the pattern
	 */
	public String getPattern() {
		return pattern;
	}

	/**
	 * Is electoral authorities boolean.
	 *
	 * @return the boolean
	 */
	public boolean isElectoralAuthorities() {
		return electoralAuthorities;
	}

	private void setLogPath() {
		System.setProperty("logPath", getLogFile());
	}

	private void setDefaultLogPath() {
		String logName = "ech-file-converter";
		logFile = DEFAULT_LOG_FOLDER + logName + DEFAULT_LOG_EXTENSION;
		System.setProperty("logPath", getLogFile());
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
	 * Gets private key.
	 *
	 * @return the private key
	 */
	public String getPrivateKey() {
		return privateKey;
	}

	/**
	 * Gets eVotingConfig
	 *
	 * @return eVotingConfig
	 */
	public String getEVotingConfig() {
		return eVotingConfig;
	}

	/**
	 * @return the p12Path
	 */
	public String getP12Path() {
		return p12Path;
	}

	/**
	 * @return the integrationCaPath
	 */
	public String getIntegrationCaPath() {
		return integrationCaPath;
	}

}
