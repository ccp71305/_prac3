package com.inttra.mercury.cam.bookingnotice.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingNoticeError {
    private String freightForwarderReference;
    private String message;
}


