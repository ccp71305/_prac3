package com.inttra.mercury.booking.exceptions;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AuthorizationException extends SecurityException implements CodedException {

	private static final long serialVersionUID = 1L;
	
	private String code;
	
	public AuthorizationException(String code, String message) {
		super(message);
		this.code = code;
	}

}
