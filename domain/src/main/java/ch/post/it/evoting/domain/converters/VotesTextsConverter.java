/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.converters;

import static com.google.common.base.Preconditions.checkNotNull;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Converter
public class VotesTextsConverter implements AttributeConverter<ImmutableList<VoteTexts>, byte[]> {

	private final JsonMapper jsonMapper;

	public VotesTextsConverter(final JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	@Override
	public byte[] convertToDatabaseColumn(final ImmutableList<VoteTexts> votesTexts) {
		checkNotNull(votesTexts);

		return jsonMapper.writeValueAsBytes(votesTexts);
	}

	@Override
	public ImmutableList<VoteTexts> convertToEntityAttribute(final byte[] votesTexts) {
		checkNotNull(votesTexts);

		return jsonMapper.readValue(votesTexts, new TypeReference<>() {});
	}

}
