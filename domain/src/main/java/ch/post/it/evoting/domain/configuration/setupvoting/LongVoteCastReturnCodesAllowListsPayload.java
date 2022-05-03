/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesPayloadSignature;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

@JsonPropertyOrder({ "electionEventId", "longVoteCastReturnCodesAllowLists", "signature" })
public class LongVoteCastReturnCodesAllowListsPayload implements SignedPayload {

	@JsonProperty
	private final String electionEventId;

	@JsonProperty
	private final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists;

	@JsonProperty
	private CryptoPrimitivesPayloadSignature signature;

	@JsonCreator
	public LongVoteCastReturnCodesAllowListsPayload(
			@JsonProperty("electionEventId")
			final String electionEventId,

			@JsonProperty("longVoteCastReturnCodesAllowLists")
			final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists,

			@JsonProperty("signature")
			final CryptoPrimitivesPayloadSignature signature
	) {

		this.electionEventId = validateUUID(electionEventId);
		this.longVoteCastReturnCodesAllowLists = checkNotNull(longVoteCastReturnCodesAllowLists);
		this.signature = checkNotNull(signature);
	}

	public LongVoteCastReturnCodesAllowListsPayload(final String electionEventId,
			final List<LongVoteCastReturnCodesAllowList> longVoteCastReturnCodesAllowLists) {
		this.electionEventId = validateUUID(electionEventId);
		this.longVoteCastReturnCodesAllowLists = checkNotNull(longVoteCastReturnCodesAllowLists);
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public List<LongVoteCastReturnCodesAllowList> getLongVoteCastReturnCodesAllowLists() {
		return longVoteCastReturnCodesAllowLists;
	}

	public CryptoPrimitivesPayloadSignature getSignature() {
		return signature;
	}

	public void setSignature(final CryptoPrimitivesPayloadSignature signature) {
		this.signature = checkNotNull(signature);
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		final List<HashableString> hashableLongVoteCastReturnCodesAllowListElements = longVoteCastReturnCodesAllowLists.stream()
				.map(LongVoteCastReturnCodesAllowList::getAllowList)
				.flatMap(Collection::stream)
				.map(HashableString::from)
				.collect(Collectors.toList());

		return ImmutableList.of(HashableString.from(electionEventId), HashableList.from(hashableLongVoteCastReturnCodesAllowListElements));
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final LongVoteCastReturnCodesAllowListsPayload that = (LongVoteCastReturnCodesAllowListsPayload) o;
		return electionEventId.equals(that.electionEventId) &&
				longVoteCastReturnCodesAllowLists.equals(that.longVoteCastReturnCodesAllowLists)
				&& Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, longVoteCastReturnCodesAllowLists, signature);
	}
}
