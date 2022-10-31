package com.inttra.mercury.connections.model.carrierconnections;

import lombok.Getter;

import java.util.Collections;
import java.util.List;

import static com.inttra.mercury.connections.service.Utils.STATUSES_ALLOWED_FOR_APPROVAL;
import static com.inttra.mercury.connections.service.Utils.STATUSES_ALLOWED_FOR_DECLINE;
import static com.inttra.mercury.connections.service.Utils.STATUSES_ALLOWED_FOR_DE_MAP;
import static com.inttra.mercury.connections.service.Utils.STATUSES_ALLOWED_FOR_PENDING_ADD_INFO;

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

    public static List<ConnectionRequestStatusType> getAllowedTransitionStatusesFor(ConnectionRequestStatusType statusType) {
        switch (statusType) {
            case APPROVED:
                return STATUSES_ALLOWED_FOR_APPROVAL;

            case DECLINED:
                return STATUSES_ALLOWED_FOR_DECLINE;

            case PENDING_ADDITIONAL_INFO:
                return STATUSES_ALLOWED_FOR_PENDING_ADD_INFO;

            case DE_MAPPED:
                return STATUSES_ALLOWED_FOR_DE_MAP;

            default:
                return Collections.emptyList();
        }
    }
}
