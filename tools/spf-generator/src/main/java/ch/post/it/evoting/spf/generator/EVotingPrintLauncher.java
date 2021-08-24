/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.spf.generator;

import com.beust.jcommander.JCommander;
import com.beust.jcommander.ParameterException;

import ch.post.it.evoting.spf.file.generator.tools.Generator;
import ch.post.it.evoting.spf.generator.settings.Settings;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;

/**
 * The type evoting-print launcher.
 */
public class EVotingPrintLauncher {
	/**
	 * Constructor
	 */
	private EVotingPrintLauncher() {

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

				generator.generatePrintFile(settings.getFolder(), settings.getPattern(), settings.getVotingCardAliasToIdIn(),
						settings.getDataConfigPath(), settings.getOutput(), settings.getPrivateKey(), settings.getAbCaPath(), settings.getCsrPath(),
						settings.getElectionExportIn(), settings.getEeId(), verifySign, sign);
			}
		} catch (BaseException e) {
			LogHelper.log(LogAction.APP, "There was an error: " + e, e.getErrorCode(), LogSeverity.ERROR);
		} catch (ParameterException e) {
			LogHelper.log(LogAction.APP, "There was a parameter error: " + e, ErrorCode.PARAMETER_NOT_VALID, LogSeverity.ERROR);
		} catch (Exception e) {
			LogHelper.log(LogAction.APP, "Something went wrong: " + e, ErrorCode.GENERAL_ERROR, LogSeverity.ERROR);
		}
	}
}
