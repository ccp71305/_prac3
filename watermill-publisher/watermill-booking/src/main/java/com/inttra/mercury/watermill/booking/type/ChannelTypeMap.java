package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.Channel;

public enum ChannelTypeMap {
    WEB(Channel.WEB, com.e2open.watermill.proto.logistics.Channel.CHANNEL_WEB),
    API(Channel.API, com.e2open.watermill.proto.logistics.Channel.CHANNEL_API),
    EDI(Channel.EDI, com.e2open.watermill.proto.logistics.Channel.CHANNEL_EDI),
    DESKTOP(Channel.DESKTOP, com.e2open.watermill.proto.logistics.Channel.CHANNEL_DESKTOP),
    DEFAULT(null, com.e2open.watermill.proto.logistics.Channel.CHANNEL_UNSPECIFIED);

    private final Channel value;
    private final com.e2open.watermill.proto.logistics.Channel protobufValue;

    ChannelTypeMap(Channel value, com.e2open.watermill.proto.logistics.Channel protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.Channel resolve(Channel value) {
        ChannelTypeMap[] values = ChannelTypeMap.values();
        for (ChannelTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

