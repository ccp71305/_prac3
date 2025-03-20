package com.inttra.mercury.booking.exceptions;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import lombok.Data;

import jakarta.ws.rs.NotFoundException;

@Data
public class BookingNotFoundException extends NotFoundException implements CodedException {
    private static final long serialVersionUID = 1L;

    private String code;

    private Contract contract;
    private EnrichedAttributes enrichedAttributes;

    public BookingNotFoundException(String code, String message, Contract contract, EnrichedAttributes enrichedAttributes) {
        super(message);
        this.code = code;
        this.contract = contract;
        this.enrichedAttributes = enrichedAttributes;
    }

    public BookingNotFoundException(String code, String message) {
        this(code, message, null, null);
    }
}
