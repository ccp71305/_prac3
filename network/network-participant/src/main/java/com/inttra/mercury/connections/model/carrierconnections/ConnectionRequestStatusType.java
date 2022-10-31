package com.inttra.mercury.connections.model.carrierconnections;

import lombok.Getter;

public enum ConnectionRequestStatusType {
    SUBMITTED("SUBMITTED", false, false, false),
    PENDING_APPROVAL("PENDING APPROVAL", false, true, false),
    APPROVED("APPROVED", false, false, false),
    DECLINED("DECLINED", true, true, true),
    PENDING_ADDITIONAL_INFO("PENDING ADDL INFO", true, true, true),
    PENDING_DECLINE("PENDING DECLINE", false, false, false),
    DE_MAPPED("DECLINED", false,false, true);

    private ConnectionRequestStatusType(String displayValue, boolean allowCustomerEdit, boolean allowCarrierEdit, boolean hasReasons) {
        this.displayValue = displayValue;
        this.allowCustomerEdit = allowCustomerEdit;
        this.allowCarrierEdit = allowCarrierEdit;
        this.hasReasons = hasReasons;
    }

    @Getter
    private String displayValue;

    @Getter
    private boolean allowCustomerEdit;

    @Getter
    private boolean allowCarrierEdit;

    @Getter
    private boolean hasReasons;
}
