package com.inttra.mercury.bl.service.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingDetail {
    private String bookingId;
    private String sequenceNumber;
    private BookingContract payload;
    private String state;
    private String channel;
    private String inttraReferenceNumber;
    private String carrierScac;
    private boolean nonInttraBooking;
    private boolean coreBooking;
}
