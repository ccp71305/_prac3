package com.inttra.mercury.bkfeed.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingSupplementDetails {
    private String carrierReferenceNumber;
    private String shipmentId;
    private LocalDate vgmCutOffDate;
}
