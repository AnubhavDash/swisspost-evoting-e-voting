/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service;

import ch.post.it.evoting.configuration.core.dataImport.exception.FullElectionEventDataImportProxyException;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventDataImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventImportResponse;

/**
 * The Interface FullElectionEventDataImportProxy.
 */
public interface FullElectionEventDataImportProxy {

	/**
	 * Store imported data.
	 *
	 * @param fullElectionEventDataImportRequest the full election event data import request
	 * @return the full election event import response
	 * @throws FullElectionEventDataImportProxyException the full election event data import proxy exception
	 */
	FullElectionEventImportResponse storeImportedData(final FullElectionEventDataImportRequest fullElectionEventDataImportRequest)
			throws FullElectionEventDataImportProxyException;
}
