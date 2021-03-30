package com.inttra.mercury.booking.model.Common.Artifacts;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class ValueAddedServiceOfferLog {
    private String logName;
    private String inttraRef;
    private String bookerId;
    private String bookerName;
    private String carrierId;
    private String carrierName;
    private String placeOfReceiptLocationName;
    private String placeOfReceiptCountryName;
    private String placeOfDeliveryLocationName;
    private String placeOfDeliveryCountryname;
    private List<String> vasSubmitted;
    private String currencyCode;
    private String amount;
    private String containerType;
    private String quantity;
    private String earliestDepartureDate;
    private String latestArrivalDate;
    private String vessel;
    private String voyage;
    private String uniqueId;
}
