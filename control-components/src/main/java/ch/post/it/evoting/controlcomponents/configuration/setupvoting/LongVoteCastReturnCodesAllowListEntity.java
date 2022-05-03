/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.setupvoting;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import ch.post.it.evoting.controlcomponents.AllowListConverter;
import ch.post.it.evoting.controlcomponents.VerificationCardSetEntity;

@Entity
@Table(name = "LONG_VOTE_CAST_RETURN_CODES_ALLOW_LIST")
public class LongVoteCastReturnCodesAllowListEntity {

	@Id
	private Long id;

	@OneToOne(fetch = FetchType.LAZY)
	@MapsId
	@JoinColumn(name = "VERIFICATION_CARD_SET_FK_ID")
	private VerificationCardSetEntity verificationCardSetEntity;

	@Convert(converter = AllowListConverter.class)
	private List<String> longVoteCastReturnCodesAllowList;

	@Version
	private Integer changeControlId;

	public LongVoteCastReturnCodesAllowListEntity() {
	}

	public LongVoteCastReturnCodesAllowListEntity(final VerificationCardSetEntity verificationCardSetEntity,
			final List<String> longVoteCastReturnCodesAllowList) {
		this.verificationCardSetEntity = checkNotNull(verificationCardSetEntity);
		this.longVoteCastReturnCodesAllowList = checkNotNull(longVoteCastReturnCodesAllowList);
	}

	public VerificationCardSetEntity getVerificationCardSetEntity() {
		return verificationCardSetEntity;
	}

	public List<String> getLongVoteCastReturnCodesAllowList() {
		return longVoteCastReturnCodesAllowList;
	}
}
