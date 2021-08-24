/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.install;

import ch.post.it.evoting.domain.election.model.tenant.TenantInstallationData;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface InstallTenantClient {

	/**
	 * The Constant PARAMETER_VALUE_TENANT_ID.
	 */
	public static final String PARAMETER_VALUE_TENANT_ID = "tenantId";

	String HEADER_X_TRACKING_ID = "X-Request-ID";

	@POST("tenantdata/tenant/{tenantId}")
	Call<ResponseBody> postToContext(
			@Header(HEADER_X_TRACKING_ID)
					String trackingId,
			@Path(PARAMETER_VALUE_TENANT_ID)
					String tenantId,
			@Body
			final TenantInstallationData tenantInstallationData);

	@POST("tenantdata/secured/tenant/{tenantId}")
	Call<ResponseBody> postToCrContext(
			@Header(HEADER_X_TRACKING_ID)
					String trackingId,
			@Path(PARAMETER_VALUE_TENANT_ID)
					String tenantId,
			@Body
			final TenantInstallationData tenantInstallationData);

}
