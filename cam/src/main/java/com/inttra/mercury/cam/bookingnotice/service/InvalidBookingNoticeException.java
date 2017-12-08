package com.inttra.mercury.cam.bookingnotice.service;

public class InvalidBookingNoticeException extends RuntimeException {
    public InvalidBookingNoticeException(String message) {
        super(message);
    }
}
