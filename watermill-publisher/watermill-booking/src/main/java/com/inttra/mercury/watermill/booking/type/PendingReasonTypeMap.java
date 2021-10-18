package com.inttra.mercury.watermill.booking.type;


import com.e2open.watermill.proto.logistics.PendingReasonType;
import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;

public enum PendingReasonTypeMap {
    EQUIPMENT_AVAILABILITY_VERIFICATION(BCPendingReasonType.EquipmentAvailabilityVerification, com.e2open.watermill.proto.logistics.PendingReasonType.BC_PENDING_REASON_TYPE_EQUIPMENT_AVAILABILITY_VERIFICATION),
    HAZARDOUS_COMMODITY_VERIFICATION(BCPendingReasonType.HazardousCommodityVerification, PendingReasonType.BC_PENDING_REASON_TYPE_HAZARDOUS_COMMODITY_VERIFICATION),
    CHARGE_VERIFICATION(BCPendingReasonType.ChargeVerification, PendingReasonType.BC_PENDING_REASON_TYPE_CHARGE_VERIFICATION),
    SLOTS_AVAILABILITY_VERIFICATION(BCPendingReasonType.ChargeVerification, PendingReasonType.BC_PENDING_REASON_TYPE_SLOTS_AVAILABILITY_VERIFICATION),
    DEFAULT(BCPendingReasonType.ChargeVerification, PendingReasonType.BC_PENDING_REASON_TYPE_UNSPECIFIED);


    private final BCPendingReasonType value;
    private final com.e2open.watermill.proto.logistics.PendingReasonType protobufValue;

    PendingReasonTypeMap(BCPendingReasonType value, com.e2open.watermill.proto.logistics.PendingReasonType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.PendingReasonType resolve(BCPendingReasonType value) {
        PendingReasonTypeMap[] values = PendingReasonTypeMap.values();
        for (PendingReasonTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

