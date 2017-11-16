package com.inttra.mercury.cam.bookingnotice.service;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
class BookingNoticeIdentifiers {
    private String ffReferenceNumber;
    private String inttraReferenceNumber;
}
