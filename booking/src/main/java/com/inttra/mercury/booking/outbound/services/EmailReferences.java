package com.inttra.mercury.booking.outbound.services;

import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
public class EmailReferences {
    private String shipmentID;
    private String shipperReferenceNumber;
    private String freightForwarderRefNumber;
}
