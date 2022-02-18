/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.results.counter.tools;

import ch.post.it.evoting.ech.results.counter.model.dto.ResultCounter;
import ch.post.it.evoting.tools.commons.exception.BaseRuntimeException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.integration.sdf.Results;

public class Counter {

	/**
	 * Count results counter.
	 *
	 * @param eVotingConfig  the configuration file
	 * @param eVotingDecrypt the decrypting file
	 * @return the result counter
	 */
	public ResultCounter count(Configuration eVotingConfig, Results eVotingDecrypt) throws BaseRuntimeException {

		LogHelper.log(LogAction.RESULT_COUNTING, "Starting counter", LogSeverity.INFO);

		ResultCounter result = null;

		if (eVotingDecrypt != null && eVotingDecrypt.getBallotsBox() != null && !eVotingDecrypt.getBallotsBox().isEmpty()) {

			result = new ResultCounter();

			CountingCircleCounter countingCircleCounter = new CountingCircleCounter();

			result.setCountingCircles(countingCircleCounter.getCountingCircleList(eVotingConfig, eVotingDecrypt));
		}

		return result;
	}

}
