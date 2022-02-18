/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.install;

import ch.post.it.evoting.domain.election.model.platform.PlatformInstallationData;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface InstallPlatformClient {

	String HEADER_X_TRACKING_ID = "X-Request-ID";

	@POST(".")
	Call<ResponseBody> postToContext(
			@Header(HEADER_X_TRACKING_ID)
					String trackingId,
			@Body
			final PlatformInstallationData platformInstallationData);
}
