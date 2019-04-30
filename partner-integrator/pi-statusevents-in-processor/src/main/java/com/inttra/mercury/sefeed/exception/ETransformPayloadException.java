package com.inttra.mercury.sefeed.exception;


import com.inttra.mercury.common.exception.EException;

public class ETransformPayloadException extends EException {
    private static final long serialVersionUID = 4632650347391151060L;
    private static final String DEFAULT_MESSAGE = "The message is invalid or message generation failed";
    private String message;

    public ETransformPayloadException() {
        super();
        message = DEFAULT_MESSAGE;
    }

    public ETransformPayloadException(final String message) {
        super();
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(final String strMessage) {
        this.message = strMessage;
    }
}