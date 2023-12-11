package com.inttra.mercury.subscriptions.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public enum ModuleType {
    BillOfLading("bill-of-lading"),
    Booking("booking"),
    ContainerAllocationManagement("cfast"),
    ContainerEvent("container-event"),
    eInvoice("e-invoice"),
    OceanSchedule("ocean-schedules"),
    ShippingInstruction("shipping-instruction"),
    Network("network"),
    Pipeline("pipeline"),
    Rates("rates"),
    TxReport("tx-report"),
    InternalSystems("internalSystems");


    @Getter
    private String code;

    private ModuleType(String code) {
        this.code = code;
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

            default:
                try {
                    return valueOf(code);
                } catch (IllegalArgumentException iae) {
                    throw new IllegalArgumentException("No Module found for code:" + code);
                }        
        }
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static List<ModuleType> getAllModuleType() {
        List<ModuleType> moduleTypeList = new ArrayList<>();

        moduleTypeList.add(BillOfLading);
        moduleTypeList.add(Booking);
        moduleTypeList.add(ContainerAllocationManagement);
        moduleTypeList.add(ContainerEvent);
        moduleTypeList.add(eInvoice);
        moduleTypeList.add(OceanSchedule);
        moduleTypeList.add(ShippingInstruction);
        moduleTypeList.add(Network);
        moduleTypeList.add(Pipeline);
        moduleTypeList.add(Rates);
        moduleTypeList.add(TxReport);
        moduleTypeList.add(InternalSystems);

        return moduleTypeList;
    }
}
