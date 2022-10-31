package com.inttra.mercury.connections.model.carrierconnections;

import lombok.Getter;

public enum ConnectionRequestStatusType {
    SUBMITTED("SUBMITTED", false, false),
    PENDING_APPROVAL("PENDING APPROVAL", false, true),
    APPROVED("APPROVED", false, false),
    DECLINED("DECLINED", true, true),
    PENDING_ADDITIONAL_INFO("PENDING ADDL INFO", true, true),
    PENDING_DECLINE("PENDING DECLINE", false, false),
    DE_MAPPED("DECLINED", false,false);

    private ConnectionRequestStatusType(String displayValue, boolean allowCustomerEdit, boolean allowCarrierEdit) {
        this.displayValue = displayValue;
        this.allowCustomerEdit = allowCustomerEdit;
        this.allowCarrierEdit = allowCarrierEdit;
    }

    @Getter
    private String displayValue;

    @Getter
    private boolean allowCustomerEdit;

    @Getter
    private boolean allowCarrierEdit;
}
