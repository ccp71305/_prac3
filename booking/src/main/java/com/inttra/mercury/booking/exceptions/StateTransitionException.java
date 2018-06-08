package com.inttra.mercury.booking.exceptions;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;

import lombok.Getter;

public class StateTransitionException extends RuntimeException implements CodedException {

	private static final long serialVersionUID = 1L;

	@Getter
	private String code;
	
	@Getter
	private String message;
	
	@Getter
	private Contract contract;
	
	@Getter
	private EnrichedAttributes enrichedAttributes;
	
	public StateTransitionException(String code, String message, Contract contract, EnrichedAttributes enrichedAttributes) {
		this.code = code;
		this.message = message;
		this.contract = contract;
		this.enrichedAttributes = enrichedAttributes;
	}

}
