package com.inttra.mercury.oceanschedules.process.commons.networkservices;

/**
 * Generic network services exception
 */
public class NetworkServicesException extends RuntimeException {

    public NetworkServicesException() {
        super();
    }

    public NetworkServicesException(String message) {
        super(message);
    }

    public NetworkServicesException(String message, Throwable cause) {
        super(message, cause);
    }

    public NetworkServicesException(Throwable cause) {
        super(cause);
    }

    protected NetworkServicesException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
