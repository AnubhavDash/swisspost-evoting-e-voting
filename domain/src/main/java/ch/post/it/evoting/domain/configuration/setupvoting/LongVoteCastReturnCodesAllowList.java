/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({ "verificationCardSetId", "allowList" })
public class LongVoteCastReturnCodesAllowList {

	@JsonProperty
	private final String verificationCardSetId;

	@JsonProperty
	private final List<String> allowList;

	@JsonCreator
	public LongVoteCastReturnCodesAllowList(
			@JsonProperty("verificationCardSetId")
			final String verificationCardSetId,

			@JsonProperty("allowList")
			final List<String> allowList) {

		this.verificationCardSetId = validateUUID(verificationCardSetId);
		this.allowList = checkNotNull(allowList);
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public List<String> getAllowList() {
		return allowList;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final LongVoteCastReturnCodesAllowList that = (LongVoteCastReturnCodesAllowList) o;
		return verificationCardSetId.equals(that.verificationCardSetId) &&
				allowList.equals(that.allowList);
	}

	@Override
	public int hashCode() {
		return Objects.hash(verificationCardSetId, allowList);
	}
}
