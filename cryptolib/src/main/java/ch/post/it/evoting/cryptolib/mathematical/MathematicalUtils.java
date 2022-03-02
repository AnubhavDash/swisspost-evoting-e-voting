/*
 * (c) Original Developers indicated in attribution.txt, 2022. All Rights Reserved.
 */
package ch.post.it.evoting.cryptolib.mathematical;

/**
 * Exposes mathematical operations.
 */
public class MathematicalUtils {

	private MathematicalUtils() {
	}

	/**
	 * Gets the certainty level corresponding to the bit length of the number, according to FIPS-186-4 Table C.1.
	 *
	 * @param length length in bits.
	 * @return a certainty level.
	 */
	public static int getCertaintyForLength(final int length) {
		if (length <= 1024) {
			return 80;
		} else if (length <= 2048) {
			return 112;
		} else {
			return 128;
		}
	}

}
