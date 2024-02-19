package com.inttra.mercury.webbl.exceptions;

public class BLNumberNotFound  extends  Exception {

    private static final long serialVersionUID = -2638374568314623370L;
    private static final String DEFAULT_ERR_MESSAGE = "Could not extract the Bill of Lading number from PDF file name";
    public BLNumberNotFound() {
        super(DEFAULT_ERR_MESSAGE);
    }

    public BLNumberNotFound(String message) {
        super(message);
    }
}
