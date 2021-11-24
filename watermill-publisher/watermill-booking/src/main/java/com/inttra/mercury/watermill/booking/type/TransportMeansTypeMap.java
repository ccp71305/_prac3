package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportMeansType;

public enum TransportMeansTypeMap {
    CONTAINER_SHIP(TransportMeansType.ContainerShip, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_CONTAINER_SHIP),
    BULK_CARRIER(TransportMeansType.BulkCarrier, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_BULK_CARRIER),
    OCEAN_VESSEL(TransportMeansType.OceanVessel, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_OCEAN_VESSEL),
    FEEDER_VESSEL(TransportMeansType.FeederVessel, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_FEEDER_VESSEL),
    SHIP(TransportMeansType.Ship, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_SHIP),
    RAIL(TransportMeansType.Rail, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_RAIL),
    ROAD(TransportMeansType.Road, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_ROAD),
    RAIL_OR_ROAD(TransportMeansType.RailOrRoad, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_RAIL_OR_ROAD),
    BARGE(TransportMeansType.Barge, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_BARGE),
    TRUCK(TransportMeansType.Truck, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_TRUCK),
    OTHER(TransportMeansType.Other, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_OTHER),
    NOT_SPECIFIED(TransportMeansType.NotSpecified, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_NOT_SPECIFIED),
    DEFAULT(null, com.e2open.watermill.proto.logistics.TransportMeansType.TRANSPORT_MEANS_TYPE_UNSPECIFIED);


    private final TransportMeansType value;
    private final com.e2open.watermill.proto.logistics.TransportMeansType protobufValue;

    TransportMeansTypeMap(TransportMeansType value, com.e2open.watermill.proto.logistics.TransportMeansType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.TransportMeansType resolve(TransportMeansType transportMeansType) {
        TransportMeansTypeMap[] values = TransportMeansTypeMap.values();
        for (TransportMeansTypeMap val : values) {
            if (val.value == transportMeansType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

