package com.inttra.mercury.networkparticipant.model;

import lombok.Getter;

public enum ModuleType {

    // Todo: Change legacy code from description to service_code
    BillOfLading("bill-of-lading", "BL", "Bill Of Lading", 21),
    Booking("booking", "BOOKING2", "Booking", 20),
    ContainerAllocationManagement("cfast", "ICM", "", 22),
    ContainerEvent("container-event", "TRACK", "Track and Trace", 6),
    eInvoice("e-invoice","EIPP_LINK", "Freight Invoice Payment", 26),
    OceanSchedule("ocean-schedules", "OSWebService", "Ocean Schedules", 24),
    ShippingInstruction("shipping-instruction","SI", "Shipping Instructions", 2),
    Network("network", "", "", null),
    Pipeline("pipeline", "", "", null),
    Rates("rates", "", "Rates", null),
    Uploads("uploads", "", "", null),
    AIS("ais", "", "", null),
    IOT("iot", "", "", null),
    VAS("vas", "", "", null),
    Registration("registration", "Registration", "", 31),
    WebBL("webBL", "WEBBL", "Web B/L", 3),
    InternalSystems("internalSystems", "InternalSystems", "Internal Systems", null);


    @Getter
    private String code;

    @Getter
    private String legacyCode;

    @Getter
    private String displayName;

    @Getter
    private Integer legacyServiceId;

    private ModuleType(String code, String legacyCode, String displayName, Integer legacyServiceId) {
        this.code = code;
        this.legacyCode = legacyCode;
        this.displayName = displayName;
        this.legacyServiceId = legacyServiceId;
    }

    public String getName(){
        return this.name();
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
