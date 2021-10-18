package com.inttra.mercury.watermill.booking.type;

import com.e2open.watermill.proto.logistics.BCHdrLocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;

public enum LocationTypeMap {
    LAST_NON_US_PORT(LocationType.LastNonUSPort, BCHdrLocationType.BC_LOCATION_TYPE_LAST_NON_US_PORT),
    FIRST_US_PORT(LocationType.FirstUSPort, BCHdrLocationType.BC_LOCATION_TYPE_FIRST_US_PORT),
    FIRST_FOREIGN_PORT_OF_ACCEPTANCE(LocationType.FirstForeignPortOfAcceptance, BCHdrLocationType.BC_LOCATION_TYPE_FIRST_FOREIGN_PORT_OF_ACCEPTANCE),
    FINAL_PORT_FOR_AMS_DOCUMENTATION(LocationType.FinalPortForAMSDocumentation, BCHdrLocationType.BC_LOCATION_TYPE_FINAL_PORT_FOR_AMS_DOCUMENTATION),
    DEFAULT(null, BCHdrLocationType.BC_LOCATION_TYPE_UNSPECIFIED);

    private final LocationType value;
    private final BCHdrLocationType protobufValue;

    LocationTypeMap(LocationType value, BCHdrLocationType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static BCHdrLocationType resolve(LocationType locationType) {
        LocationTypeMap[] values = LocationTypeMap.values();
        for (LocationTypeMap val : values) {
            if (val.value == locationType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

