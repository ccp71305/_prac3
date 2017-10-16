package com.inttra.mercury.booking;

import java.util.Random;

public final class TestSupport {

	private static final Random random = new Random();
	
	public static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

	public static final String genRandomString(String prefix) {
		return genRandomString(prefix, 5 + random.nextInt(5));
	}
	
	public static final String genRandomString(String prefix, int numChars) {
		StringBuilder sb = new StringBuilder(prefix);
		for (int i = 0, alen = ALPHABET.length(); i < numChars; i++) {
			sb.append(ALPHABET.charAt(random.nextInt(alen)));
		}
		return sb.toString();
	}

	/**
	 * Generate a string of random words separated by a space.
	 */
	public static final String genRandomSentence() {
		StringBuilder sb = new StringBuilder();
		int numWords = 5 + random.nextInt(25);
		for (int i = 0; i < numWords; i++) {
			sb.append(genRandomString(""));
			if (i < numWords - 1) {
				sb.append(" ");
			}
			else {
				sb.append(". ");
			}
		}
		return sb.toString();
	}

}
