/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.google.common.collect.ImmutableList;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;

@JsonPropertyOrder({ "electionEventId", "verificationCardSetContexts", "combinedControlComponentPublicKeys", "electoralBoardPublicKey",
		"electionPublicKey", "choiceReturnCodesEncryptionPublicKey", "startTime", "finishTime" })
public class ElectionEventContext implements HashableList {

	@JsonProperty
	private final String electionEventId;

	@JsonProperty
	private final List<VerificationCardSetContext> verificationCardSetContexts;

	@JsonProperty
	private final List<ControlComponentPublicKeys> combinedControlComponentPublicKeys;

	@JsonProperty
	private final ElGamalMultiRecipientPublicKey electoralBoardPublicKey;

	@JsonProperty
	private final ElGamalMultiRecipientPublicKey electionPublicKey;

	@JsonProperty
	private final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;

	@JsonProperty
	private final LocalDateTime startTime;

	@JsonProperty
	private final LocalDateTime finishTime;

	@JsonCreator
	public ElectionEventContext(
			@JsonProperty("electionEventId")
					String electionEventId,
			@JsonProperty("verificationCardSetContexts")
					List<VerificationCardSetContext> verificationCardSetContexts,
			@JsonProperty("combinedControlComponentPublicKeys")
					List<ControlComponentPublicKeys> combinedControlComponentPublicKeys,
			@JsonProperty("electoralBoardPublicKey")
					ElGamalMultiRecipientPublicKey electoralBoardPublicKey,
			@JsonProperty("electionPublicKey")
					ElGamalMultiRecipientPublicKey electionPublicKey,
			@JsonProperty("choiceReturnCodesEncryptionPublicKey")
					ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey,
			@JsonProperty("startTime")
					LocalDateTime startTime,
			@JsonProperty("finishTime")
					LocalDateTime finishTime

	) {
		checkNotNull(electoralBoardPublicKey);
		checkNotNull(electionPublicKey);
		checkNotNull(choiceReturnCodesEncryptionPublicKey);
		checkNotNull(verificationCardSetContexts);
		checkNotNull(combinedControlComponentPublicKeys);
		checkNotNull(startTime);
		checkNotNull(finishTime);

		checkNotNull(electionEventId);
		validateUUID(electionEventId);

		int verificationCardSetContextsSize = verificationCardSetContexts.size();
		checkArgument(verificationCardSetContextsSize > 0, "VerificationCardSetContexts cannot be empty.");
		checkArgument(verificationCardSetContexts.stream().map(VerificationCardSetContext::getBallotBoxId).distinct().count()
				== verificationCardSetContextsSize, "VerificationCardSetContexts cannot contain duplicate BallotBoxIds.");
		checkArgument(verificationCardSetContexts.stream().map(VerificationCardSetContext::getVerificationCardSetId).distinct().count()
				== verificationCardSetContextsSize, "VerificationCardSetContexts cannot contain duplicate VerificationCardSetIds.");
		checkArgument(verificationCardSetContexts.stream().map(VerificationCardSetContext::getNumberOfWriteInFields).allMatch(n -> n >= 0),
				"VerificationCardSetContexts cannot contain negative numberOfWriteInFields.");

		int combinedControlComponentPublicKeysSize = combinedControlComponentPublicKeys.size();
		checkArgument(combinedControlComponentPublicKeysSize > 0, "CombinedControlComponentPublicKeys cannot be empty.");
		checkArgument(combinedControlComponentPublicKeysSize == 4,
				"CombinedControlComponentPublicKeys must contain four ControlComponentPublicKeys.");
		checkArgument(combinedControlComponentPublicKeys.stream().map(ControlComponentPublicKeys::getNodeId).distinct().count() == 4,
				"CombinedControlComponentPublicKeys must contain a key for each node [1..4].");

		List<ElGamalMultiRecipientPublicKey> ccrChoiceReturnCodePublicKeys = combinedControlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::getCcrChoiceReturnCodesEncryptionPublicKey).collect(Collectors.toList());

