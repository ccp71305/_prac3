package com.inttra.mercury.booking.outbound.services;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailReferences {
    private String shipmentID;
    private String shipperReferenceNumber;
    private String freightForwarderRefNumber;
}
