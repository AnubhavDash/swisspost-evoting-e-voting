/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.domain.model.verification;

import java.io.IOException;
import java.io.InputStream;

import javax.json.JsonObject;

/**
 * Interface providing upload operations to verification card sets.
 */
public interface VerificationCardSetDataUploadRepository {

	/**
	 * Uploads the Return Codes mapping table from a given stream.
     * The client is responsible for closing the stream.
	 *
	 * @param electionEventId       the election event identifier
	 * @param verificationCardSetId the verification card set identifier
	 * @param adminBoardId          the administrative board identifier
	 * @param stream                the stream
	 * @throws IOException failed to upload the mapping.
	 */
	void uploadCodesMapping(String electionEventId, String verificationCardSetId, String adminBoardId, InputStream stream) throws IOException;

	/**
	 * Uploads the verification card data from a given stream. 
	 * The client is responsible for closing the stream.
	 *
	 * @param electionEventId       the election event identifier
	 * @param verificationCardSetId the verification card set identifier
	 * @param adminBoardId          the administrative board identifier
	 * @param stream                the stream
	 * @throws IOException failed to upload the data.
	 */
	void uploadVerificationCardData(String electionEventId, String verificationCardSetId, String adminBoardId, InputStream stream) throws IOException;

	/**
	 * Uploads the verification card set data given a voter information JSON object
	 * The client is responsible for closing the stream.
	 *
	 * @param electionEventId         the election event identifier
	 * @param verificationCardSetId   the verification card set identifier
	 * @param adminBoardId            the administrative board identifier
	 * @param voterInformationString  the voter information as a JSON object
	 * @throws IOException failed to upload the data.
	 */
	void uploadVerificationCardSetData(String electionEventId, String verificationCardSetId, String adminBoardId, JsonObject voterInformationString)
			throws IOException;

	/**
	 * Uploads the verification card derived keys from a given stream.
	 *
	 * @param electionEventId       the election event identifier
	 * @param verificationCardSetId the verification card set identifier
	 * @param adminBoardId          the administrative board identifier
	 * @param stream                the stream
	 * @throws IOException failed to upload the data.
	 */
	void uploadVerificationCardDerivedKeys(String electionEventId, String verificationCardSetId, String adminBoardId, InputStream stream)
			throws IOException;

}
