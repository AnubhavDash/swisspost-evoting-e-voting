/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.tenant;

import ch.post.it.evoting.cryptolib.certificates.bean.CredentialProperties;

public class ConfigurationInput {

	private CredentialProperties tenantRootCA;

	/**
	 * Gets tenantRootCA.
	 *
	 * @return Value of tenantRootCA.
	 */
	public CredentialProperties getTenantRootCA() {
		return tenantRootCA;
	}

	/**
	 * Sets new tenantRootCA.
	 *
	 * @param tenantRootCA New value of tenantRootCA.
	 */
	public void setTenantRootCA(CredentialProperties tenantRootCA) {
		this.tenantRootCA = tenantRootCA;
	}
}
