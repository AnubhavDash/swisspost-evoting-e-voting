/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.file.converter.settings;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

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

	@Parameter(names = Arguments.DATA_CONFIG, description = "Data config file for the configuration")
	private String dataConfigPath = "";

	@Parameter(names = Arguments.CSR_PATH, description = "Path of csr folder in sdm")
	private String csrPath = "";

	@Parameter(names = Arguments.ELECTION_EVENT_ID, description = "election event identification")
	private String eeId = "";

	@Parameter(names = Arguments.AB_CA_PATH, description = "Path of Admin Board CA certificate")
	private List<String> abCaPath = new ArrayList<>();

	@Parameter(names = Arguments.P12_PATH, description = "Path of p12 file")
	private String p12Path = "";

	@Parameter(names = Arguments.VCA_PATH, description = "Voting Card Alias file")
	private String vcaPath = "";

	@Parameter(names = Arguments.INTEGRATION_CA_PATH, description = "Path of Integration Trusted CA certificate")
	private String integrationCaPath = "";

	@Parameter(names = Arguments.BALLOT_BOX_FILENAME, description = "Ballot Box filename")
	private String bbFilename = "";

	@Parameter(names = Arguments.ELECTION_INFORMATION_CONTENT_PATH, description = "Path to electionInformationContent.csv path")
	private String eicPath = "";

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
		if (!action.equals(Actions.VOTING_CARD_ALIAS_EA_CODE)) {
			validateOutputArgument();
		}

		switch (action) {
		case Actions.AP_ELECTION_IMPORT:
			validateElectionImportArguments();
			break;
		case Actions.DATA_CONFIG_PN:
			validateDcPnArguments();
			break;
		case Actions.ELECTION_EVENT_ALIAS_TO_ID:
			validateElectionEventAliasToIdArguments();
			break;
		case Actions.VOTING_CARD_ALIAS_TO_ID:
			validateVotingCardAliasToIdArguments();
			break;
		case Actions.SIV:
		case Actions.SVV:
			validateSvvSivArguments();
			break;
		case Actions.SDF:
			validateSdfArguments();
			break;
		case Actions.SIV_FROM_DECRYPTION:
			validateSivFromDecryption();
			break;
		case Actions.VOTING_CARD_ALIAS_EA_CODE:
			validateVotingCardAliasEaArguments();
			break;

		default:

		}
	}

	/**
	 * Method to validate data config argument
	 *
	 * @throws ArgumentException
	 */
	private void validateDataConfigArgument() throws ArgumentException {
		if (getDataConfigPath().isEmpty()) {
			throwArgumentException(Arguments.DATA_CONFIG);
		}

		LogHelper.log(LogAction.APP, "Parameter " + Arguments.DATA_CONFIG + " : " + getDataConfigPath(), LogSeverity.INFO);
	}

	/**
	 * Method to validate no data config argument
	 *
	 * @throws ArgumentException
	 */
	private void validateNoDataConfigArgument() throws ArgumentException {
		if (!getDataConfigPath().isEmpty()) {
			throwWrongArgumentException(Arguments.DATA_CONFIG);
		}
	}

	/**
	 * Method to validate file name argument
	 *
	 * @throws ArgumentException
	 */
	private void validateFilenameArgument() throws ArgumentException {
		if (getFilename().isEmpty()) {
			throwArgumentException(Arguments.FILENAME);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.FILENAME + " : " + getFilename(), LogSeverity.INFO);
	}

	/**
	 * Method to validate no file name argument
	 *
	 * @throws ArgumentException
	 */
	private void validateNoFilenameArgument() throws ArgumentException {
		if (!getFilename().isEmpty()) {
			throwWrongArgumentException(Arguments.FILENAME);
		}
	}

	/**
	 * Method to validate pattern argument
	 *
	 * @throws ArgumentException
	 */
	private void validatePatternArgument() throws ArgumentException {
		if (getPattern().isEmpty()) {
			throwArgumentException(Arguments.PATTERN);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.PATTERN + " : " + getPattern(), LogSeverity.INFO);
	}

	/**
	 * Method to validate no pattern argument
	 *
	 * @throws ArgumentException
	 */
	private void validateNoPatternArgument() throws ArgumentException {
		if (!getPattern().isEmpty()) {
			throwWrongArgumentException(Arguments.PATTERN);
		}
	}

	/**
	 * Method to validate folder argument
	 *
	 * @throws ArgumentException
	 */
	private void validateFolderArgument() throws ArgumentException {
		if (getFolder().isEmpty()) {
			throwArgumentException(Arguments.FOLDER);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.FOLDER + " : " + getFolder(), LogSeverity.INFO);
	}

	/**
	 * Method to validate no folder argument
	 *
	 * @throws ArgumentException
	 */
	private void validateNoFolderArgument() throws ArgumentException {
		if (!getFolder().isEmpty()) {
			throwWrongArgumentException(Arguments.FOLDER);
		}
	}

	/**
	 * Method to validate voting card alias to id argument
	 *
	 * @throws ArgumentException
	 */
	private void validateVotingCardAliasToIdArgument() throws ArgumentException {
		if (getVotingCardAliasToIdIn().isEmpty()) {
			throwArgumentException(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.VOTING_CARD_ALIAS_TO_ID_IN + " : " + getVotingCardAliasToIdIn(), LogSeverity.INFO);
	}

	/**
	 * Method to validate no voting card alias to id argument
	 *
	 * @throws ArgumentException
	 */
	private void validateNoVotingCardAliasToIdArgument() throws ArgumentException {
		if (!getVotingCardAliasToIdIn().isEmpty()) {
			throwWrongArgumentException(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		}
	}

	/**
	 * Method to validate voting card alias argument
	 *
	 * @throws ArgumentException
	 */
	private void validateVotingCardAliasArgument() throws ArgumentException {
		if (getVotingCardAliasIn().isEmpty()) {
			throwArgumentException(Arguments.VOTING_CARD_ALIAS_IN);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.VOTING_CARD_ALIAS_IN + " : " + getVotingCardAliasIn(), LogSeverity.INFO);
	}

	/**
	 * Method to validate no voting card alias argument
	 *
	 * @throws ArgumentException
	 */
	private void validateNoVotingCardAliasArgument() throws ArgumentException {
		if (!getVotingCardAliasIn().isEmpty()) {
			throwWrongArgumentException(Arguments.VOTING_CARD_ALIAS_IN);
		}
	}

	/**
	 * Method to validate election export argument
	 *
	 * @throws ArgumentException
	 */
	private void validateElectionExportArgument() throws ArgumentException {
		if (getElectionExportIn().isEmpty()) {
			throwArgumentException(Arguments.ELECTION_EXPORT_IN);
		}
		LogHelper.log(LogAction.APP, "Parameter -election_export_in : " + getElectionExportIn(), LogSeverity.INFO);
	}

	/**
	 * Method to validate no election export argument
	 *
	 * @throws ArgumentException
	 */
	private void validateNoElectionExportArgument() throws ArgumentException {
		if (!getElectionExportIn().isEmpty()) {
			throwWrongArgumentException(Arguments.ELECTION_EXPORT_IN);
		}
	}

	/**
	 * Method to validate evoting-config argument
	 *
	 * @throws ArgumentException
	 */
	private void validateEvotingConfigArgument() throws ArgumentException {
		if (getEVotingConfig().isEmpty()) {
			throwArgumentException(Arguments.E_VOTING_CONFIG);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.E_VOTING_CONFIG + " : " + getEVotingConfig(), LogSeverity.INFO);
	}

	/**
	 * Method to validate no evoting-config argument
	 *
	 * @throws ArgumentException
	 */
	private void validateNoEvotingConfigArgument() throws ArgumentException {
		if (!getEVotingConfig().isEmpty()) {
			throwWrongArgumentException(Arguments.E_VOTING_CONFIG);
		}
	}

	/**
	 * Method to validate output argument
	 *
	 * @throws ArgumentException
	 */
	private void validateOutputArgument() throws ArgumentException {
		if (getOutput().isEmpty()) {
			throwArgumentException(Arguments.OUTPUT);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.OUTPUT + " : " + getOutput(), LogSeverity.INFO);
	}

	/**
	 * Method to validate action argument
	 *
	 * @throws ArgumentException
	 */
	private void validateActionArgument() throws ArgumentException {
		if (getAction().isEmpty()) {
			throwArgumentException(Arguments.ACTION);
		}

		LogHelper.log(LogAction.APP, "Parameter " + Arguments.ACTION + " : " + getAction(), LogSeverity.INFO);
	}

	/**
	 * Method to validate no electoral authorities argument
	 *
	 * @throws ArgumentException
	 */
	private void validateNoElectoralAuthoritiesArgument() throws ArgumentException {
		if (isElectoralAuthorities()) {
			throwWrongArgumentException(Arguments.ELECTORAL_AUTHORITIES);
		}
	}

	/**
	 * Method to validate private key argument
	 *
	 * @throws ArgumentException
	 */
	private void validatePrivateKey() throws ArgumentException {
		if (getPrivateKey().isEmpty()) {
			throwArgumentException(Arguments.PRIVATE_KEY);
		}
		// Do not log private key

	}

	/**
	 * Method to throw argument exception
	 *
	 * @param option
	 * @throws ArgumentException
	 */
	private void throwArgumentException(String option) throws ArgumentException {
		throw new ArgumentException(option + " option is missing", ErrorCode.MISSING_PARAMETER);
	}

	/**
	 * Method to throw argument exception
	 *
	 * @param option
	 * @throws ArgumentException
	 */
	private void throwWrongArgumentException(String option) throws ArgumentException {
		throw new ArgumentException(option + " option is not allowed", ErrorCode.PARAMETER_NOT_VALID);
	}

	private void validateElectionImportArguments() throws ArgumentException {
		try {
			validateEvotingConfigArgument();
			validateDataConfigArgument();
			validateP12PathArgument();
			validateVcaPathArgument();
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

	private void validateDcPnArguments() throws ArgumentException {
		try {
			validateElectionExportArgument();
			validateDataConfigArgument();
			validatePrivateKey();
			validateIntegrationCaPathArgument();

			validateNoElectoralAuthoritiesArgument();
			validateNoFilenameArgument();
			validateNoFolderArgument();
			validateNoPatternArgument();
			validateNoVotingCardAliasArgument();
			validateNoVotingCardAliasToIdArgument();
			validateNoEvotingConfigArgument();
		} catch (ArgumentException e) {
			throw new ArgumentException(e, null);
		}
	}

	private void validateElectionEventAliasToIdArguments() throws ArgumentException {

		try {
			validatePrivateKey();
			validateElectionExportArgument();

			validateNoElectoralAuthoritiesArgument();
			validateNoFilenameArgument();
			validateNoFolderArgument();
			validateNoPatternArgument();
			validateNoVotingCardAliasArgument();
			validateNoVotingCardAliasToIdArgument();
			validateNoEvotingConfigArgument();
			validateNoDataConfigArgument();
		} catch (ArgumentException e) {
			throw new ArgumentException(e, null);
		}
	}

	private void validateVotingCardAliasToIdArguments() throws ArgumentException {

		try {
			validateVotingCardAliasArgument();
			validateElectionExportArgument();
			validateFolderArgument();
			validatePatternArgument();
			validatePrivateKey();
			validateIntegrationCaPathArgument();

			validateNoElectoralAuthoritiesArgument();
			validateNoFilenameArgument();
			validateNoVotingCardAliasToIdArgument();
			validateNoEvotingConfigArgument();
			validateNoDataConfigArgument();
		} catch (ArgumentException e) {
			throw new ArgumentException(e, null);
		}
	}

	private void validateSvvSivArguments() throws ArgumentException {

		try {
			validateVotingCardAliasToIdArgument();
			validateFolderArgument();
			validateFilenameArgument();
			validatePrivateKey();
			validateCsrPathArgument();
			validateEeIdArgument();
			validateElectionExportArgument();
			validateBallotBoxFilenameArgument();
			validateElectionInformationContentArgument();

			validateNoElectoralAuthoritiesArgument();
			validateNoPatternArgument();
			validateNoVotingCardAliasArgument();
			validateNoEvotingConfigArgument();
			validateNoDataConfigArgument();
		} catch (ArgumentException e) {
			throw new ArgumentException(e, null);
		}
	}

	private void validateSdfArguments() throws ArgumentException {

		try {
			validateFolderArgument();
			validateFilenameArgument();
			validateDataConfigArgument();
			validatePrivateKey();
			validateCsrPathArgument();
			validateEeIdArgument();
			validateElectionExportArgument();

			validateNoEvotingConfigArgument();
			validateNoElectoralAuthoritiesArgument();
			validateNoPatternArgument();
			validateNoVotingCardAliasArgument();
			validateNoVotingCardAliasToIdArgument();
		} catch (ArgumentException e) {
			throw new ArgumentException(e, null);
		}
	}

	private void validateSivFromDecryption() throws ArgumentException {

		try {
			validateFolderArgument();
			validatePatternArgument();
			validatePrivateKey();
			validateCsrPathArgument();
			validateEeIdArgument();
			validateElectionExportArgument();

			validateNoElectoralAuthoritiesArgument();
			validateNoFilenameArgument();
			validateNoVotingCardAliasArgument();
			validateNoVotingCardAliasToIdArgument();
			validateNoEvotingConfigArgument();
			validateNoDataConfigArgument();
		} catch (ArgumentException e) {
			throw new ArgumentException(e, null);
		}
	}

	private void validateVotingCardAliasEaArguments() throws ArgumentException {

		try {
			validateVotingCardAliasArgument();
			validateElectionExportArgument();
			validateFolderArgument();
			validateIntegrationCaPathArgument();

			validateNoVotingCardAliasToIdArgument();
			validateNoEvotingConfigArgument();
			validateNoElectoralAuthoritiesArgument();
			validateNoFilenameArgument();
			validateNoDataConfigArgument();
		} catch (ArgumentException e) {
			throw new ArgumentException(e, null);
		}
	}

	/**
	 * Method to validate election event id argument
	 *
	 * @throws ArgumentException
	 */
	private void validateEeIdArgument() throws ArgumentException {
		if (getElectionExportIn().isEmpty()) {
			throwArgumentException(Arguments.ELECTION_EVENT_ID);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.ELECTION_EVENT_ID + " : " + getEeId(), LogSeverity.INFO);
	}

	/**
	 * Method to validate csrPath argument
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
	 * Method to validate p12 path Argument
	 *
	 * @throws ArgumentException
	 */
	private void validateP12PathArgument() throws ArgumentException {
		if (getP12Path().isEmpty()) {
			throwArgumentException(Arguments.P12_PATH);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.P12_PATH + " : " + getP12Path(), LogSeverity.INFO);
	}

	/**
	 * Method to validate vca path Argument
	 *
	 * @throws ArgumentException
	 */
	private void validateVcaPathArgument() throws ArgumentException {
		if (getVcaPath().isEmpty()) {
			throwArgumentException(Arguments.VCA_PATH);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.VCA_PATH + " : " + getVcaPath(), LogSeverity.INFO);
	}

	/**
	 * Method to validate integration ca path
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
	 * Method to validate ballot box filename
	 *
	 * @throws ArgumentException
	 */
	private void validateBallotBoxFilenameArgument() throws ArgumentException {
		if (getBbFilename().isEmpty()) {
			throwArgumentException(Arguments.BALLOT_BOX_FILENAME);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.BALLOT_BOX_FILENAME + " : " + getBbFilename(), LogSeverity.INFO);
	}

	/**
	 * Method to validate election information content path.
	 *
	 * @throws ArgumentException
	 */
	private void validateElectionInformationContentArgument() throws ArgumentException {
		if (getEicPath().isEmpty()) {
			throwArgumentException(Arguments.ELECTION_INFORMATION_CONTENT_PATH);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.ELECTION_INFORMATION_CONTENT_PATH + " : " + getEicPath(), LogSeverity.INFO);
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
	 * Sets private key.
	 *
	 * @param privateKey the private key
	 */
	public void setPrivateKey(String privateKey) {
		this.privateKey = privateKey;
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
	 * Sets eVotingConfig
	 *
	 * @param eVotingConfig
	 */
	public void setEVotingConfig(String eVotingConfig) {
		this.eVotingConfig = eVotingConfig;
	}

	/**
	 * @return the dataConfigPath
	 */
	public String getDataConfigPath() {
		return dataConfigPath;
	}

	/**
	 * @return the csrPath
	 */
	public String getCsrPath() {
		return csrPath;
	}

	/**
	 * @param csrPath the csrPath to set
	 */
	public void setCsrPath(String csrPath) {
		this.csrPath = csrPath;
	}

	/**
	 * @return the eeId
	 */
	public String getEeId() {
		return eeId;
	}

	/**
	 * @param eeId the eeId to set
	 */
	public void setEeId(String eeId) {
		this.eeId = eeId;
	}

	/**
	 * @return the p12Path
	 */
	public String getP12Path() {
		return p12Path;
	}

	/**
	 * @return the vcaPath
	 */
	public String getVcaPath() {
		return vcaPath;
	}

	/**
	 * @return the integrationCaPath
	 */
	public String getIntegrationCaPath() {
		return integrationCaPath;
	}

	/**
	 * @return the abCaPath
	 */
	public List<String> getAbCaPath() {
		return abCaPath;
	}

	/**
	 * @return the bbFilename
	 */
	public String getBbFilename() {
		return bbFilename;
	}

	/**
	 * @return the eicPath
	 */
	public String getEicPath() {
		return eicPath;
	}
}
