package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import lombok.Data;

import java.util.List;

@Data
public class ValidationException extends RuntimeException {
    private final String trackingId;
    private final List<BookingNoticeError> errors;

    @Override
    public String getMessage() {
        return "Validation errors: " + errors.toString();
    }
}