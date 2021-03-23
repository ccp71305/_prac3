package com.inttra.mercury.subscription;

import java.util.Set;

// TODO: Consider moving to a DDB and include List of Values (i.e number range, enum, or API for lookup)
public enum ContainerEventPreferences {
    IncludeSealNumbers("Include Seal Numbers in Outbound Status Event", Boolean.class),
    IsoContainerCodeToGroupCode("Send ISO Container Group Codes Outbound Status Event", Boolean.class),
    SendOnlyInttraBooking("Send Outbound Status Events Only for INTTRA Bookings", Boolean.class),
    ExcludedCarrierList("Do Not Send Outbound Status Events From Selected Carriers", Set.class),
    IncludeTransactionReferences("Include Selected Transaction References in Outbound Status Events", Set.class),
    IncludeLocationName("Include Location Name If Not Provided By Carrier", Boolean.class);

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
