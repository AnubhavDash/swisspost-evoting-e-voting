/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionImport;

import java.io.Serializable;

public class AttributeProperties implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 1912243211688534560L;

	private java.util.LinkedList<AttributeList> attributeList = new java.util.LinkedList<>();

	private java.util.LinkedList<CandidateList> candidateList = new java.util.LinkedList<>();

	private java.util.LinkedList<AttributeList> apparentmentList = new java.util.LinkedList<>();

	private java.util.LinkedList<AttributeList> sousApparentmentList = new java.util.LinkedList<>();

	private java.util.LinkedList<AttributeList> initialAccumulationList = new java.util.LinkedList<>();

	private java.util.LinkedList<AttributeList> positionOnListList = new java.util.LinkedList<>();

	public java.util.LinkedList<AttributeList> getAttributeList() {
		return attributeList;
	}

	public void setAttributeList(final java.util.LinkedList<AttributeList> attributeList) {
		this.attributeList = attributeList;
	}

	public java.util.LinkedList<CandidateList> getCandidateList() {
		return candidateList;
	}

	public void setCandidateList(final java.util.LinkedList<CandidateList> candidateList) {
		this.candidateList = candidateList;
	}

	/**
	 * @return the apparentmentList
	 */
	public java.util.LinkedList<AttributeList> getApparentmentList() {
		return apparentmentList;
	}

	/**
	 * @param apparentmentList the apparentmentList to set
	 */
	public void setApparentmentList(final java.util.LinkedList<AttributeList> apparentmentList) {
		this.apparentmentList = apparentmentList;
	}

	/**
	 * @return the sousApparentmentList
	 */
	public java.util.LinkedList<AttributeList> getSousApparentmentList() {
		return sousApparentmentList;
	}

	/**
	 * @param sousApparentmentList the sousApparentmentList to set
	 */
	public void setSousApparentmentList(final java.util.LinkedList<AttributeList> sousApparentmentList) {
		this.sousApparentmentList = sousApparentmentList;
	}

	/**
	 * @return the initialAccumulationList
	 */
	public java.util.LinkedList<AttributeList> getInitialAccumulationList() {
		return initialAccumulationList;
	}

	/**
	 * @param initialAccumulationList the initialAccumulationList to set
	 */
	public void setInitialAccumulationList(final java.util.LinkedList<AttributeList> initialAccumulationList) {
		this.initialAccumulationList = initialAccumulationList;
	}

	/**
	 * @return the positionOnListList
	 */
	public java.util.LinkedList<AttributeList> getPositionOnListList() {
		return positionOnListList;
	}

	/**
	 * @param positionOnListList the positionOnListList to set
	 */
	public void setPositionOnListList(final java.util.LinkedList<AttributeList> positionOnListList) {
		this.positionOnListList = positionOnListList;
	}

}
