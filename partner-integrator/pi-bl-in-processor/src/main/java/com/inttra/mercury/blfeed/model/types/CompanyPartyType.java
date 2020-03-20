package com.inttra.mercury.blfeed.model.types;

public enum CompanyPartyType {
    Requestor(1),
    Carrier(2),
    Shipper(3),
    Consignee(4),
    Forwarder(5),
    MainNotifyParty(6),
    FirstAdditionalNotifyParty(7),
    Exporter(8),
    GoodsOwner(9),
    ToOrder(10),
    SecondAdditionalNotifyParty(11),
    ShipFrom(12),
    ShipTo(13),
    MessageRecipient(14),
    BLNotifyParty(15),
    BillOfLadingRecipient(16),
    ContractParty(17),
    FreightPayer(18),
    OriginalShipper(19),
    UltimateConsignee(20),
    Supplier(21),
    Consolidator(22),
    Importer(23);

    private final int type;

    CompanyPartyType(int type) {
        this.type = type;
    }

    public static CompanyPartyType fromValue(int v) {
        for (CompanyPartyType companyPartyType : CompanyPartyType.values()) {
            if (companyPartyType.type == v) {
                return companyPartyType;
            }
        }
        throw new IllegalArgumentException();
    }
}