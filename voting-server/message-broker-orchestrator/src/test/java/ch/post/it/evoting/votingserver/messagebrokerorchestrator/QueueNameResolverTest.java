/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.votingserver.messagebrokerorchestrator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

class QueueNameResolverTest {

	private final QueueNameResolver queueNameResolver = new QueueNameResolver();

	@Test
	void testGet() {
		final String[] lcc = queueNameResolver.get(QueueNameResolver.QueueType.CREATE_LCC_SHARE_RESPONSE.name());

		assertEquals(MessageBrokerOrchestratorApplication.NODE_IDS.size(), lcc.length);
		Arrays.stream(lcc).forEach(q -> {
			assertTrue(q.startsWith(QueueNameResolver.QueueType.CREATE_LCC_SHARE_RESPONSE.getValue()+"."));
			assertTrue(MessageBrokerOrchestratorApplication.NODE_IDS.contains(Integer.parseInt(q.substring(q.lastIndexOf('.')+1))));
		});
	}
}