package com.inttra.mercury.booking.exceptions;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class ResolutionException extends IllegalArgumentException implements CodedException {

	private static final long serialVersionUID = 1L;
	
	private String code;

	private Contract contract;
	private EnrichedAttributes enrichedAttributes;

	public ResolutionException(String code, String message) {
		super(message);
		this.code = code;
		this.contract = null;
		this.enrichedAttributes = null;
	}

	public ResolutionException(String code, String message, Contract contract, EnrichedAttributes enrichedAttributes) {
		super(message);
		this.code = code;
		this.contract = contract;
		this.enrichedAttributes = enrichedAttributes;
	}

}
