package com.inttra.mercury.visibility.common.networkservices.exception;

public class NetworkServicesException extends RuntimeException {

    public NetworkServicesException(String message) {
        super(message);
    }

    public NetworkServicesException(String message, Throwable cause) {
        super(message, cause);
    }

    public NetworkServicesException(Throwable cause) {
        super(cause);
    }

}

