package com.inttra.mercury.connections.model.carrierconnections;

import lombok.Getter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static com.inttra.mercury.connections.service.Utils.STATUSES_ALLOWED_FOR_APPROVAL;
import static com.inttra.mercury.connections.service.Utils.STATUSES_ALLOWED_FOR_DECLINE;
import static com.inttra.mercury.connections.service.Utils.STATUSES_ALLOWED_FOR_DE_MAP;
import static com.inttra.mercury.connections.service.Utils.STATUSES_ALLOWED_FOR_PENDING_ADD_INFO;

public enum ConnectionRequestStatusType {
    SUBMITTED("SUBMITTED", false, false, false, 0),
    PENDING_APPROVAL("PENDING APPROVAL", true, true, false, 3),
    APPROVED("APPROVED", false, false, false, 1),
    DECLINED("DECLINED", true, true, true, 2),
    PENDING_ADDITIONAL_INFO("PENDING ADDL INFO", true, true, true, 5),
    PENDING_DECLINE("PENDING DECLINE", false, false, false, 4),
    DE_MAPPED("DECLINED (DEMAPPED)", false,false, true, -1);

    private ConnectionRequestStatusType(String displayValue, boolean allowCustomerEdit, boolean allowCarrierEdit, boolean hasReasons, int legacyId) {
        this.displayValue = displayValue;
        this.allowCustomerEdit = allowCustomerEdit;
        this.allowCarrierEdit = allowCarrierEdit;
        this.hasReasons = hasReasons;
        this.legacyId = legacyId;
    }

    @Getter
    private String displayValue;

    @Getter
    private boolean allowCustomerEdit;

    @Getter
    private boolean allowCarrierEdit;

    @Getter
    private boolean hasReasons;

    @Getter
    private int legacyId;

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

    public static Stream<ConnectionRequestStatusType> stream() {
        return Stream.of(ConnectionRequestStatusType.values());
    }
}
