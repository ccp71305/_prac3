package com.inttra.mercury.txtracking.exception;

public class TxTrackingException extends RuntimeException {
    public TxTrackingException(Exception ex) {
        super(ex);
    }
}
