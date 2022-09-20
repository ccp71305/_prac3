package com.inttra.mercury.visibility.common.networkservices.exception;

import javax.ws.rs.WebApplicationException;

public class NetworkServicesException extends WebApplicationException {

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

