package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;

public enum HaulageDateTypeMap {
    EMPTY_POSITIONING_DATE(HaulageDateType.EmptyPositioningDate, com.e2open.watermill.proto.logistics.HaulageDateType.EMPTY_POSITIONING_DATE),
    FULL_PICKUP_DATETIME(HaulageDateType.FullPickUpDateTime, com.e2open.watermill.proto.logistics.HaulageDateType.FULL_PICKUP_DATETIME),
    ESTIMATED_DOOR_DELIVERY_DATE(HaulageDateType.EstimatedDoorDeliveryDate, com.e2open.watermill.proto.logistics.HaulageDateType.ESTIMATED_DOOR_DELIVERY_DATE),
    EARLIEST_DROP_OFF_DATE(HaulageDateType.EarliestDropOffDate, com.e2open.watermill.proto.logistics.HaulageDateType.EARLIEST_DROP_OFF_DATE),
    CLOSING_DATE(HaulageDateType.ClosingDate, com.e2open.watermill.proto.logistics.HaulageDateType.CLOSING_DATE),
    EMPTY_PICKUP_DATE(HaulageDateType.EmptyPickupDate, com.e2open.watermill.proto.logistics.HaulageDateType.EMPTY_PICKUP_DATE),
    STOPOFF_POSITIONING_DATE(HaulageDateType.StopOffPositioningDate, com.e2open.watermill.proto.logistics.HaulageDateType.STOPOFF_POSITIONING_DATE),
    DEFAULT(null, com.e2open.watermill.proto.logistics.HaulageDateType.HAULAGE_DATE_TYPE_UNSPECIFIED);

    private final HaulageDateType value;
    private final com.e2open.watermill.proto.logistics.HaulageDateType protobufValue;

    HaulageDateTypeMap(HaulageDateType value, com.e2open.watermill.proto.logistics.HaulageDateType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.HaulageDateType resolve(HaulageDateType haulageDateType) {
        HaulageDateTypeMap[] values = HaulageDateTypeMap.values();
        for (HaulageDateTypeMap val : values) {
            if (val.value == haulageDateType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

