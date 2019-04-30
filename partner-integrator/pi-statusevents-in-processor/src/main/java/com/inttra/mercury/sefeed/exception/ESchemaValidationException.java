package com.inttra.mercury.sefeed.exception;


import com.inttra.mercury.common.exception.EException;

/**
 * @author sja002
 */
public class ESchemaValidationException extends EException {
    private static final long serialVersionUID = -5911794121260090671L;
    private static final String DEFAULT_MESSAGE = "The message is invalid or message generation failed";
    private String message;

    public ESchemaValidationException() {
        super();
        message = DEFAULT_MESSAGE;
    }

    public ESchemaValidationException(final String message) {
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
