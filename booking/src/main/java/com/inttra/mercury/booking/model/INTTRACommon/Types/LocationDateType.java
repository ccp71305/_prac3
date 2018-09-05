package com.inttra.mercury.booking.model.INTTRACommon.Types;

import com.inttra.mercury.booking.util.MessageSupport;

import java.util.Locale;

public enum LocationDateType {
    EarliestDepartureDate,
    LatestDeliveryDate,
    BLReleaseDate,
    EstimatedArrivalDate,
    AMSFilingDueDate,
    EstimatedDepartureDate,
    ClosingDate;

    private static final MessageSupport descriptions = new MessageSupport("LocationDateType");

    public String getDescription() {
        return getDescription(Locale.getDefault());
    }

    public String getDescription(Locale locale) {
        return descriptions.getString(toString(), locale);
    }
}
