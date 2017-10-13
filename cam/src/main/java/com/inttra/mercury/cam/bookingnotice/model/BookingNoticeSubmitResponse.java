package com.inttra.mercury.cam.bookingNotice.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BookingNoticeSubmitResponse {
    private String trackingId;
    private String message;
}
