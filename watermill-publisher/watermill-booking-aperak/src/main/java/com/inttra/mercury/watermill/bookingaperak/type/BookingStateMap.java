package com.inttra.mercury.watermill.bookingaperak.type;

import com.inttra.mercury.booking.model.BookingState;

public enum BookingStateMap {
    REQUEST(BookingState.REQUEST, com.e2open.watermill.proto.logistics.BookingState.BOOKING_STATE_REQUEST),
    PENDING(BookingState.PENDING, com.e2open.watermill.proto.logistics.BookingState.BOOKING_STATE_PENDING),
    CONFIRM(BookingState.CONFIRM, com.e2open.watermill.proto.logistics.BookingState.BOOKING_STATE_CONFIRM),
    AMEND(BookingState.AMEND, com.e2open.watermill.proto.logistics.BookingState.BOOKING_STATE_AMEND),
    DECLINE(BookingState.DECLINE, com.e2open.watermill.proto.logistics.BookingState.BOOKING_STATE_DECLINE),
    CANCEL(BookingState.CANCEL, com.e2open.watermill.proto.logistics.BookingState.BOOKING_STATE_CANCEL),
    REPLACE(BookingState.REPLACE, com.e2open.watermill.proto.logistics.BookingState.BOOKING_STATE_REPLACE),
    DEFAULT(null, com.e2open.watermill.proto.logistics.BookingState.BOOKING_STATE_UNSPECIFIED);

    private final BookingState value;
    private final com.e2open.watermill.proto.logistics.BookingState protobufValue;

    BookingStateMap(BookingState value, com.e2open.watermill.proto.logistics.BookingState protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.BookingState resolve(BookingState value) {
        BookingStateMap[] values = BookingStateMap.values();
        for (BookingStateMap val : values) {
            if (val.value == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

