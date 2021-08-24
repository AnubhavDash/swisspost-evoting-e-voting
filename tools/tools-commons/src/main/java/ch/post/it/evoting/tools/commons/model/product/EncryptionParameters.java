/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.model.product;

/**
 * An object to represent encryption parameters information. It will be serialized to a json file in order to be used by other modules.*
 */
public class EncryptionParameters {

	private String _p;

	private String _q;

	private String _g;

	/**
	 *
	 */
	public EncryptionParameters() {
	}

	/**
	 * @param p
	 * @param q
	 * @param g
	 */
	public EncryptionParameters(final String p, final String q, final String g) {
		super();
		_p = p;
		_q = q;
		_g = g;
	}

	/**
	 * @return Returns the p.
	 */
	public String getP() {
		return _p;
	}

	/**
	 * @param p The p to set.
	 */
	public void setP(final String p) {
		_p = p;
	}

	/**
	 * @return Returns the q.
	 */
	public String getQ() {
		return _q;
	}

	/**
	 * @param q The q to set.
	 */
	public void setQ(final String q) {
		_q = q;
	}

	/**
	 * @return Returns the g.
	 */
	public String getG() {
		return _g;
	}

	/**
	 * @param g The g to set.
	 */
	public void setG(final String g) {
		_g = g;
	}

}
