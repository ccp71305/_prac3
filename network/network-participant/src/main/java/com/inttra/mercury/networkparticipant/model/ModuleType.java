package com.inttra.mercury.networkparticipant.model;

import lombok.Getter;

public enum ModuleType {

    // Todo: Change legacy code from description to service_code
    BillOfLading("bill-of-lading", "Bill Of Lading 1.0"),
    Booking("booking", "Booking 2.0"),
    ContainerAllocationManagement("cfast", "Idle Container Management"),
    ContainerEvent("container-event", ""),
    eInvoice("e-invoice","eInvoice"),
    OceanSchedule("ocean-schedules", "Ocean Schedules 3.0"),
    ShippingInstruction("shipping-instruction","Shipping Instruction"),
    Network("network", ""),
    Pipeline("pipeline", ""),
    Rates("rates", ""),
    Uploads("uploads", ""),
    AIS("ais", ""),
    IOT("iot", ""),
    VAS("vas", ""),
    Registration("registration", "Registration");

    @Getter
    private String code;

    @Getter
    private String legacyCode;

    private ModuleType(String code, String legacyCode) {
        this.code = code;
        this.legacyCode = legacyCode;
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
            case "network":
                return Network;
            case "pipeline":
                return Pipeline;
            case "rates":
                return Rates;
            case "uploads":
                return Uploads;
            case "ais":
                return AIS;
            case "iot":
                return IOT;
            case "vas":
                return VAS;
            default:
                try {
                    return valueOf(code);
                } catch (IllegalArgumentException iae) {
                    throw new IllegalArgumentException("No Module found for code:" + code);
                }
        }
    }


    public static ModuleType fromLegacyCode(String legacyCode) {
        if (legacyCode == null) {
            throw new IllegalArgumentException("No legacy code provided for ModuleType");
        }

        switch(legacyCode) {
            case "Bill Of Lading 1.0":
                return BillOfLading;
            case "Booking 2.0":
                return Booking;
            case "Idle Container Management":
                return ContainerAllocationManagement;
            case "eInvoice":
                return eInvoice;
            case "Ocean Schedules 3.0":
                return OceanSchedule;
            case "Shipping Instruction":
                return ShippingInstruction;
            case "Registration":
                return Registration;
            default:
                try {
                    return valueOf(legacyCode);
                } catch (IllegalArgumentException iae) {
                    throw new IllegalArgumentException("No Module found for legacy code:" + legacyCode);
                }
        }
    }
}
