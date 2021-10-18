package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;

public enum ServiceTypeMap {
    FCL_FCL(ServiceType.FCLFCL, com.e2open.watermill.proto.logistics.ServiceType.SERVICE_TYPE_FCL_FCL),
    FCL_LCL(ServiceType.FCLLCL, com.e2open.watermill.proto.logistics.ServiceType.SERVICE_TYPE_FCL_LCL),
    LCL(ServiceType.LCL, com.e2open.watermill.proto.logistics.ServiceType.SERVICE_TYPE_LCL),
    FCL(ServiceType.FCL, com.e2open.watermill.proto.logistics.ServiceType.SERVICE_TYPE_FCL),
    DEFAULT(null, com.e2open.watermill.proto.logistics.ServiceType.SERVICE_TYPE_UNSPECIFIED);

    private final ServiceType value;
    private final com.e2open.watermill.proto.logistics.ServiceType protobufValue;

    ServiceTypeMap(ServiceType value, com.e2open.watermill.proto.logistics.ServiceType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.ServiceType resolve(ServiceType serviceType) {
        ServiceTypeMap[] values = ServiceTypeMap.values();
        for (ServiceTypeMap val : values) {
            if (val.value == serviceType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

