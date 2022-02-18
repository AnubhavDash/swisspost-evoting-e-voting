/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.ech.converter.constants.CSVHeaders;
import ch.post.it.evoting.ech.converter.model.output.ElectionEventAliasToIdCsvRow;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionEvent;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionExport;

/**
 * The type Election event alias to id builder.
 */
public class ElectionEventAliasToIdBuilder {

	/**
	 * Constructor
	 */
	private ElectionEventAliasToIdBuilder() {

	}

	/**
	 * Build election event alias to id csv rows list.
	 *
	 * @param electionExport the election export
	 * @return the list
	 * @throws ValidationException the validation exception
	 */
	public static List<ElectionEventAliasToIdCsvRow> buildElectionEventAliasToIdCsvRows(final ElectionExport electionExport)
			throws ValidationException {
		List<ElectionEventAliasToIdCsvRow> rows = new ArrayList<>();
		LogHelper.log(LogAction.ELECTION_EVENT_ALIAS_TO_ID, "Starting creation of election event alias to id file", LogSeverity.DEBUG);
		Validator.validateElectionExport(electionExport);
		rows.add(createHeaders());

		ElectionEventAliasToIdCsvRow row;

		for (ElectionEvent electionEvent : electionExport.getElectionEvents()) {

			if (electionEvent.getId() == null || electionEvent.getId().isEmpty() || electionEvent.getAlias() == null || electionEvent.getAlias()
					.isEmpty()) {
				throw new ValidationException("Alias and/or id of election event can not be empty", ErrorCode.CONTENT_NOT_VALID);
			}

			row = new ElectionEventAliasToIdCsvRow(electionEvent.getAlias(), electionEvent.getId());
			rows.add(row);
		}

		return rows;
	}

	/**
	 * Method to create the default headers
	 *
	 * @return the default headers
	 */
	private static ElectionEventAliasToIdCsvRow createHeaders() {
		return new ElectionEventAliasToIdCsvRow(CSVHeaders.EEA2ID_ELECTION_EVENT_ALIAS, CSVHeaders.EEA2ID_ELECTION_EVENT_ID);
	}

}
