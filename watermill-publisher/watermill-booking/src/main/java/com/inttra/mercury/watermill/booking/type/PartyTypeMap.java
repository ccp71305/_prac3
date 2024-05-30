package com.inttra.mercury.watermill.booking.type;

import com.e2open.watermill.proto.logistics.PartyType;

public enum PartyTypeMap {
    BOOKING_OFFICE("BookingOffice", PartyType.BOOKING_OFFICE),
    CARRIER("Carrier", PartyType.CARRIER),
    CONSIGNEE("Consignee", PartyType.CONSIGNEE),
    CONTRACT_PARTY("ContractParty", PartyType.CONTRACT_PARTY),
    FORWARDER("Forwarder", PartyType.FORWARDER),
    FREIGHT_PAYER("FreightPayer", PartyType.FREIGHT_PAYER),
    BOOKER("Booker", PartyType.BOOKER),
    SHIPPER("Shipper", PartyType.SHIPPER),
    MESSAGE_RECIPIENT("MessageRecipient", PartyType.MESSAGE_RECIPIENT),
    MAIN_NOTIFY_PARTY("MainNotifyParty", PartyType.MAIN_NOTIFY_PARTY),
    FIRST_ADDITIONAL_NOTIFY_PARTY("FirstAdditionalNotifyParty", PartyType.FIRST_ADDITIONAL_NOTIFY_PARTY),
    SECOND_ADDITIONAL_NOTIFY_PARTY("SecondAdditionalNotifyParty", PartyType.SECOND_ADDITIONAL_NOTIFY_PARTY),
    CUSTOMS_BROKER("CustomsBroker", PartyType.CUSTOMS_BROKER),

    DEFAULT(null, PartyType.HDR_PARTY_TYPE_UNSPECIFIED);

    private final String value;
    private final PartyType protobufValue;

    PartyTypeMap(String value, PartyType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static PartyType resolve(String partyType) {
        PartyTypeMap[] values = PartyTypeMap.values();
        for (PartyTypeMap val : values) {
            if (val.value.equals(partyType))
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

