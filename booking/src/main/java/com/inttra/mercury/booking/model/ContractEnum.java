package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;

/**
 *
 */
public enum ContractEnum {


    BookingAmend(BookingRequestContract.class),
    Cancel(CancelMessage.class),
    ConfirmPending(ConfirmPendingMessage.class),
    Decline(DeclineMessage.class);

    private Class clazz;

    private ContractEnum(Class clazz) {
        this.clazz = clazz;
    }

    public static ContractEnum valueOf(Class clazz) {
        for (ContractEnum c : ContractEnum.values()) {
            if (c.clazz == clazz) {
                return c;
            }
        }
        throw new IllegalArgumentException("No Contract Enum found for class: " + clazz);
    }
}
