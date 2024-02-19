package com.inttra.mercury.subscriptions.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum ModuleType {
    BillOfLading("bill-of-lading", true),
    Booking("booking", true),
    ContainerAllocationManagement("cfast", false),
    ContainerEvent("container-event", true),
    eInvoice("e-invoice", false),
    OceanSchedule("ocean-schedules", true),
    ShippingInstruction("shipping-instruction", true),
    Network("network", true),
    Pipeline("pipeline", false),
    Rates("rates", false),
    TxReport("tx-report", false),
    InternalSystems("internalSystems", true),
    WebBL("webBL", true);


    @Getter
    private String code;

    @Getter
    private boolean subscriptionsEnabled;

    private ModuleType(String code, boolean subscriptionsEnabled) {
        this.code = code;
        this.subscriptionsEnabled = subscriptionsEnabled;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ModuleType fromCode(@JsonProperty("moduleType") String code) {
        if (code == null) {
            throw new IllegalArgumentException("No code provided for ModuleType");
        }

        switch(code) {
            case "bill-of-lading":
                return BillOfLading;
            case "booking":
                return Booking;
            case "cfast":
                return ContainerAllocationManagement;
            case "container-event":
                return ContainerEvent;
            case "e-invoice":
                return eInvoice;
            case "ocean-schedules":
                return OceanSchedule;
            case "shipping-instruction":
                return ShippingInstruction;
            case "network":
                return Network;
            case "pipeline":
                return Pipeline;
            case "rates":
                return Rates;
            case "internalSystems":
                return InternalSystems;
            case "webBL":
                return WebBL;

            default:
                try {
                    return valueOf(code);
                } catch (IllegalArgumentException iae) {
                    throw new IllegalArgumentException("No Module found for code:" + code);
                }        
        }
    }

    public static List<ModuleType> getModulesWithSubscriptions() {
        return Arrays.stream(ModuleType.values())
                .filter(moduleType -> moduleType.isSubscriptionsEnabled())
                .collect(Collectors.toList());
    }
}
