package com.inttra.mercury.bkfeed.transform.mapping;

import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.common.schema.visibility.core.v1.LocationTypeValues;

import java.util.HashMap;


public class LocationTypeMapper {

    private HashMap<LocationTypeValues, LocationType> locationTypeHashMap;

    private static LocationTypeMapper instance;

    private LocationTypeMapper(){
        locationTypeHashMap = getLocationTypeHashMap();
    }

    public static LocationTypeMapper getInstance() {
        if(instance == null) {
            instance = new LocationTypeMapper();
        }
        return instance;
    }

    private HashMap<LocationTypeValues, LocationType> getLocationTypeHashMap() {
        HashMap<LocationTypeValues, LocationType> locTypeHasMap = new HashMap<>();
        locTypeHasMap.put(LocationTypeValues.BL_RELEASE_OFFICE, LocationType.BLReleaseOffice);
        locTypeHasMap.put(LocationTypeValues.PLACE_OF_PAYMENT, LocationType.PlaceOfPayment);
        locTypeHasMap.put(LocationTypeValues.GOODS_ORIGIN, LocationType.GoodsOrigin);
        locTypeHasMap.put(LocationTypeValues.BOOKING_OFFICE, LocationType.BookingOffice);
        locTypeHasMap.put(LocationTypeValues.PLACE_OF_DELIVERY, LocationType.PlaceOfDelivery);
        locTypeHasMap.put(LocationTypeValues.PLACE_OF_RECEIPT, LocationType.PlaceOfReceipt);
        locTypeHasMap.put(LocationTypeValues.PROHIBITED_TRANSSHIPMENT_LOCATION, LocationType.ProhibitedTransshipmentLocation);
        locTypeHasMap.put(LocationTypeValues.REQUESTED_TRANSSHIPMENT_LOCATION, LocationType.RequestedTransshipmentLocation);
        locTypeHasMap.put(LocationTypeValues.FINAL_PORT_FOR_AMS_DOCUMENTATION, LocationType.FinalPortForAMSDocumentation);
        locTypeHasMap.put(LocationTypeValues.FIRST_FOREIGN_PORT_OF_ACCEPTANCE, LocationType.FirstForeignPortOfAcceptance);
        locTypeHasMap.put(LocationTypeValues.FIRST_US_PORT, LocationType.FirstUSPort);
        locTypeHasMap.put(LocationTypeValues.LAST_NON_US_PORT, LocationType.LastNonUSPort);
        locTypeHasMap.put(LocationTypeValues.PORT_OF_DISCHARGE, LocationType.PlaceOfDischarge);
        locTypeHasMap.put(LocationTypeValues.PORT_OF_LOAD, LocationType.PlaceOfLoad);

        // TODO: needs correction for the below LocationTypes.
        locTypeHasMap.put(LocationTypeValues.CONTAINER_STUFFING_LOCATION, null); // Not booking
        locTypeHasMap.put(LocationTypeValues.TRANSSHIPMENT_LOCATION, null); // Not booking
        locTypeHasMap.put(LocationTypeValues.COLLECT_CHARGE_LOCATION, null); //Not booking
        locTypeHasMap.put(LocationTypeValues.CONTAINER_EVENT_LOCATION, null); // Not booking
        locTypeHasMap.put(LocationTypeValues.PREPAID_CHARGE_LOCATION, null); //Not booking

        return locTypeHasMap;
    }

    public LocationType getLocationType(LocationTypeValues locationType) {
        return locationTypeHashMap.getOrDefault(locationType, null);
    }
}
