package com.inttra.mercury.networkparticipant.model;

import lombok.Getter;

public enum ModuleType {

    // Todo: Change legacy code from description to service_code
    BillOfLading("bill-of-lading", "Bill Of Lading 1.0", "Bill Of Lading"),
    Booking("booking", "BOOKING", "Booking"),
    ContainerAllocationManagement("cfast", "Idle Container Management", ""),
    ContainerEvent("container-event", "TRACK", "Track and Trace"),
    eInvoice("e-invoice","EIPP_LINK", "Freight Invoice Payment"),
    OceanSchedule("ocean-schedules", "Ocean Schedules 3.0", "Ocean Schedules"),
    ShippingInstruction("shipping-instruction","Shipping Instruction", "Shipping Instructions"),
    Network("network", "", ""),
    Pipeline("pipeline", "", ""),
    Rates("rates", "", "Rates"),
    Uploads("uploads", "", ""),
    AIS("ais", "", ""),
    IOT("iot", "", ""),
    VAS("vas", "", ""),
    Registration("registration", "Registration", ""),
    WebBL("webBL", "WEBBL", "Web B/L"),
    InternalSystems("internalSystems", "InternalSystems", "Internal Systems");


    @Getter
    private String code;

    @Getter
    private String legacyCode;

    @Getter
    private String displayName;

    private ModuleType(String code, String legacyCode, String displayName) {
        this.code = code;
        this.legacyCode = legacyCode;
        this.displayName = displayName;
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
            case "internalSystems":
                return InternalSystems;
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
            case "BOOKING":
            case "BOOKING2":
                return Booking;
            case "OSWebService":
            case "SCHEDULES":
                return OceanSchedule;
            case "SI":
                return ShippingInstruction;
            case "WEBBL":
                return WebBL;
            case "TRACK":
                return ContainerEvent;
            case "EIPP_LINK":
                return eInvoice;
            case "BL":
                return Network; // There is no corresponding Mercury Model for these types, hence defaulted to Networks.
            default:
                return Network; // Map unknown to Networks.
        }
    }
}
