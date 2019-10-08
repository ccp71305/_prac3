package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;

/**
 *
 */
public enum ContractEnum {


    RequestAmend(BookingRequestContract.class),
    Cancel(CancelMessage.class),
    ConfirmPending(ConfirmPendingMessage.class),
    DeclineReplace(DeclineReplaceMessage.class),
    SORequestAmend(SOBookingRequestContract.class),
    SOCancel(SOCancelContract.class),
    @Deprecated
    Decline(DeclineMessage.class);

    private Class contractType;

    private ContractEnum(Class clazz) {
        this.contractType = clazz;
    }

    public static ContractEnum valueOf(Class clazz) {
        for (ContractEnum c : ContractEnum.values()) {
            if (c.contractType.isAssignableFrom(clazz)) {
                return c;
            }
        }
        throw new IllegalArgumentException("No Contract Enum found for class: " + clazz.getName());
    }

    public Class getContractType() {
        return contractType;
    }
}
