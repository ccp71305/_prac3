package com.inttra.mercury.webbl.exceptions;

public class CarrierNotFound extends  Exception {

    private static final long serialVersionUID = -2638374568314623370L;
    private static final String DEFAULT_ERR_MESSAGE = "Could not extract the Carrier Details from PDF file name";
    public CarrierNotFound() {
        super(DEFAULT_ERR_MESSAGE);
    }

    public CarrierNotFound(String message) {
        super(message);
    }
}
