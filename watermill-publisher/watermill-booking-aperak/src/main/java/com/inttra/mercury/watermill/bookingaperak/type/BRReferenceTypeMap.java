package com.inttra.mercury.watermill.bookingaperak.type;


import com.e2open.watermill.proto.logistics.BKReferenceType;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;

public enum BRReferenceTypeMap {
    FREIGHT_TARIFF_NUMBER(BRReferenceType.FreightTariffNumber, BKReferenceType.REFERENCE_TYPE_FREIGHT_TARIFF_NUMBER),
    CONTRACT_PARTY_REFERENCE_NUMBER(BRReferenceType.ContractPartyReferenceNumber, BKReferenceType.REFERENCE_TYPE_CONTRACT_PARTY_REFERENCE_NUMBER),
    OUTBOUND_BOOKING_AGENT_REF_NUMBER(BRReferenceType.OutboundBookingAgentRefNumber, BKReferenceType.REFERENCE_TYPE_OUTBOUND_BOOKING_AGENT_REF_NUMBER),
    VEHICLE_IDENTIFICATION_NUMBER(BRReferenceType.VehicleIdentificationNumber, BKReferenceType.REFERENCE_TYPE_VEHICLE_IDENTIFICATION_NUMBER),
    CONSIGNEE_REFERENCE_NUMBER(BRReferenceType.ConsigneeReferenceNumber, BKReferenceType.REFERENCE_TYPE_CONSIGNEE_REFERENCE_NUMBER),
    BILL_OF_LADING_NUMBER(BRReferenceType.BillOfLadingNumber, BKReferenceType.REFERENCE_TYPE_BILL_OF_LADING_NUMBER),
    BOOKING_NUMBER(BRReferenceType.BookingNumber, BKReferenceType.REFERENCE_TYPE_BOOKING_NUMBER),
    CONTRACT_NUMBER(BRReferenceType.ContractNumber, BKReferenceType.REFERENCE_TYPE_CONTRACT_NUMBER),
    EXPORT_LICENSE_NUMBER(BRReferenceType.ExportLicenseNumber, BKReferenceType.REFERENCE_TYPE_EXPORT_LICENSE_NUMBER),
    FREIGHT_FORWARDER_REF_NUMBER(BRReferenceType.FreightForwarderRefNumber, BKReferenceType.REFERENCE_TYPE_FREIGHT_FORWARDER_REF_NUMBER),
    CONTRACT_LINE_ITEM_NUMBER(BRReferenceType.ContractLineItemNumber, BKReferenceType.REFERENCE_TYPE_CONTRACT_LINE_ITEM_NUMBER),
    PURCHASE_ORDER_NUMBER(BRReferenceType.PurchaseOrderNumber, BKReferenceType.REFERENCE_TYPE_PURCHASE_ORDER_NUMBER),
    SHIPPER_REFERENCE_NUMBER(BRReferenceType.ShipperReferenceNumber, BKReferenceType.REFERENCE_TYPE_SHIPPER_REFERENCE_NUMBER),
    INTTRA_REFERENCE_NUMBER(BRReferenceType.INTTRAReferenceNumber, BKReferenceType.REFERENCE_TYPE_INTTRA_REFERENCE_NUMBER),
    CANADIAN_CARGO_CONTROL_NUMBER(BRReferenceType.CanadianCargoControlNumber, BKReferenceType.REFERENCE_TYPE_CANADIAN_CARGO_CONTROL_NUMBER),
    SHIPMENT_ID(BRReferenceType.ShipmentID, BKReferenceType.REFERENCE_TYPE_SHIPMENT_ID),
    UNIQUE_CONSIGNMENT_NUMBER(BRReferenceType.UniqueConsignmentNumber, BKReferenceType.REFERENCE_TYPE_UNIQUE_CONSIGNMENT_NUMBER),
    INTERNAL_TRANSACTION_NUMBER(BRReferenceType.InternalTransactionNumber, BKReferenceType.REFERENCE_TYPE_INTERNAL_TRANSACTION_NUMBER),
    EXPORTERS_REFERENCE_NUMBER(BRReferenceType.ExportersReferenceNumber, BKReferenceType.REFERENCE_TYPE_EXPORTERS_REFERENCE_NUMBER),
    GOVT_ASSIGNED_IDENTIFIER(BRReferenceType.GovtAssignedIdentifier, BKReferenceType.REFERENCE_TYPE_GOVT_ASSIGNED_IDENTIFIER),
    INVOICE_NUMBER(BRReferenceType.InvoiceNumber, BKReferenceType.REFERENCE_TYPE_INVOICE_NUMBER),
    ORDERING_CUSTOMER_SECOND_REFERENCE_NUMBER(BRReferenceType.OrderingCustomerSecondReferenceNumber, BKReferenceType.REFERENCE_TYPE_ORDERING_CUSTOMER_SECOND_REFERENCE_NUMBER),
    DEFAULT(null, BKReferenceType.REFERENCE_TYPE_UNSPECIFIED);

    private final BRReferenceType value;
    private final BKReferenceType protobufValue;

    BRReferenceTypeMap(BRReferenceType value, BKReferenceType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static BKReferenceType resolve(BRReferenceType referenceType) {
        BRReferenceTypeMap[] values = BRReferenceTypeMap.values();
        for (BRReferenceTypeMap val : values) {
            if (val.value == referenceType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }


}

