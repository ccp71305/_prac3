package com.inttra.mercury.subscription;

// TODO: Consider adding more details like
// - Class Type
// - List of Values (i.e number range, enum, or API for lookup)
public enum ContainerEventPreferences {
    IncludeSealNumbers("Include Seal Numbers in Outbound Status Event"),
    IsoContainerCodeToGroupCode("Send ISO Container Group Codes Outbound Status Event"),
    SendOnlyInttraBooking("Send Outbound Status Events Only for INTTRA Bookings"),
    ExcludedCarrierList("Do Not Send Outbound Status Events From Selected Carriers"),
    IncludeTransactionReferences("Include Selected Transaction References in Outbound Status Events"),
    IncludeLocationName("Include Location Name If Not Provided By Carrier");

    String description;

    ContainerEventPreferences(String description) {
        this.description = description;
    }

    public String getDescription(){
        return this.description;
    }

}
