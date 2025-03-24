package com.inttra.mercury.bl.service.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Optional;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingDetail {
    @NotEmpty
    private String bookingId;
    @NotEmpty
    private String sequenceNumber;
    @NotNull
    private BookingContract payload;
    @NotNull
    private BookingState state;
    @NotEmpty
    private String channel;
    @NotEmpty
    private String inttraReferenceNumber;

    private String carrierScac;

    private boolean nonInttraBooking;

    private boolean coreBooking;
}
