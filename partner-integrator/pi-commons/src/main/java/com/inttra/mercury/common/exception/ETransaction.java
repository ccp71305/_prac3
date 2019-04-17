package com.inttra.mercury.common.exception;

public class ETransaction extends RuntimeException {
    /**
     *
     */
    private static final long serialVersionUID = 1418590590605772685L;

    public ETransaction(String message) {
        super(message);
    }

    public ETransaction(String s, Throwable t) {
        super(s, t);
    }

}
