package com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types;

//Added Enum Descriptions
public enum PartyRole {
    BookingOffice("Booking Office"),
    Carrier("Carrier"),
    Consignee("Consignee"),
    ContractParty("Contract Party"),
    Forwarder("Freight Forwarder"),
    FreightPayer("Freight Payer"),
    Booker("Booker"),
    Shipper("Shipper"),
    MessageRecipient("Message Recipient"),
    MainNotifyParty("Main Notify Party"),
    FirstAdditionalNotifyParty("First Additional Notify Party"),
    SecondAdditionalNotifyParty("Second Additional Notify Party"),
    Requestor("Requestor"),
    Exporter("Exporter"),
    UltimateConsignee("Ultimate Consignee"),
    OriginalShipper("Original Shipper"),
    ShipAgentParty("Ship Agent Party"),
    Carrier_CounterParty("Carrier_Counter Party"),
    ReeferSubcontractor("Reefer Subcontractor"),
    Consolidator("Consolidator"),
    Importer("Importer"),
    Supplier("Supplier"),
    ShipToDoor("ShipToDoor"),

    // haulage party
    ShipFrom("Ship From"),
    ShipTo("Ship To"),
    EmptyPickUp("Empty PickUp"),
    IntermediateStopOff("Intermediate Stop Off"),
    FullDropOFF("Full DropOFF"),

    AdditionalNotifyParty1("Additional Notify Party 1"),
    AdditionalNotifyParty2("Additional Notify Party 2"),
    ActualShipper("Actual Shipper"),
    ActualConsignor("Actual Consignor");

    private String description;

    PartyRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }
}
