/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.ech.results.counter.model.dto;

import java.util.List;

public class ResultCounter {

	private List<CCountingCircle> countingCircles;

	/**
	 * @return the countingCircles
	 */
	public List<CCountingCircle> getCountingCircles() {
		return countingCircles;
	}

	/**
	 * @param countingCircles the countingCircles to set
	 */
	public void setCountingCircles(List<CCountingCircle> countingCircles) {
		this.countingCircles = countingCircles;
	}

}
