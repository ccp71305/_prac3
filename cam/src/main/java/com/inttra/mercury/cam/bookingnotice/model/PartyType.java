package com.inttra.mercury.cam.bookingnotice.model;

public enum PartyType {
    Carrier(1, "Carrier", "Carrier"),
    Booker(2, "Booker", "Booker"),
    Shipper(3, "Consignor", "Shipper"),
    ExportForwarder(4, "ExportForwarder", "ExportForwarder"),
    Consignee(5, "Consignee", "Consignee"),
    ContractParty(6, "ContractParty", "ContractParty"),
    NotifyParty(7, "NotifyParty", "NotifyParty"),
    NotifyParty2(8, "NotifyParty2", "NotifyParty2"),
    NotifyParty3(9, "NotifyParty3", "NotifyParty3"),
    FreightPayer(10, "FreightPayer", "FreightPayer"),
    MessageRecipient(11, "MessageRecipient", "MessageRecipient"),
    BookingOffice(12, "BookingOffice", "BookingOffice"),
    Requestor(22, "Requestor", "Requestor"),
    Exporter(23, "Exporter", "Exporter"),
    ShipFrom(25, "ShipFrom", "Ship From"),
    ShipTo(26, "ShipTo", "Ship To"),
    ShipAgentParty(44, "ShipAgentParty", "Ship Agent Party"),
    Unknown(-1, "Unknown", "Unknown");

    private final int id;
    private final String description;
    private final String code;

    PartyType(int id, String code, String description) {
        this.id = id;
        this.code = code;
        this.description = description;
    }

    public static PartyType getById(int id) {
        for (PartyType partyType : values()) {
            if (partyType.id == id) {
                return partyType;
            }
        }

        return Unknown;
    }

    public int getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
