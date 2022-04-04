/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.configuration.electioncontext;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.UncheckedIOException;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.domain.configuration.ElectionEventContext;

@Service
public class ElectionContextService {

	private final ObjectMapper objectMapper;
	private final ElectionContextRepository electionContextRepository;

	public ElectionContextService(final ObjectMapper objectMapper,
			final ElectionContextRepository electionContextRepository) {
		checkNotNull(objectMapper);
		checkNotNull(electionContextRepository);

		this.objectMapper = objectMapper;
		this.electionContextRepository = electionContextRepository;
	}

	public void save(final ElectionEventContext electionEventContext) {
		checkNotNull(electionEventContext);

		byte[] serializedCombinedControlComponentPublicKeys;
		byte[] serializedElectoralBoardPublicKey;
		byte[] serializedElectionPublicKey;
		byte[] serializedChoiceReturnCodesPublicKey;
		try {
			serializedCombinedControlComponentPublicKeys = objectMapper.writeValueAsBytes(
					electionEventContext.getCombinedControlComponentPublicKeys());
			serializedElectoralBoardPublicKey = objectMapper.writeValueAsBytes(electionEventContext.getElectoralBoardPublicKey());
			serializedElectionPublicKey = objectMapper.writeValueAsBytes(electionEventContext.getElectionPublicKey());
			serializedChoiceReturnCodesPublicKey = objectMapper.writeValueAsBytes(electionEventContext.getChoiceReturnCodesEncryptionPublicKey());

		} catch (JsonProcessingException e) {
			throw new UncheckedIOException("Failed to serialize election event context.", e);
		}
		ElectionContextEntity electionContextEntity = new ElectionContextEntity.Builder()
				.setElectionEventId(electionEventContext.getElectionEventId())
				.setCombinedControlComponentPublicKey(serializedCombinedControlComponentPublicKeys)
				.setElectoralBoardPublicKey(serializedElectoralBoardPublicKey)
				.setElectionPublicKey(serializedElectionPublicKey)
				.setChoiceReturnCodesEncryptionPublicKey(serializedChoiceReturnCodesPublicKey)
				.setStartTime(electionEventContext.getStartTime())
				.setFinishTime(electionEventContext.getFinishTime())
				.build();
		electionContextRepository.save(electionContextEntity);
	}
}
