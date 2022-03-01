package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model;

public class BookingConstants {

    // Note: PartyType slightly varies for different data source. hence multiple values of the same partytype are evaluated in the same call.
    // Party Type constants
    public static final String BK_PARTY_NOTIFY_PARTY_2 = "NotifyParty2|FirstAdditionalNotifyParty";
    public static final String BK_PARTY_CONTRACT_PARTY = "ContractParty";
    public static final String BK_PARTY_EXPORT_FORWARDER = "ExportForwarder|Forwarder";
    public static final String BK_PARTY_SHIPPER = "Shipper";
    public static final String BK_PARTY_BOOKER = "Booker";
    public static final String BK_PARTY_CARRIER = "Carrier";
    public static final String BK_PARTY_MAIN_NOTIFY_PARTY = "MainNotifyParty|NotifyParty";
    public static final String BK_PARTY_NOTIFY_PARTY_3 = "NotifyParty3|SecondAdditionalNotifyParty";
    public static final String BK_PARTY_CONSIGNEE = "Consignee";


    // Reference Type constants
    // Note: Reference Type values varies for different sources. Hence multiple values of same reference is evaluated in the function.
    public static final String BK_REFERENCES_BL_REFERENCE = "Bill of Lading|BillOfLadingNumber";
    public static final String BK_REFERENCES_FORWARDERS_REFERENCE = "Forwarders Reference|FreightForwarderRefNumber";
    public static final String BK_REFERENCES_PURCHASE_ORDER_REFERENCE = "Purchase Order|PurchaseOrderNumber";
    public static final String BK_REFERENCES_CONTRACT_NUMBER = "Contract Number|ContractNumber";
    public static final String BK_REFERENCES_TARIFF_NUMBER = "Tariff Number|FreightTariffNumber";
    public static final String BK_REFERENCES_CONTRACT_PARTY_REFERENCE = "Contract Party Reference|ContractPartyReferenceNumber";
    public static final String BK_REFERENCES_CONSIGNEE_REFERENCE = "Consignee Reference|ConsigneeReferenceNumber";

    public static final String PIPE_SEPARATOR = "\\|";

    public static final String REFERENCE_TYPE = "referenceType";
    public static final String REFERENCE_VALUE = "referenceValue";

    public static final String MAIN_CARRIAGE_STAGE = "MainCarriage";
    public static final String OUTER_PACKAGE = "OUTER";


}
