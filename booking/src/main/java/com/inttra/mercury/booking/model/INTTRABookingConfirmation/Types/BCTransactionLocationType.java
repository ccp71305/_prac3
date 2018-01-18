package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Types;

import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;

public enum BCTransactionLocationType {
    LastNonUSPort(LocationType.LastNonUSPort),
    FirstUSPort(LocationType.FirstUSPort),
    FirstForeignPortOfAcceptance(LocationType.FirstForeignPortOfAcceptance),
    FinalPortForAMSDocumentation(LocationType.FinalPortForAMSDocumentation);

    private LocationType locationType;

    private BCTransactionLocationType(LocationType locationType){
        this.locationType = locationType;
    }

    public LocationType getLocationType(){
        return this.locationType;
    }
}
