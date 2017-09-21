package com.inttra.mercury.exception.model;

import java.util.Set;

/**
 * rest contract object for exception responses
 *
 */
public class ExceptionResponseRTO {

    private final String uuid;
    private final String errorCode;
    private final Set<String> errorMessages;

    public ExceptionResponseRTO(String uuid, String errorCode, Set<String> errorMessage) {
        this.uuid = uuid;
        this.errorCode = errorCode;
        this.errorMessages = errorMessage;
    }

    public String getUuid() {
        return uuid;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public Set<String> getErrorMessages() {
        return errorMessages;
    }

}
