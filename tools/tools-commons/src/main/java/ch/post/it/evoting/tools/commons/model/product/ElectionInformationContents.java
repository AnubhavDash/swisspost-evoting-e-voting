/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.product;

/**
 * An object to represent election information. It will be serialized to a json file in order to be used by other modules.
 */
public class ElectionInformationContents {

	private String _electionEventId;

	private String _electionRootCA;

	private String _servicesCA;

	private String _credentialsCA;

	private String _adminBoard;

	private String _authoritiesCA;

	private ElectionInformationParams _electionInformationParams;

	/**
	 *
	 */
	public ElectionInformationContents() {
	}

	/**
	 * @return Returns the electionEventId.
	 */
	public String getElectionEventId() {
		return _electionEventId;
	}

	/**
	 * @param electionEventId The electionEventId to set.
	 */
	public void setElectionEventId(final String electionEventId) {
		_electionEventId = electionEventId;
	}

	/**
	 * @return Returns the electionRootCA.
	 */
	public String getElectionRootCA() {
		return _electionRootCA;
	}

	/**
	 * @param electionRootCA The electionRootCA to set.
	 */
	public void setElectionRootCA(final String electionRootCA) {
		_electionRootCA = electionRootCA;
	}

	/**
	 * @return Returns the servicesCA.
	 */
	public String getServicesCA() {
		return _servicesCA;
	}

	/**
	 * @param servicesCA The servicesCA to set.
	 */
	public void setServicesCA(final String servicesCA) {
		_servicesCA = servicesCA;
	}

	/**
	 * @return Returns the credentialsCA.
	 */
	public String getCredentialsCA() {
		return _credentialsCA;
	}

	/**
	 * @param credentialsCA The credentialsCA to set.
	 */
	public void setCredentialsCA(final String credentialsCA) {
		_credentialsCA = credentialsCA;
	}

	/**
	 * @return Returns the electionInformationParams.
	 */
	public ElectionInformationParams getElectionInformationParams() {
		return _electionInformationParams;
	}

	/**
	 * @param electionInformationParams The electionInformationParams to set.
	 */
	public void setElectionInformationParams(final ElectionInformationParams electionInformationParams) {
		_electionInformationParams = electionInformationParams;
	}

	/**
	 * @return Returns the adminBoard.
	 */
	public String getAdminBoard() {
		return _adminBoard;
	}

	/**
	 * @param adminBoard The adminBoard to set.
	 */
	public void setAdminBoard(final String adminBoard) {
		_adminBoard = adminBoard;
	}

	/**
	 * @return Returns the authoritiesCA.
	 */
	public String getAuthoritiesCA() {
		return _authoritiesCA;
	}

	/**
	 * @param authoritiesCA The authoritiesCA to set.
	 */
	public void setAuthoritiesCA(final String authoritiesCA) {
		_authoritiesCA = authoritiesCA;
	}

}
