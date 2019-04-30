package com.inttra.mercury.sefeed.exception;

import com.inttra.mercury.common.exception.EException;

/**
 * Exception class for FTP upload errors
 *
 * @author srh002
 */
public class EFTPUploadException extends EException {
    /**
     *
     */
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MESSAGE = "The message upload to partner FTP failed";
    private String message;

    public EFTPUploadException() {
        super();
        message = DEFAULT_MESSAGE;
    }

    public EFTPUploadException(final String message) {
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
