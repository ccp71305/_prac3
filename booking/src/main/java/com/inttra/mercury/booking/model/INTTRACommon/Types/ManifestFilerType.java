package com.inttra.mercury.booking.model.INTTRACommon.Types;

public enum ManifestFilerType {    
    NotCarrier,
    // adding the below values back to restore build as downstream apps PI (pi-booking-processor) 
    // and Watermill have impact if below values are removed.
    // Vishal to create tech backlog stories so that impact if any could be properly assessed 
    // For TRIR-6054, during booking RAC flow, the acceptable value for complianceDetails from 
    // EDI and from Web is only 'NotCarrier'
    @Deprecated
    Carrier,
    @Deprecated
    Customer,
    @Deprecated
    Carrier_NVO
}
