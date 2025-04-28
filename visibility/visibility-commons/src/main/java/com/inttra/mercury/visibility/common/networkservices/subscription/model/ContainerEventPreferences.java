package com.inttra.mercury.visibility.common.networkservices.subscription.model;

import java.util.Set;

// TODO: Consider moving to a DDB and include List of Values (i.e number range, enum, or API for lookup)
public enum ContainerEventPreferences {
    includeSealNumbers("Include Seal Numbers in Outbound Status Event", Boolean.class),
    isoContainerCodeToGroupCode("Send ISO Container Group Codes Outbound Status Event", Boolean.class),
    sendOnlyInttraBooking("Send Outbound Status Events Only for INTTRA Bookings", Boolean.class),
    excludedCarrierList("Do Not Send Outbound Status Events From Selected Carriers", Set.class),
    includeTransactionReferences("Include Selected Transaction References in Outbound Status Events", Set.class),
    includeTranshipmentPortsInIFTSTAAndMultipleLocationTypes("Include Transshipment Ports in IFTSTA outbound and " +
            "Multiple Location Types", Boolean.class),
    includeMultipleBLReferences("Include Multiple BL References", Boolean.class),
    includeBrkBlkRoRo("Include Equipment Identifier from BreakBulk Roll-on/Roll-off Shipments", Boolean.class),
    sendOnlyToBooker("Send Outbound Status Events Only for Booker EDI ID", Boolean.class);

    private final String description;
    private final Class<?> inputType;

    ContainerEventPreferences(String description, Class<?> inputType) {
        this.description = description;
        this.inputType = inputType;
    }

    public String getDescription(){
        return this.description;
    }
    public Class<?> getInputType(){
        return this.inputType;
    }

}