		ElGamalMultiRecipientPublicKey combinedCCrChoiceReturnCodesPublicKeys = IntStream.range(0, ccrChoiceReturnCodePublicKeys.get(0).size())
				.mapToObj(index -> {
					GqElement elementOne = ccrChoiceReturnCodePublicKeys.get(0).get(index);
					GqElement elementTwo = ccrChoiceReturnCodePublicKeys.get(1).get(index);
					GqElement elementThree = ccrChoiceReturnCodePublicKeys.get(2).get(index);
					GqElement elementFour = ccrChoiceReturnCodePublicKeys.get(3).get(index);
					return elementOne.multiply(elementTwo).multiply(elementThree).multiply(elementFour);
				}).collect(Collectors.collectingAndThen(Collectors.toList(), ElGamalMultiRecipientPublicKey::new));

		checkArgument(choiceReturnCodesEncryptionPublicKey.equals(combinedCCrChoiceReturnCodesPublicKeys),
				"Multiplication of the ccrChoiceReturnCodesPublicKeys must equal the choiceReturnCodesPublicKey");

		List<ElGamalMultiRecipientPublicKey> ccmElectionPublicKeys = combinedControlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::getCcmElectionPublicKey).collect(Collectors.toList());

		ElGamalMultiRecipientPublicKey combinedCCmElectionPublicKeys = IntStream.range(0, ccmElectionPublicKeys.get(0).size()).mapToObj(index -> {
			GqElement elementOne = ccmElectionPublicKeys.get(0).get(index);
			GqElement elementTwo = ccmElectionPublicKeys.get(1).get(index);
			GqElement elementThree = ccmElectionPublicKeys.get(2).get(index);
			return elementOne.multiply(elementTwo).multiply(elementThree).multiply(electoralBoardPublicKey.get(index));
		}).collect(Collectors.collectingAndThen(Collectors.toList(), ElGamalMultiRecipientPublicKey::new));

		checkArgument(electionPublicKey.equals(combinedCCmElectionPublicKeys),
				"Multiplication of the ccmElectionPublicKeys times the electoralBoardPublicKey equals the electionPublicKey");

		this.electionEventId = electionEventId;
		this.verificationCardSetContexts = verificationCardSetContexts;
		this.combinedControlComponentPublicKeys = combinedControlComponentPublicKeys;
		this.electoralBoardPublicKey = electoralBoardPublicKey;
		this.electionPublicKey = electionPublicKey;
		this.choiceReturnCodesEncryptionPublicKey = choiceReturnCodesEncryptionPublicKey;
		this.startTime = startTime;
		this.finishTime = finishTime;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public List<VerificationCardSetContext> getVerificationCardSetContexts() {
		return verificationCardSetContexts;
	}

	public List<ControlComponentPublicKeys> getCombinedControlComponentPublicKeys() {
		return combinedControlComponentPublicKeys;
	}

	public ElGamalMultiRecipientPublicKey getElectoralBoardPublicKey() {
		return electoralBoardPublicKey;
	}

	public ElGamalMultiRecipientPublicKey getElectionPublicKey() {
		return electionPublicKey;
	}

	public ElGamalMultiRecipientPublicKey getChoiceReturnCodesEncryptionPublicKey() {
		return choiceReturnCodesEncryptionPublicKey;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public LocalDateTime getFinishTime() {
		return finishTime;
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		return ImmutableList.of(HashableString.from(electionEventId),
				HashableList.from(verificationCardSetContexts),
				HashableList.from(combinedControlComponentPublicKeys),
				electoralBoardPublicKey,
				electionPublicKey,
				choiceReturnCodesEncryptionPublicKey,
				HashableString.from(startTime.toString()),
				HashableString.from(finishTime.toString()));
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ElectionEventContext that = (ElectionEventContext) o;
		return electionEventId.equals(that.electionEventId) && verificationCardSetContexts.equals(that.verificationCardSetContexts)
				&& combinedControlComponentPublicKeys.equals(that.combinedControlComponentPublicKeys) && electoralBoardPublicKey.equals(
				that.electoralBoardPublicKey) && electionPublicKey.equals(that.electionPublicKey) && choiceReturnCodesEncryptionPublicKey.equals(
				that.choiceReturnCodesEncryptionPublicKey) && startTime.equals(that.startTime) && finishTime.equals(that.finishTime);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, verificationCardSetContexts, combinedControlComponentPublicKeys, electoralBoardPublicKey,
				electionPublicKey,
				choiceReturnCodesEncryptionPublicKey, startTime, finishTime);
	}
}
