/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.io;

import ch.post.it.evoting.cryptolib.certificates.bean.CredentialProperties;

public class ConfigurationInput {

	private CredentialProperties platformRootCA;

	private CredentialProperties tenantCA;

	private CredentialProperties systemServicesEncryptionCert;

	/**
	 * Gets platformRootCA.
	 *
	 * @return Value of platformRootCA.
	 */
	public CredentialProperties getPlatformRootCA() {
		return platformRootCA;
	}

	/**
	 * Sets new platformRootCA.
	 *
	 * @param platformRootCA New value of platformRootCA.
	 */
	public void setPlatformRootCA(CredentialProperties platformRootCA) {
		this.platformRootCA = platformRootCA;
	}

	/**
	 * Gets tenantCA.
	 *
	 * @return Value of tenantCA.
	 */
	public CredentialProperties getTenantCA() {
		return tenantCA;
	}

	/**
	 * Sets new tenantCA.
	 *
	 * @param tenantCA New value of tenantCA.
	 */
	public void setTenantCA(CredentialProperties tenantCA) {
		this.tenantCA = tenantCA;
	}

	/**
	 * Gets the credential properties for service certificates for encryption.
	 * @return the credential properties for service certificates for encryption.
	 */
	public CredentialProperties getSystemServicesEncryptionCert() {
		return systemServicesEncryptionCert;
	}

	/**
	 * Sets the credential properties for service certificates for encryption.
	 *
	 * @param systemServicesEncryptionCert the credential properties for service certificates for encryption.
	 */
	public void setSystemServicesEncryptionCert(CredentialProperties systemServicesEncryptionCert) {
		this.systemServicesEncryptionCert = systemServicesEncryptionCert;
	}
}
