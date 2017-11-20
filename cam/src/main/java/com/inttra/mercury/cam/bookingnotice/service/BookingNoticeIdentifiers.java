package com.inttra.mercury.cam.bookingnotice.service;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
class BookingNoticeIdentifiers {
    private String ffReferenceNumber;
    private String inttraReferenceNumber;

    @Override
    public boolean equals(Object obj) {
        BookingNoticeIdentifiers bni = (BookingNoticeIdentifiers) obj;
        return ((bni.ffReferenceNumber != null && bni.ffReferenceNumber.equals(ffReferenceNumber)) ||
                (bni.inttraReferenceNumber != null && bni.inttraReferenceNumber.equals(inttraReferenceNumber)));
    }

    @Override
    public int hashCode() {
        //TODO: This is just a temp solution; can't think of a way to write with the above equals
        return 1;
    }
}
