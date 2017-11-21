package com.inttra.mercury.cam.bookingnotice.service;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
@Getter
@EqualsAndHashCode(of = {"ffReferenceNumber", "inttraReferenceNumber"})
class BookingNoticeIdentifiers {
    private final String ffReferenceNumber;
    private final String inttraReferenceNumber;
}
