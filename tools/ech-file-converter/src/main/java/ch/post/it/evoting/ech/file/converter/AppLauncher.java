/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.file.converter;

import java.io.Console;

import com.beust.jcommander.JCommander;
import com.beust.jcommander.ParameterException;

import ch.post.it.evoting.ech.converter.tools.Generator;
import ch.post.it.evoting.ech.file.converter.constants.Actions;
import ch.post.it.evoting.ech.file.converter.constants.Constants;
import ch.post.it.evoting.ech.file.converter.settings.Settings;
import ch.post.it.evoting.tools.commons.exception.ArgumentException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;

/**
 * The type File converter. Main class
 */
public class AppLauncher {

	private static final int ELECTION_IMPORT_ARGS = 6 * 2;

	/**
	 * constructor
	 */
	private AppLauncher() {

	}

	/**
	 * Main.
	 *
	 * @param args the args
	 */
	public static void main(final String[] args) {
		try {
			Settings settings = new Settings();
			JCommander jCommander = new JCommander(settings, args);
			if (settings.isHelp()) {
				jCommander.usage();
			} else {
				settings.validateArguments();
				Generator generator = new Generator();
				boolean verifySign = true;
				boolean sign = true;

				switch (settings.getAction()) {

				case Actions.AP_ELECTION_IMPORT:
					if (validNumberOfArguments(args, ELECTION_IMPORT_ARGS)) {
						char[] p12Password = askP12Password();
						generator.generateElectionImport(settings.getEVotingConfig(), settings.getOutput(), settings.isElectoralAuthorities(),
								settings.getDataConfigPath(), settings.getVcaPath(), settings.getP12Path(), p12Password,
								settings.getIntegrationCaPath(), verifySign, sign);
					} else {
						LogHelper.log(LogAction.APP, "Invalid number of parameters. Expected " + ELECTION_IMPORT_ARGS + " but got " + args.length,
								LogSeverity.ERROR);
					}
					break;
				case Actions.DATA_CONFIG_PN:
					generator.updateDataConfigWithPrimeNumbers(settings.getDataConfigPath(), settings.getElectionExportIn(), settings.getOutput(),
							settings.getPrivateKey(), settings.getIntegrationCaPath(), verifySign, sign);
					break;
				case Actions.SVV:
					generator.generateSVV(settings.getVotingCardAliasToIdIn(), settings.getFolder(), settings.getFilename(), settings.getOutput(),
							settings.getPrivateKey(), settings.getCsrPath(), settings.getElectionExportIn(), settings.getEeId(),
							settings.getAbCaPath(), settings.getBbFilename(), settings.getEicPath(), verifySign, sign);
					break;
				case Actions.SIV:
					generator.generateSIV(settings.getVotingCardAliasToIdIn(), settings.getFolder(), settings.getFilename(), settings.getOutput(),
							settings.getPrivateKey(), settings.getCsrPath(), settings.getElectionExportIn(), settings.getEeId(),
							settings.getAbCaPath(), settings.getBbFilename(), settings.getEicPath(), verifySign, sign);
					break;
				case Actions.SIV_FROM_DECRYPTION:
					generator.generateSIVFromDecryption(settings.getFolder(), settings.getPattern(), settings.getOutput(), settings.getPrivateKey(),
							settings.getCsrPath(), settings.getElectionExportIn(), settings.getEeId(), settings.getAbCaPath(), verifySign, sign);
					break;
				case Actions.SDF:
					generator.generateSDF(settings.getFolder(), settings.getFilename(), settings.getDataConfigPath(), settings.getOutput(),
							settings.getPrivateKey(), settings.getAbCaPath(), settings.getCsrPath(), settings.getElectionExportIn(),
							settings.getEeId(), verifySign, sign);
					break;
				case Actions.ELECTION_EVENT_ALIAS_TO_ID:
					generator.generateElectionEventAliasToId(settings.getElectionExportIn(), settings.getOutput(), settings.getPrivateKey(), sign);
					break;
				case Actions.VOTING_CARD_ALIAS_TO_ID:
					generator.generateVotingCardAliasToId(settings.getVotingCardAliasIn(), settings.getElectionExportIn(), settings.getFolder(),
							settings.getPattern(), settings.getOutput(), settings.getPrivateKey(), settings.getIntegrationCaPath(), verifySign, sign);
					break;
				case Actions.VOTING_CARD_ALIAS_EA_CODE:
					generator.generateVotingCardAliasEaCode(settings.getFolder(), settings.getVotingCardAliasIn(), settings.getElectionExportIn(),
							settings.getPrivateKey(), settings.getIntegrationCaPath(), verifySign, sign);
					break;
				default:
					LogHelper.log(LogAction.APP, "The selected action is invalid", ErrorCode.INVALID_ACTION, LogSeverity.ERROR);
				}
			}

		} catch (ArgumentException e) {
			LogHelper.log(LogAction.APP, "There was an error: " + e, e.getErrorCode(), LogSeverity.ERROR);
		} catch (ParameterException e) {
			LogHelper.log(LogAction.APP, "There was a parameter error: " + e, ErrorCode.PARAMETER_NOT_VALID, LogSeverity.ERROR);
		} catch (Exception e) {
			LogHelper.log(LogAction.APP, "Something went wrong: " + e, ErrorCode.GENERAL_ERROR, LogSeverity.ERROR);
		}
	}

	/**
	 * Method to validate the number of arguments
	 *
	 * @param args
	 * @param expectedNumber
	 * @return
	 */
	private static boolean validNumberOfArguments(String[] args, int expectedNumber) {
		return (args.length >= expectedNumber) || (args.length <= (expectedNumber + 3));
	}

	/**
	 * Method to ask a password in console
	 *
	 * @return
	 */
	private static char[] askP12Password() {

		Console console = System.console();
		if (console == null) {
			LogHelper.log(LogAction.APP, "Couldn't get Console instance", ErrorCode.GENERAL_ERROR, LogSeverity.ERROR);
			System.exit(0);
		}

		char passwordArray[] = console.readPassword(Constants.ASK_FOR_P12_PSW);

		return passwordArray;
	}
}
