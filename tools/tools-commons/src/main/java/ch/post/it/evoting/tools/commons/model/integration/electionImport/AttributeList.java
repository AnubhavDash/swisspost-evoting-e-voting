/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

package ch.post.it.evoting.tools.commons.model.integration.electionImport;

import java.io.Serializable;
import java.util.Map;

public class AttributeList implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 3860291035099719440L;

	private String type;

	private String key;

	private Map<String, String> translation;

	public String getType() {
		return type;
	}

	public void setType(String type) {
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
	public void setKey(String key) {
		this.key = key;
	}

	public Map<String, String> getTranslation() {
		return translation;
	}

	public void setTranslation(Map<String, String> translation) {
		this.translation = translation;
	}

}
