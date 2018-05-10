package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;

/**
 *
 */
public enum ContractEnum {


    RequestAmend(BookingRequestContract.class.getName()),
    Cancel(CancelMessage.class.getName()),
    ConfirmPending(ConfirmPendingMessage.class.getName()),
    Decline(DeclineMessage.class.getName());

    private String className;

    private ContractEnum(String className) {
        this.className = className;
    }

    public static ContractEnum valueOf(Class clazz) {
        for (ContractEnum c : ContractEnum.values()) {
            if (c.className == clazz.getName()) {
                return c;
            }
        }
        throw new IllegalArgumentException("No Contract Enum found for class: " + clazz.getName());
    }
}
