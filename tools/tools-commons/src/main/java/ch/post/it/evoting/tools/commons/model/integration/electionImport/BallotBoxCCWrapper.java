/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.integration.electionImport;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

public class BallotBoxCCWrapper implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 41291600348442138L;

	private String countingCircleId;

	private String domainOfInfluenceId;

	private List<EIContest> contestsList;

	private BigInteger numberOfVoters;

	public String getCountingCircleId() {
		return countingCircleId;
	}

	public List<EIContest> getContestsList() {
		return contestsList;
	}

	public BigInteger getNumberOfVoters() {
		return numberOfVoters;
	}

	public String getDomainOfInfluenceId() {
		return domainOfInfluenceId;
	}

	public BallotBoxCCWrapper withCountingCircleID(final String countingCircleId) {
		this.countingCircleId = countingCircleId;
		return this;
	}

	public BallotBoxCCWrapper withContestsList(final List<EIContest> contestsList) {
		this.contestsList = contestsList;
		return this;
	}

	public BallotBoxCCWrapper withNumberOfVoters(final BigInteger numberOfVoters) {
		this.numberOfVoters = numberOfVoters;
		return this;
	}

	public BallotBoxCCWrapper withDomainOfInfluenceId(final String domainOfInfluenceId) {
		this.domainOfInfluenceId = domainOfInfluenceId;
		return this;
	}

	public void insertContests(final List<EIContest> newContests) {
		newContests.stream().forEach(nc -> {
			final Optional<EIContest> opCotest = this.contestsList.stream().filter(c -> c.getAlias().equals(nc.getAlias())).findFirst();
			if (opCotest.isPresent()) {
				contestsList.add(nc);
			}
		});
	}
}
