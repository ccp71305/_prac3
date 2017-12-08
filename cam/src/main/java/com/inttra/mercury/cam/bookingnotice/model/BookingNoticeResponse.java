package com.inttra.mercury.cam.bookingnotice.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingNoticeResponse {
    private String trackingId;
    private String message;
    private List<BookingNoticeError> errors;
}
