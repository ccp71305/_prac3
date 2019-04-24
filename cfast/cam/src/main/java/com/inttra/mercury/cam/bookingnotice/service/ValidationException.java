package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ValidationException extends RuntimeException {
    private String trackingId;
    private List<BookingNoticeError> errors;

    @Override
    public String getMessage() {
        return "Validation errors: " + errors.toString();
    }
}