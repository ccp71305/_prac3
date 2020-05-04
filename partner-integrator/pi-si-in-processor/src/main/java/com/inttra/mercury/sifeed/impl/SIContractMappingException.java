package com.inttra.mercury.sifeed.impl;

/**
 * Exception for mapping errors
 */
public class SIContractMappingException extends IllegalArgumentException {
    public SIContractMappingException() {
        super();
    }
    public SIContractMappingException(String message) {
        super(message);
    }
    public SIContractMappingException(String message, Throwable cause) {
        super(message, cause);
    }

    public SIContractMappingException(Throwable cause) {
        super(cause);
    }
}
