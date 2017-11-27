package com.inttra.mercury.booking.validation;

public class ValidationSupport {

	public static final boolean notNullNotEmpty(String s) {
		return s != null && !"".equals(s.trim());
	}
}
