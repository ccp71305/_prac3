package com.inttra.mercury.visibility.processor.inbound;

public class InboundProcessException extends RuntimeException {
    public InboundProcessException() {
        super();
    }

    public InboundProcessException(String message) {
        super(message);
    }

    public InboundProcessException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public InboundProcessException(Throwable throwable) {
        super(throwable);
    }
}
