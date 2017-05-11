package com.inttra.mercury.exception.model;

/**
 * rest contract object for exception responses
 *
 */
public class ExceptionResponseRTO {

    private final String uuid;
    private final String errorCode;
    private final String errorMessage;

    public ExceptionResponseRTO(String uuid, String errorCode, String errorMessage) {
        this.uuid = uuid;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    public String getUuid() {
        return uuid;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

}
