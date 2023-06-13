package com.inttra.mercury.watermill.bookingaperak.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PaymentTermType;

public enum PaymentTermTypeMap {
    PREPAID(PaymentTermType.Prepaid, com.e2open.watermill.proto.logistics.PaymentTermType.PAYMENT_TERM_TYPE_PREPAID),
    COLLECT(PaymentTermType.Collect, com.e2open.watermill.proto.logistics.PaymentTermType.PAYMENT_TERM_TYPE_COLLECT),
    PAYABLEELSEWHERE(PaymentTermType.PayableElsewhere, com.e2open.watermill.proto.logistics.PaymentTermType.PAYMENT_TERM_TYPE_PAYABLE_ELSE_WHERE),
    THIRDPARTYTOPAY(PaymentTermType.ThirdPartyToPay, com.e2open.watermill.proto.logistics.PaymentTermType.PAYMENT_TERM_TYPE_THIRD_PARTY_TO_PAY),

    DEFAULT(null, com.e2open.watermill.proto.logistics.PaymentTermType.PAYMENT_TERM_TYPE_UNSPECIFIED);

    private final PaymentTermType contractValue;
    private final com.e2open.watermill.proto.logistics.PaymentTermType protobufValue;

    PaymentTermTypeMap(PaymentTermType contractValue, com.e2open.watermill.proto.logistics.PaymentTermType protobufValue) {
        this.contractValue = contractValue;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.PaymentTermType resolve(PaymentTermType value) {
        PaymentTermTypeMap[] values = PaymentTermTypeMap.values();
        for (PaymentTermTypeMap val : values) {
            if (val.contractValue == value)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

