package com.inttra.mercury.authentication.ptui;

import lombok.Data;

/**
 * WARN: do not change field name, name is associated with json name
 */
@Data
public class AuthServiceResponse {
	private String status;
	private String errorcode;
	private String errordescription;
	private ResponseContent content;
	private String exceptions;
}
