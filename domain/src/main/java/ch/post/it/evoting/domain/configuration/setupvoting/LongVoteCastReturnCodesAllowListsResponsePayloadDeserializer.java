/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration.setupvoting;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;

public class LongVoteCastReturnCodesAllowListsResponsePayloadDeserializer extends JsonDeserializer<LongVoteCastReturnCodesAllowListsResponsePayload> {

	@Override
	public LongVoteCastReturnCodesAllowListsResponsePayload deserialize(final JsonParser parser, final DeserializationContext deserializationContext)
			throws IOException {

		final ObjectMapper mapper = DomainObjectMapper.getNewInstance();

		final JsonNode node = mapper.readTree(parser);
		final int nodeId = node.get("nodeId").asInt();
		final String electionEventId = mapper.readValue(node.get("electionEventId").toString(), String.class);
		final CryptoPrimitivesPayloadSignature signature = mapper.readValue(node.get("signature").toString(), CryptoPrimitivesPayloadSignature.class);

		return new LongVoteCastReturnCodesAllowListsResponsePayload(nodeId, electionEventId, signature);
	}
}
