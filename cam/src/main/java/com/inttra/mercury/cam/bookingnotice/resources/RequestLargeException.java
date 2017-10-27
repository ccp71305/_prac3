package com.inttra.mercury.cam.bookingnotice.resources;

public class RequestLargeException extends RuntimeException {
    public RequestLargeException(String errorDesc) {
        super(errorDesc);
    }
}
