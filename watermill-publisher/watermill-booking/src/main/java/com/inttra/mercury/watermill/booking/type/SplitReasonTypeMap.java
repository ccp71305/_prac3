package com.inttra.mercury.watermill.booking.type;

import com.e2open.watermill.proto.logistics.SplitReasonType;
import com.inttra.mercury.booking.inbound.confirmation.types.SplitReason;

public enum SplitReasonTypeMap {
    DOCUMENTATION(SplitReason.Documentation, SplitReasonType.DOCUMENTATION),
    CONTAINERS_ROLLED(SplitReason.ContainersRolled, SplitReasonType.CONTAINERS_ROLLED),
    PER_CONTAINER_RELEASE(SplitReason.PerContainerRelease, SplitReasonType.PER_CONTAINER_RELEASE),
    DEFAULT(null, SplitReasonType.SPLIT_REASON_UNSPECIFIED);

    private final SplitReason value;
    private final com.e2open.watermill.proto.logistics.SplitReasonType protobufValue;

    SplitReasonTypeMap(SplitReason value, com.e2open.watermill.proto.logistics.SplitReasonType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.SplitReasonType resolve(SplitReason value) {
        SplitReasonTypeMap[] values = SplitReasonTypeMap.values();
        for (SplitReasonTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

