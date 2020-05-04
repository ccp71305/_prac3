package com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types;

import com.inttra.mercury.shippinginstruction.util.MessageSupport;

import java.util.Locale;

public enum LocationType {
    BLReleaseOffice,
    PlaceOfPayment,
    GoodsOrigin,
    PlaceOfReceipt,
    PlaceOfDelivery,
    ProhibitedTransshipmentLocation,
    RequestedTransshipmentLocation,
    BookingOffice,
    LastNonUSPort,
    FirstUSPort,
    FirstForeignPortOfAcceptance,
    FinalPortForAMSDocumentation,
    PortOfLoad,
    PortOfDischarge,
    ContainerStuffingLocation;

    private static final MessageSupport descriptions = new MessageSupport("LocationType");

    public String getDescription() {
        return getDescription(Locale.getDefault());
    }

    public String getDescription(Locale locale) {
        return descriptions.getString(toString(), locale);
    }
}
