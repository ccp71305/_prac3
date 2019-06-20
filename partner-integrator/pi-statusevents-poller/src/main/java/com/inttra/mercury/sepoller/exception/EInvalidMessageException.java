package com.inttra.mercury.sepoller.exception;

import com.inttra.mercury.common.exception.EException;

/**
 * @author sja002
 */
public class EInvalidMessageException extends EException {
    private static final long serialVersionUID = -5911794121260090671L;
    private static final String DEFAULT_MESSAGE = "The message is invalid or message generation failed";
    private String message;

    public EInvalidMessageException() {
        super();
        message = DEFAULT_MESSAGE;
    }

    public EInvalidMessageException(final String message) {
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
