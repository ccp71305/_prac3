package com.inttra.mercury.networkparticipant.model;

import lombok.Getter;

public enum ModuleType {

    BillOfLading("bill-of-lading"),
    Booking("booking"),
    ContainerAllocationManagement("cfast"),
    ContainerEvent("container-event"),
    eInvoice("e-invoice"),
    OceanSchedule("ocean-schedules"),
    ShippingInstruction("shipping-instruction");

    @Getter
    private String code;

    private ModuleType(String code) {
        this.code = code;
    }

    public static ModuleType fromCode(String code) {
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
            default:
                throw new IllegalArgumentException("No Module found for code:" + code);
        }
    }

}
