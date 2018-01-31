package com.inttra.mercury.booking.model.INTTRACommon.Types;

public enum PartyRole {
  BookingOffice("Booking Office"),
  Carrier("Carrier"),
  Consignee("Consignee"),
  ContractParty("Contract Party"),
  Forwarder("Forwarder"),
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
  ShipFromDoor("Ship From Door"),
  ShipToDoor("Ship To Door"),
  ShipAgentParty("Ship Agent Party"),
  Carrier_CounterParty("Carrier_Counter Party"),
  IntermediateStopOff("Intermediate Stop Off"),
  EmptyPickUp("Empty PickUp"),
  FullDropOFF("Full DropOFF"),
  ReeferSubcontractor("Reefer Subcontractor");

  private String partyRole;

  PartyRole(String partyRole) {
    this.partyRole = partyRole;
  }

  public String getPartyRole() {
    return this.partyRole;
  }
}
