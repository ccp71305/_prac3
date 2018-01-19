package com.inttra.mercury.booking.model.INTTRABookingRequest.Types;

import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;

public enum BRTransactionLocationType {
    BLReleaseOffice(LocationType.BLReleaseOffice),
    PlaceOfPayment(LocationType.PlaceOfPayment),
    GoodsOrigin(LocationType.GoodsOrigin),
    PlaceOfReceipt(LocationType.PlaceOfReceipt),
    PlaceOfDelivery(LocationType.PlaceOfDelivery),
    ProhibitedTransshipmentLocation(LocationType.ProhibitedTransshipmentLocation),
    RequestedTransshipmentLocation(LocationType.RequestedTransshipmentLocation),
    BookingOffice(LocationType.BookingOffice);


    private LocationType locationType;

    private BRTransactionLocationType(LocationType locationType){
        this.locationType = locationType;
    }

    public LocationType getLocationType(){
        return this.locationType;
    }
}
