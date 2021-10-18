package com.inttra.mercury.watermill.booking.type;


import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;

public enum BookingResponseTypeMap {
    ACCEPTED(BookingResponseType.Accepted, com.e2open.watermill.proto.logistics.BookingResponseType.ACCEPTED),
    CONDITIONALLY_ACCEPTED(BookingResponseType.ConditionallyAccepted, com.e2open.watermill.proto.logistics.BookingResponseType.CONDITIONALLY_ACCEPTED),
    PENDING(BookingResponseType.Pending, com.e2open.watermill.proto.logistics.BookingResponseType.PENDING),
    DEFAULT(null, com.e2open.watermill.proto.logistics.BookingResponseType.BOOKING_RESPONSE_TYPE_UNSPECIFIED);

    private final BookingResponseType value;
    private final com.e2open.watermill.proto.logistics.BookingResponseType protobufValue;

    BookingResponseTypeMap(BookingResponseType value, com.e2open.watermill.proto.logistics.BookingResponseType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.BookingResponseType resolve(BookingResponseType value) {
        BookingResponseTypeMap[] values = BookingResponseTypeMap.values();
        for (BookingResponseTypeMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

