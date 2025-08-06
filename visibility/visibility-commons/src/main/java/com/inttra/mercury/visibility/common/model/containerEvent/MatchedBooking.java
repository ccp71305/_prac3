package com.inttra.mercury.visibility.common.model.containerEvent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MatchedBooking {
    private String bookerEDIId;
    private String bookingNumber;
    private boolean nonInttraBooking;
    private Set<TransactionParty> bookingParties;
    private String shipmentId;
    private String freightForwarderReferenceNumber;
}
