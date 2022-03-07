package ch.post.it.evoting.distributedprocessing.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@Disabled("Test takes more than 30 minutes on Jenkins. To be fixed.")
@ExtendWith(SpringExtension.class)
@SpringBootTest()
class CommandServiceTest {

	@Autowired
	CommandService commandService;

	@BeforeAll
	public static void bootstrap(@Autowired	CommandService commandService) throws NoSuchAlgorithmException {

		CommandId commandIdOneNodeOne =	new CommandId.Builder().contextId("1").context("unique-id-1").correlationId("key-generation").nodeId(1).build();
		CommandId commandIdOneNodeTwo =	new CommandId.Builder().contextId("1").context("unique-id-1").correlationId("key-generation").nodeId(2).build();

		SecureRandom secureRandom = SecureRandom.getInstanceStrong();
		byte[] requestPayload = new byte[10];

		secureRandom.nextBytes(requestPayload);
		commandService.saveRequest(commandIdOneNodeOne, requestPayload);
		commandService.saveRequest(commandIdOneNodeTwo, requestPayload);
	}

	@Test
	void findIdenticalCommand() {
		CommandId commandIdOneNodeOne =	new CommandId.Builder().contextId("1").context("unique-id-1").correlationId("key-generation").nodeId(1).build();

		Optional<Command> identicalCommand = commandService.findIdenticalCommand(commandIdOneNodeOne);
		assertTrue(identicalCommand.isPresent());
	}

	@Test
	void findSemanticallyIdenticalCommand() {
		CommandId commandIdOneNodeTwo =	new CommandId.Builder().contextId("2").context("unique-id-1").correlationId("key-generation").nodeId(1).build();

		Optional<Command> identicalCommand = commandService.findIdenticalCommand(commandIdOneNodeTwo);
		assertFalse(identicalCommand.isPresent());

		Optional<Command> semanticallyIdenticalCommand = commandService.findSemanticallyIdenticalCommand(commandIdOneNodeTwo);
		assertTrue(semanticallyIdenticalCommand.isPresent());
	}

	@Test
	void failToFindCommand() {
		CommandId commandIdTwoNodeTwo =	new CommandId.Builder().contextId("1").context("unique-id-2").correlationId("key-generation").nodeId(1).build();

		Optional<Command> identicalCommand = commandService.findIdenticalCommand(commandIdTwoNodeTwo);
		assertFalse(identicalCommand.isPresent());

		Optional<Command> semanticallyIdenticalCommand = commandService.findSemanticallyIdenticalCommand(commandIdTwoNodeTwo);
		assertFalse(semanticallyIdenticalCommand.isPresent());
	}

	@Test
	void saveResponseSuccessfullyFindRequest() throws NoSuchAlgorithmException {
		String contextId = "unique-id-1";
		String context = "key-generation";
		CommandId commandIdOneNodeOne =	new CommandId.Builder().contextId("1").context(contextId).correlationId(context).nodeId(1).build();

		boolean requestForContextIdAndContextAlreadyPresent = commandService.isRequestForContextIdAndContextAlreadyPresent(contextId, context);
		assertTrue(requestForContextIdAndContextAlreadyPresent);

		SecureRandom secureRandom = SecureRandom.getInstanceStrong();

		byte[] responsePayload = new byte[10];
		secureRandom.nextBytes(responsePayload);
		Command command = commandService.saveResponse(commandIdOneNodeOne, responsePayload);
		assertNotNull(command.getResponsePayload());

	}

	@Test
	void saveResponseFailingToFindRequest() throws NoSuchAlgorithmException {
		CommandId commandIdOneNodeOne =	new CommandId.Builder().contextId("3").context("unique-id-1").correlationId("key-generation").nodeId(1).build();

		SecureRandom secureRandom = SecureRandom.getInstanceStrong();

		byte[] responsePayload = new byte[10];
		secureRandom.nextBytes(responsePayload);
		assertThrows(IllegalStateException.class, () -> commandService.saveResponse(commandIdOneNodeOne, responsePayload));

	}

	@Test
	void findAllMessagesWithCorrelationId() {
		String correlationId = "1";
		List<Command> allMessagesWithCorrelationId = commandService.findAllCommandsWithCorrelationId(correlationId);
		assertEquals(2, allMessagesWithCorrelationId.size());
	}
}