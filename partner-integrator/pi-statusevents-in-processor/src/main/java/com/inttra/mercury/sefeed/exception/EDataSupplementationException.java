package com.inttra.mercury.sefeed.exception;


import com.inttra.mercury.common.exception.EException;

/**
 * @author sja002
 */
public class EDataSupplementationException extends EException {
    private static final long serialVersionUID = 6428288677656988895L;
    private static final String DEFAULT_MESSAGE = "The message is invalid or message generation failed";
    private String message;

    public EDataSupplementationException() {
        super();
        message = DEFAULT_MESSAGE;
    }

    public EDataSupplementationException(final String message) {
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
