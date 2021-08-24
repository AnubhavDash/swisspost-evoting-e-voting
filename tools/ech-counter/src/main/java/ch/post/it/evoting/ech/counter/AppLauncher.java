/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.counter;

import com.beust.jcommander.JCommander;
import com.beust.jcommander.ParameterException;

import ch.post.it.evoting.ech.counter.settings.Settings;
import ch.post.it.evoting.ech.output.tools.Generator;
import ch.post.it.evoting.ech.results.counter.model.dto.ResultCounter;
import ch.post.it.evoting.ech.results.counter.tools.Counter;
import ch.post.it.evoting.ech.results.counter.tools.Reader;
import ch.post.it.evoting.tools.commons.exception.ArgumentException;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.BaseRuntimeException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.integration.sdf.Results;
import ch.post.it.evoting.tools.commons.utils.signature.SignatureUtils;

/**
 * The type App counter.
 */
public class AppLauncher {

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
				boolean sign = true;
				boolean verifySign = true;

				// Read files
				// Read eVotingConfig
				Reader reader = new Reader();
				Configuration eVotingConfig = reader.readEVotingConfig(settings.getEVotingConfig(), settings.getIntegrationCaPath(), verifySign);
				// Read eVotingDecrypt
				Results eVotingDecrypt = reader
						.readEVotingDecrypt(settings.geteVotingDecryptIn(), SignatureUtils.getPathOfTopCAFromChain(settings.getAbCaPath()),
								verifySign);

				// Count results
				Counter counter = new Counter();
				ResultCounter results = counter.count(eVotingConfig, eVotingDecrypt);

				// Generate eCH-0110
				Generator generator = new Generator();
				generator.generateEch110(eVotingConfig, settings.getOutput(), results, settings.getPrivateKey(), settings.getAbCaPath(),
						settings.getCsrPath(), settings.getElectionExportIn(), settings.getEeId(), sign);
			}

		} catch (ArgumentException e) {
			LogHelper.log(LogAction.APP, "There was a parameter error: " + e, ErrorCode.MISSING_PARAMETER, LogSeverity.ERROR);
		} catch (ParameterException e) {
			LogHelper.log(LogAction.APP, "There was a parameter error: " + e, ErrorCode.PARAMETER_NOT_VALID, LogSeverity.ERROR);
		} catch (BaseException e) {
			LogHelper.log(LogAction.APP, "There was an error: " + e, e.getErrorCode(), LogSeverity.ERROR);
		} catch (BaseRuntimeException e) {
			LogHelper.log(LogAction.APP, "There was an error: " + e, e.getErrorCode(), LogSeverity.ERROR);
		} catch (Exception e) {
			LogHelper.log(LogAction.APP, "Something went wrong: " + e, ErrorCode.GENERAL_ERROR, LogSeverity.ERROR);
		}
	}
}
