package com.inttra.mercury.booking.model.INTTRACommon.Types;

import java.util.Locale;

import com.inttra.mercury.booking.util.MessageSupport;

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
    PlaceOfLoad,
    PlaceOfDischarge;
	
	private static final MessageSupport descriptions = new MessageSupport("LocationType");
	
	public String getDescription() {
		return getDescription(Locale.getDefault());
	}
	
	public String getDescription(Locale locale) {
		return descriptions.getString(toString(), locale);
	}
}
