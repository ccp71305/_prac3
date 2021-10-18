package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;

public enum MoveTypeMap {
    DOOR_TO_DOOR(MoveType.DoorToDoor, com.e2open.watermill.proto.logistics.MoveType.MOVE_TYPE_DOOR_TO_DOOR),
    DOOR_TO_PORT(MoveType.DoorToPort, com.e2open.watermill.proto.logistics.MoveType.MOVE_TYPE_DOOR_TO_PORT),
    PORT_TO_PORT(MoveType.PortToPort, com.e2open.watermill.proto.logistics.MoveType.MOVE_TYPE_PORT_TO_PORT),
    PORT_TO_DOOR(MoveType.PortToDoor, com.e2open.watermill.proto.logistics.MoveType.MOVE_TYPE_PORT_TO_DOOR),
    DEFAULT(null, com.e2open.watermill.proto.logistics.MoveType.MOVE_TYPE_UNSPECIFIED);

    private final MoveType value;
    private final com.e2open.watermill.proto.logistics.MoveType protobufValue;

    MoveTypeMap(MoveType value, com.e2open.watermill.proto.logistics.MoveType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.MoveType resolve(MoveType moveType) {
        MoveTypeMap[] values = MoveTypeMap.values();
        for (MoveTypeMap val : values) {
            if (val.value == moveType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

