package com.inttra.mercury.webbl.exceptions;

public class BillOfLadingNotFound extends Exception {

    private static final long serialVersionUID = -2638374568314623370L;
    private static final String DEFAULT_ERR_MESSAGE = "Bill of Lading could not found from the system for the provide Bill of Lading number";

    public BillOfLadingNotFound() {
        super(DEFAULT_ERR_MESSAGE);
    }

    public BillOfLadingNotFound(String message) {
        super(message);
    }
}
