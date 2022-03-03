/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.votingserver.messagebrokerorchestrator;

import org.springframework.stereotype.Component;

@Component
public class QueueNameResolver {

	public enum QueueType {
		CREATE_LVCC_SHARE_RESPONSE("voting.return-codes.CreateLVCCShareResponse"),
		CREATE_LCC_SHARE_RESPONSE("voting.return-codes.CreateLCCShareResponse"),
		PARTIAL_DECRYPT_PCC_RESPONSE("voting.return-codes.PartialDecryptPCCResponse");

		private final String value;

		QueueType(final String value) {
			this.value = value;
		}

		public String getValue() {
			return value;
		}
	}

	public String[] get(final String typeName) {
		final QueueType type = Enum.valueOf(QueueType.class, typeName);
		return MessageBrokerOrchestratorApplication.NODE_IDS.stream()
				.map(nodeId -> String.format("%s.%s", type.getValue(), nodeId)).toArray(String[]::new);
	}
}
