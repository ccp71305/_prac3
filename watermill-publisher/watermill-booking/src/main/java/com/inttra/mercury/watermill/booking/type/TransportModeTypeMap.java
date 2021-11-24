package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;

public enum TransportModeTypeMap {
    MARITIME_TRANSPORT(TransportModeType.MaritimeTransport, com.e2open.watermill.proto.logistics.TransportMode.TRANSPORT_MODE_TYPE_MARITIME_TRANSPORT),
    RAIL_TRANSPORT(TransportModeType.RailTransport, com.e2open.watermill.proto.logistics.TransportMode.TRANSPORT_MODE_TYPE_RAIL_TRANSPORT),
    ROAD_TRANSPORT(TransportModeType.RoadTransport, com.e2open.watermill.proto.logistics.TransportMode.TRANSPORT_MODE_TYPE_ROAD_TRANSPORT),
    @Deprecated
    INLAND_WATER_TRANSPORT_1(TransportModeType.InlandWaterTransport, com.e2open.watermill.proto.logistics.TransportMode.TRANSPORT_MODE_TYPE_INLAND_WATER_TRANSPORT),
    INLAND_WATER_TRANSPORT(TransportModeType.InLandWaterTransport, com.e2open.watermill.proto.logistics.TransportMode.TRANSPORT_MODE_TYPE_INLAND_WATER_TRANSPORT),
    RAIL_WATER_TRANSPORT(TransportModeType.Rail_WaterTransport, com.e2open.watermill.proto.logistics.TransportMode.TRANSPORT_MODE_TYPE_RAIL_WATER_TRANSPORT),
    RAIL_ROAD_TRANSPORT(TransportModeType.Rail_RoadTransport, com.e2open.watermill.proto.logistics.TransportMode.TRANSPORT_MODE_TYPE_RAIL_ROAD_TRANSPORT),
    ROAD_WATER_TRANSPORT(TransportModeType.Road_WaterTransport, com.e2open.watermill.proto.logistics.TransportMode.TRANSPORT_MODE_TYPE_ROAD_WATER_TRANSPORT),
    DEFAULT(null, com.e2open.watermill.proto.logistics.TransportMode.TRANSPORT_MODE_TYPE_UNSPECIFIED);


    private final TransportModeType value;
    private final com.e2open.watermill.proto.logistics.TransportMode protobufValue;

    TransportModeTypeMap(TransportModeType value, com.e2open.watermill.proto.logistics.TransportMode protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.TransportMode resolve(TransportModeType transportModeType) {
        TransportModeTypeMap[] values = TransportModeTypeMap.values();
        for (TransportModeTypeMap val : values) {
            if (val.value == transportModeType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

