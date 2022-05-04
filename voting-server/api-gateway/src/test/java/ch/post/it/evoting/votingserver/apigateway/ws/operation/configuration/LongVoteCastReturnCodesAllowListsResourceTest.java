/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.votingserver.apigateway.ws.operation.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Application;
import javax.ws.rs.core.MediaType;

import org.glassfish.jersey.internal.inject.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonArray;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowList;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsPayload;
import ch.post.it.evoting.domain.configuration.setupvoting.LongVoteCastReturnCodesAllowListsResponsePayload;
import ch.post.it.evoting.votingserver.apigateway.services.infrastructure.remote.controlcomponents.MessageBrokerOrchestratorClient;
import ch.post.it.evoting.votingserver.commons.infrastructure.remote.client.RestClientInterceptor;
import ch.post.it.evoting.votingserver.commons.tracking.TrackIdGenerator;

import retrofit2.Call;
import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

@ExtendWith(SystemStubsExtension.class)
@DisplayName("LongVoteCastReturnCodesAllowListsResource")
class LongVoteCastReturnCodesAllowListsResourceTest extends JerseyTest {
	@Mock
	Logger logger;

	@SystemStub
	public static EnvironmentVariables environmentVariables = new EnvironmentVariables();

	private static final ObjectMapper domainMapper = DomainObjectMapper.getNewInstance();

	@Mock
	private TrackIdGenerator trackIdGenerator;
	@Mock
	private HttpServletRequest servletRequest;
	@Mock
	private MessageBrokerOrchestratorClient messageBrokerOrchestratorClient;

	@InjectMocks
	private LongVoteCastReturnCodesAllowListsResource sut;

	@Override
	protected Application configure() {
		try (final AutoCloseable closable = MockitoAnnotations.openMocks(this)) {

			final AbstractBinder binder = new AbstractBinder() {
				@Override
				protected void configure() {
					bind(logger).to(Logger.class);
					bind(trackIdGenerator).to(TrackIdGenerator.class);
					bind(servletRequest).to(HttpServletRequest.class);
					bind(messageBrokerOrchestratorClient).to(MessageBrokerOrchestratorClient.class);
				}
			};

			forceSet(TestProperties.CONTAINER_PORT, "0");

			return new ResourceConfig().register(sut).register(binder);
		} catch (final Exception ex) {
			throw new RuntimeException("Problem creating configuration of JAX_RS Application", ex);
		}
	}

	private void commonMockPreparation() {
		when(servletRequest.getHeader(RestClientInterceptor.HEADER_ORIGINATOR)).thenReturn("originator");
		when(servletRequest.getHeader(RestClientInterceptor.HEADER_SIGNATURE)).thenReturn("signature");

		when(servletRequest.getRemoteAddr()).thenReturn("");
		when(servletRequest.getLocalAddr()).thenReturn("");
	}

	@Test
	void uploadLongVoteCastReturnCodesAllowLists() throws IOException {
		final String path = "/mo/" + LongVoteCastReturnCodesAllowListsResource.LONG_VOTE_ALLOW_LIST_PATH;
		final String electionEventId = "e3e3c2fd8a16489291c5c24e7b74b26e";
		final List<String> elements = Arrays.asList("1", "2");
		final LongVoteCastReturnCodesAllowList longVoteCastReturnCodesAllowList = new LongVoteCastReturnCodesAllowList(
				"e3e3c2fd8a16483591c5c24e7b74c26e", elements);
		final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowListList = new ArrayList<>();
		longVoteCastReturnCodesAllowListList.add(longVoteCastReturnCodesAllowList);
		final CryptoPrimitivesPayloadSignature signature = new CryptoPrimitivesPayloadSignature(new byte[0], new X509Certificate[0]);

		final LongVoteCastReturnCodesAllowListsPayload request =
				new LongVoteCastReturnCodesAllowListsPayload(electionEventId, longVoteCastReturnCodesAllowListList, signature);

		final LongVoteCastReturnCodesAllowListsResponsePayload reply = new LongVoteCastReturnCodesAllowListsResponsePayload(1,
				electionEventId, signature);
		final String replyJson = domainMapper.writeValueAsString(reply);
		@SuppressWarnings("unchecked")
		final Call<JsonArray> callMock = (Call<JsonArray>) Mockito.mock(Call.class, invocation -> {
			final JsonArray result = new JsonArray();
			result.add(replyJson);
			return retrofit2.Response.success(result);
		});

		commonMockPreparation();

		when(messageBrokerOrchestratorClient.uploadLongVoteCastReturnCodesAllowLists(eq(electionEventId), any()))
				.thenReturn(callMock);

		final WebTarget webTarget = target(path).resolveTemplate("electionEventId", electionEventId);

		try (final javax.ws.rs.core.Response response = webTarget.request().post(Entity.entity(request, MediaType.APPLICATION_JSON_TYPE))) {
			assertEquals(javax.ws.rs.core.Response.Status.OK.getStatusCode(), response.getStatus());
			assertTrue(response.hasEntity());
		}
	}

}