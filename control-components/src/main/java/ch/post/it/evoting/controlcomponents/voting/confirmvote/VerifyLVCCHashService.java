/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.voting.confirmvote;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.controlcomponents.domain.AllowListEntity;
import ch.post.it.evoting.controlcomponents.domain.AllowListEntityPrimaryKey;
import ch.post.it.evoting.controlcomponents.domain.AllowListRepository;
import ch.post.it.evoting.controlcomponents.voting.ReturnCodesNodeContext;
import ch.post.it.evoting.controlcomponents.voting.VerificationCardStateService;
import ch.post.it.evoting.cryptoprimitives.hashing.HashService;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

@Service
public class VerifyLVCCHashService {

	private final int nodeID;
	private final HashService hashService;
	private final AllowListRepository allowListRepository;
	private final VerificationCardStateService verificationCardStateService;

	public VerifyLVCCHashService(
			@Value("${nodeID}")
			final int nodeID, final HashService hashService,
			final AllowListRepository allowListRepository,
			final VerificationCardStateService verificationCardStateService) {
		this.nodeID = nodeID;
		this.hashService = hashService;
		this.allowListRepository = allowListRepository;
		this.verificationCardStateService = verificationCardStateService;
	}

	@SuppressWarnings("java:S117")
	public boolean verifyLVCCHash(final String hashedLongVoteCastReturnCode, final List<String> otherCCRsHashedLongVoteCastReturnCodes,
			final String verificationCardId, final ReturnCodesNodeContext context) {
		checkNotNull(hashedLongVoteCastReturnCode);
		checkNotNull(otherCCRsHashedLongVoteCastReturnCodes);
		checkNotNull(verificationCardId);
		checkNotNull(context);

		final String ee = context.getElectionEventId();
		final String vcs = context.getVerificationCardSetId();
		final String vc_id = verificationCardId;
		checkArgument(otherCCRsHashedLongVoteCastReturnCodes.size() == 3, "There must be exactly 3 other CCRs hashed long vote cast return codes.");
		final List<String> hlVCC = createHashedLongVoteCastReturnCodesList(hashedLongVoteCastReturnCode, otherCCRsHashedLongVoteCastReturnCodes);
		final List<String> L_lVCC = getAllowList(ee, vcs);

		checkArgument(verificationCardStateService.isLCCShareCreated(ee, vcs, vc_id),
				String.format("The CCR_j did not compute the long Choice Return Code shares for verification card %s.", verificationCardId));
		checkArgument(verificationCardStateService.isNotConfirmed(ee, vcs, vc_id),
				String.format("The CCR_j did already confirm the long Choice Return Code shares for verification card %s.", verificationCardId));

		final List<HashableString> i_aux_list = Stream.of("VerifyLVCCHash", ee, vcs, vc_id)
				.map(HashableString::from)
				.collect(ImmutableList.toImmutableList());
		final HashableList i_aux = HashableList.from(i_aux_list);
		final HashableString hlVCC_id_1 = HashableString.from(hlVCC.get(0));
		final HashableString hlVCC_id_2 = HashableString.from(hlVCC.get(1));
		final HashableString hlVCC_id_3 = HashableString.from(hlVCC.get(2));
		final HashableString hlVCC_id_4 = HashableString.from(hlVCC.get(3));
		final String hhlVCC_id = Base64.getEncoder().encodeToString(hashService.recursiveHash(i_aux, hlVCC_id_1, hlVCC_id_2, hlVCC_id_3, hlVCC_id_4));
		if (L_lVCC.contains(hhlVCC_id)) {
			verificationCardStateService.setConfirmed(ee, vcs, vc_id);
			return true;
		} else {
			return false;
		}
	}

	/**
	 * Creates a list containing all hashed Long Vote Cast Return Codes.
	 *
	 * @param hashedLongVoteCastReturnCode           the hashed long vote cast return code to be added to the list.
	 * @param otherCCRsHashedLongVoteCastReturnCodes the list of the other CRRs' hashed long vote cast return codes.
	 * @return a list containing all hashed long vote cast return codes ordered by their node IDs.
	 */
	private List<String> createHashedLongVoteCastReturnCodesList(final String hashedLongVoteCastReturnCode, final List<String> otherCCRsHashedLongVoteCastReturnCodes) {
		final List<String> hlvccList = new ArrayList<>();
		final int nodeIdIndex = nodeID - 1;
		for (int i = 0; i < otherCCRsHashedLongVoteCastReturnCodes.size() + 1; i++) {
			if (i < nodeIdIndex) {
				hlvccList.add(otherCCRsHashedLongVoteCastReturnCodes.get(i));
			} else if (i == nodeIdIndex) {
				hlvccList.add(hashedLongVoteCastReturnCode);
			} else {
				hlvccList.add(otherCCRsHashedLongVoteCastReturnCodes.get(i-1));
			}
		}
		return hlvccList;
	}

	private List<String> getAllowList(final String electionEventID, final String verificationCardSetID) {
		final AllowListEntityPrimaryKey allowListEntityPrimaryKey = new AllowListEntityPrimaryKey(electionEventID, verificationCardSetID);
		final Optional<AllowListEntity> allowListEntity = allowListRepository.findById(allowListEntityPrimaryKey);

		checkState(allowListEntity.isPresent(),
				"The partial Choice Return Codes allow list must exist for electionEventId and verificationCardSetId. [electionEventId: %s, verificationCardSetId: %s]",
				electionEventID, verificationCardSetID);

		return allowListEntity.get().getAllowList();
	}
}
