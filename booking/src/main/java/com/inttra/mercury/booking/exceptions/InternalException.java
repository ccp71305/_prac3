package com.inttra.mercury.booking.exceptions;

import com.inttra.mercury.booking.model.Contract;
import lombok.Getter;

/**
 *
 */
@Getter
public class InternalException extends RuntimeException {

    private Throwable exception;
    private Contract contract;

    public InternalException(String message) {
        super(message);
    }

    public InternalException(String message, Throwable exception) {
        super(message);
        this.exception = exception;
    }
    
    public InternalException(String message, Throwable exception, Contract contract) {
        super(message);
        this.exception = exception;
        this.contract = contract;
    }
}

