package com.inttra.mercury.booking.validation;

import java.util.HashMap;
import java.util.Map;

import javax.el.ELContext;

import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.util.MessageSupport;

public class ValidationSupport {

	public static final ELContext newELContext(Input input, ValidationContext validationContext) {
		Map<String, Object> root = new HashMap<String, Object>();
		root.put("context", validationContext);
		root.put("input", input);
		return MessageSupport.newELContext(root);
	}

}
