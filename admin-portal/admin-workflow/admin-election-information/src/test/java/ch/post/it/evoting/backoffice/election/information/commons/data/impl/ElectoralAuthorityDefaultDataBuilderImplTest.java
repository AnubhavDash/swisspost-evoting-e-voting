/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.data.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.commons.data.ElectoralAuthorityDefaultDataBuilder;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;

/**
 * The Class ElectoralAuthorityDefaultDataBuilderImplTest.
 */
public class ElectoralAuthorityDefaultDataBuilderImplTest {

	/**
	 * The class under test.
	 */
	private final ElectoralAuthorityDefaultDataBuilder classUnderTest = new ElectoralAuthorityDefaultDataBuilderImpl();

	/**
	 * Test build electoral authority.
	 */
	@Test
	public void testBuildElectoralAuthority() {

		/* Preparation */
		final LocalDateTime now = LocalDateTime.now();
		final Date nowAsDate = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());

		final Tenant tenant = new Tenant();
		tenant.setId("T1");
		tenant.setName("Nikos");

		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("1");
		electionEvent.setTitle("eet");
		electionEvent.setAlias("eea");
		electionEvent.setDescription("eed");
		electionEvent.setCreated(now);
		electionEvent.setLastModified(now);
		electionEvent.setDateFrom(now);
		electionEvent.setDateTo(now);
		electionEvent.setTenant(tenant);
		electionEvent.setGracePeriod(5555);

		/* Execution */
		final ElectoralAuthority electoralAuthority = classUnderTest.buildElectoralAuthority(electionEvent, nowAsDate);

		/* Verification */
		assertNotNull(electoralAuthority);
		assertNotNull(electoralAuthority.getId());
		assertEquals("Default Electoral Authority Title", electoralAuthority.getTitle());
		assertEquals("Default EA Alias", electoralAuthority.getAlias());
		assertEquals("Default Electoral Authority Description", electoralAuthority.getDescription());
		assertEquals(Status.NEW, electoralAuthority.getStatus());
		assertEquals(nowAsDate, electoralAuthority.getCreated());
		assertEquals(nowAsDate, electoralAuthority.getLastModified());
		assertEquals(electionEvent, electoralAuthority.getElectionEvent());
		assertEquals(2, electoralAuthority.getElectoralBoardMembers().size());
	}

}
