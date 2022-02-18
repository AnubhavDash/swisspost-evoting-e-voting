/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionImport;

import java.io.Serializable;
import java.util.Map;

public class CandidateList implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -3765888154220634083L;

	private String type;

	private String key;

	private Map<String, String> header;

	private Map<String, String> translation;

	public String getType() {
		return type;
	}

	public void setType(final String type) {
		this.type = type;
	}

	/**
	 * @return the key
	 */
	public String getKey() {
		return key;
	}

	/**
	 * @param key the key to set
	 */
	public void setKey(final String key) {
		this.key = key;
	}

	public Map<String, String> getTranslation() {
		return translation;
	}

	public void setTranslation(final Map<String, String> translation) {
		this.translation = translation;
	}

	public Map<String, String> getHeader() {
		return header;
	}

	public void setHeader(final Map<String, String> header) {
		this.header = header;
	}

}
