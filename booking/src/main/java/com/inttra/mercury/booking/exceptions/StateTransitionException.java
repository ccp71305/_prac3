package com.inttra.mercury.booking.exceptions;

import lombok.Getter;

public class StateTransitionException extends RuntimeException implements CodedException {

	private static final long serialVersionUID = 1L;

	@Getter
	private String code;
	
	@Getter
	private String message;
	
	public StateTransitionException(String code, String message) {
		this.code = code;
		this.message = message;
	}

}
