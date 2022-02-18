/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.spf.generator.settings;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import com.beust.jcommander.Parameter;

import ch.post.it.evoting.spf.generator.constants.Arguments;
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

	@Parameter(names = Arguments.FOLDER, description = "Folder path that contains the input files to process")
	private String folder = "";

	@Parameter(names = Arguments.PATTERN, description = "Pattern for the name of the file to process")
	private String pattern = "";

	@Parameter(names = Arguments.VOTING_CARD_ALIAS_TO_ID_IN, description = "voting_card_alias_to_id.csv input file")
	private String votingCardAliasToIdIn = "";

	@Parameter(names = Arguments.PRIVATE_KEY, description = "Encoded private key")
	private String privateKey = "";

	@Parameter(names = Arguments.DATA_CONFIG, description = "Data config file for the configuration")
	private String dataConfigPath = "";

	@Parameter(names = Arguments.CSR_PATH, description = "Path of csr folder in sdm")
	private String csrPath = "";

	@Parameter(names = Arguments.AB_CA_PATH, description = "Path of ca chain folder")
	private List<String> abCaPath = new ArrayList<>();

	@Parameter(names = Arguments.ELECTION_EXPORT_IN, description = "elections_config.json input file")
	private String electionExportIn = "";

	@Parameter(names = Arguments.ELECTION_EVENT_ID, description = "election event identification")
	private String eeId = "";

	@Parameter(names = "--help", help = true, description = "Shows the description of every parameter")
	private boolean help;

	/**
	 * Constructor
	 */
	public Settings() {
		setDefaultLogPath();
	}

	/**
	 * Method to set the log and validate the arguments
	 *
	 * @throws ArgumentException the argument exception
	 */
	public void validateArguments() throws ArgumentException {
		setLogPath();

		validateFolderArgument();
		validatePatternArgument();
		validateVotingCardAliasToIdArgument();
		validateDataConfigArgument();
		validatePrivateKey();
		validateCsrPathArgument();
		validateEeIdArgument();
		validateElectionExportArgument();
		validateOutputArgument();
	}

	/**
	 * Method to validate the folder argument
	 *
	 * @throws ArgumentException
	 */
	private void validateFolderArgument() throws ArgumentException {
		String folder = getFolder();
		if (folder == null || folder.trim().isEmpty()) {
			throwArgumentException(Arguments.FOLDER);
		}
		LogHelper.log(LogAction.APP, "Parameter -folder : " + folder, LogSeverity.INFO);
	}

	/**
	 * Method to validate the pattern argument
	 *
	 * @throws ArgumentException
	 */
	private void validatePatternArgument() throws ArgumentException {
		String pattern = getPattern();
		if (pattern == null || pattern.trim().isEmpty()) {
			throwArgumentException(Arguments.PATTERN);
		}
		LogHelper.log(LogAction.APP, "Parameter -pattern : " + pattern, LogSeverity.INFO);
	}

	/**
	 * Method to validate the votingCardAliasToId argument
	 *
	 * @throws ArgumentException
	 */
	private void validateVotingCardAliasToIdArgument() throws ArgumentException {
		String votingCardAliasToIdIn = getVotingCardAliasToIdIn();
		if (votingCardAliasToIdIn == null || votingCardAliasToIdIn.trim().isEmpty()) {
			throwArgumentException(Arguments.VOTING_CARD_ALIAS_TO_ID_IN);
		}
		LogHelper.log(LogAction.APP, "Parameter -vca2id_in : " + votingCardAliasToIdIn, LogSeverity.INFO);
	}

	/**
	 * Method to validate the results counter config argument
	 *
	 * @throws ArgumentException
	 */
	private void validateDataConfigArgument() throws ArgumentException {
		String dataConfigPath = getDataConfigPath();
		if (dataConfigPath == null || dataConfigPath.trim().isEmpty()) {
			throwArgumentException(Arguments.DATA_CONFIG);
		}
		LogHelper.log(LogAction.APP, "Parameter -dataConfig : " + dataConfigPath, LogSeverity.INFO);
	}

	/**
	 * Method to validate the private key argument
	 *
	 * @throws ArgumentException
	 */
	private void validatePrivateKey() throws ArgumentException {
		String privateKey = getPrivateKey();
		if (privateKey == null || privateKey.trim().isEmpty()) {
			throwArgumentException(Arguments.PRIVATE_KEY);
		}
		//Do not log private key

	}

	/**
	 * Method to validate csrPath argument
	 *
	 * @throws ArgumentException
	 */
	private void validateCsrPathArgument() throws ArgumentException {
		String csrPath = getCsrPath();
		if (csrPath == null || csrPath.trim().isEmpty()) {
			throwArgumentException(Arguments.CSR_PATH);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.CSR_PATH + " : " + csrPath, LogSeverity.INFO);
	}

	/**
	 * Method to validate election export argument
	 *
	 * @throws ArgumentException
	 */
	private void validateElectionExportArgument() throws ArgumentException {
		String electionExportIn = getElectionExportIn();
		if (electionExportIn == null || electionExportIn.trim().isEmpty()) {
			throwArgumentException(Arguments.ELECTION_EXPORT_IN);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.ELECTION_EXPORT_IN + " : " + electionExportIn, LogSeverity.INFO);
	}

	/**
	 * Method to validate election export argument
	 *
	 * @throws ArgumentException
	 */
	private void validateEeIdArgument() throws ArgumentException {
		String eeId = getEeId();
		if (eeId == null || eeId.trim().isEmpty()) {
			throwArgumentException(Arguments.ELECTION_EVENT_ID);
		}
		LogHelper.log(LogAction.APP, "Parameter " + Arguments.ELECTION_EVENT_ID + " : " + eeId, LogSeverity.INFO);
	}

	/**
	 * Method to validate the output folder argument
	 *
	 * @throws ArgumentException
	 */
	private void validateOutputArgument() throws ArgumentException {
		String output = getOutput();
		if (output == null || output.trim().isEmpty()) {
			throwArgumentException(Arguments.OUTPUT);
		}
		LogHelper.log(LogAction.APP, "Parameter -output : " + output, LogSeverity.INFO);
	}

	/**
	 * Method to throw an argument exception
	 *
	 * @param option the option
	 * @throws ArgumentException the argument exception
	 */
	public void throwArgumentException(String option) throws ArgumentException {
		throw new ArgumentException(option + " option is missing", ErrorCode.MISSING_PARAMETER);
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
	 * Sets output.
	 *
	 * @param output the output
	 */
	public void setOutput(String output) {
		this.output = output;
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
	 * Gets folder.
	 *
	 * @return the folder
	 */
	public String getFolder() {
		return folder;
	}

	/**
	 * Sets folder.
	 *
	 * @param folder the folder
	 */
	public void setFolder(String folder) {
		this.folder = folder;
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
	 * Sets pattern.
	 *
	 * @param pattern the pattern
	 */
	public void setPattern(String pattern) {
		this.pattern = pattern;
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
	 * Sets voting card alias to id in.
	 *
	 * @param votingCardAliasToIdIn the voting card alias to id in
	 */
	public void setVotingCardAliasToIdIn(String votingCardAliasToIdIn) {
		this.votingCardAliasToIdIn = votingCardAliasToIdIn;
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

	private void setLogPath() {
		System.setProperty("logPath", getLogFile());
	}

	/**
	 * Method to configure the default log path
	 */
	private void setDefaultLogPath() {
		String logName = "evoting-print-file-generator";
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
	 * @return the dataConfigPath
	 */
	public String getDataConfigPath() {
		return dataConfigPath;
	}

	/**
	 * @param dataConfigPath the dataConfigPath to set
	 */
	public void setDataConfigPath(String dataConfigPath) {
		this.dataConfigPath = dataConfigPath;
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
	 * @return the electionExportIn
	 */
	public String getElectionExportIn() {
		return electionExportIn;
	}

	/**
	 * @param electionExportIn the electionExportIn to set
	 */
	public void setElectionExportIn(String electionExportIn) {
		this.electionExportIn = electionExportIn;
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
	 * @return the abCaPath
	 */
	public List<String> getAbCaPath() {
		return abCaPath;
	}

}
