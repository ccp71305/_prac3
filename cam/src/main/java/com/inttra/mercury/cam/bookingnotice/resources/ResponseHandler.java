package com.inttra.mercury.cam.bookingnotice.resources;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeResponse;
import com.inttra.mercury.cam.bookingnotice.service.ValidationException;

import java.util.List;
import java.util.UUID;

@Singleton
public class ResponseHandler {

    private final String VALIDATION_ERROR_DETAILED_MSG =
            "Validation Error. More information in " +
                    "http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm";

    protected BookingNoticeResponse createResponse(String trackingId, String message, List<BookingNoticeError> errors) {
        return new BookingNoticeResponse(trackingId, message, errors);
    }

    protected BookingNoticeResponse createResponse(String trackingId, String message) {
        return createResponse(trackingId, message, null);
    }

    public BookingNoticeResponse createSuccessResponse(String trackingId) {
        return createResponse(trackingId, "Request Validated and Accepted.");
    }

    public BookingNoticeResponse createValidationErrorResponse(ValidationException validationException) {
        return createResponse(validationException.getTrackingId(), VALIDATION_ERROR_DETAILED_MSG, validationException.getErrors());
    }

    public BookingNoticeResponse createRequestEntityLargeErrorResponse() {
        return createResponse(UUID.randomUUID().toString(), "Request Entity Large");
    }

}
