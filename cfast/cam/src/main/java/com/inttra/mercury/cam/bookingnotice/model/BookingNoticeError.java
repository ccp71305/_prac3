package com.inttra.mercury.cam.bookingnotice.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingNoticeError {
    private String freightForwarderReference;
    private String message;
}


