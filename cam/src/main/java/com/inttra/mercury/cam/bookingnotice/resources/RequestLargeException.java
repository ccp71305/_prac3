package com.inttra.mercury.cam.bookingnotice.resources;

class RequestLargeException extends RuntimeException {
    RequestLargeException(String errorDesc) {
        super(errorDesc);
    }
}
