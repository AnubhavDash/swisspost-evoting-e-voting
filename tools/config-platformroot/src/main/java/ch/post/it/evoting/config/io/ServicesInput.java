/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.io;

import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonCreator;

import ch.post.it.evoting.cryptolib.certificates.bean.CertificateParameters;

public class ServicesInput {

	private final Map<String, Set<CertificateParameters.Type>> serviceCertificateParameters;

	@JsonCreator
	public ServicesInput(Map<String, Set<CertificateParameters.Type>> serviceCertificateParameters) {
		this.serviceCertificateParameters = serviceCertificateParameters;
	}

	public Map<String, Set<CertificateParameters.Type>> getServiceCertificateParameters() {
		return serviceCertificateParameters;
	}

	/**
	 * Gets serviceNames.
	 *
	 * @return Value of serviceNames.
	 */
	public Set<String> getServiceNames() {
		return serviceCertificateParameters.keySet();
	}
}
