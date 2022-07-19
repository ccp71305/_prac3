package com.inttra.mercury.watermill.booking.type;


import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;

public enum BCReferenceTypeMap {
    FREIGHT_TARIFF_NUMBER(BCReferenceType.FreightTariffNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_FREIGHT_TARIFF_NUMBER),
    CONTRACT_PARTY_REFERENCE_NUMBER(BCReferenceType.ContractPartyReferenceNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_CONTRACT_PARTY_REFERENCE_NUMBER),
    OUTBOUND_BOOKING_AGENT_REF_NUMBER(BCReferenceType.OutboundBookingAgentRefNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_OUTBOUND_BOOKING_AGENT_REF_NUMBER),
    CARRIER_SOURCE_BOOKING_NUMBER(BCReferenceType.CarrierSourceBookingNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_CARRIER_SOURCE_BOOKING_NUMBER),
    VEHICLE_IDENTIFICATION_NUMBER(BCReferenceType.VehicleIdentificationNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_VEHICLE_IDENTIFICATION_NUMBER),
    CONSIGNEE_REFERENCE_NUMBER(BCReferenceType.ConsigneeReferenceNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_CONSIGNEE_REFERENCE_NUMBER),
    BILL_OF_LADING_NUMBER(BCReferenceType.BillOfLadingNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_BILL_OF_LADING_NUMBER),
    BOOKING_NUMBER(BCReferenceType.BookingNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_BOOKING_NUMBER),
    LOCAL_BOOKING_NUMBER(BCReferenceType.LocalBookingNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_LOCAL_BOOKING_NUMBER),
    CONTRACT_NUMBER(BCReferenceType.ContractNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_CONTRACT_NUMBER),
    EXPORT_LICENSE_NUMBER(BCReferenceType.ExportLicenseNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_EXPORT_LICENSE_NUMBER),
    FREIGHT_FORWARDER_REF_NUMBER(BCReferenceType.FreightForwarderRefNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_FREIGHT_FORWARDER_REF_NUMBER),
    CONTRACT_LINE_ITEM_NUMBER(BCReferenceType.ContractLineItemNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_CONTRACT_LINE_ITEM_NUMBER),
    PURCHASE_ORDER_NUMBER(BCReferenceType.PurchaseOrderNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_PURCHASE_ORDER_NUMBER),
    SHIPPER_REFERENCE_NUMBER(BCReferenceType.ShipperReferenceNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_SHIPPER_REFERENCE_NUMBER),
    CONTAINER_RELEASE_NUMBER(BCReferenceType.ContainerReleaseNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_CONTAINER_RELEASE_NUMBER),
    INTTRA_REFERENCE_NUMBER(BCReferenceType.INTTRAReferenceNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_INTTRA_REFERENCE_NUMBER),
    CANADIAN_CARGO_CONTROL_NUMBER(BCReferenceType.CanadianCargoControlNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_CANADIAN_CARGO_CONTROL_NUMBER),
    SHIPMENT_ID(BCReferenceType.ShipmentID, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_SHIPMENT_ID),
    UNIQUE_CONSIGNMENT_NUMBER(BCReferenceType.UniqueConsignmentNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_UNIQUE_CONSIGNMENT_NUMBER),
    //ORDERING_CUSTOMER_SECOND_REFERENCE_NUMBER(ReferenceType..BB, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_FREIGHT_TARIFF_NUMBER),
    //ORIGINATORS_REFERENCE(ReferenceType., com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_FREIGHT_TARIFF_NUMBER),
    INTERNAL_TRANSACTION_NUMBER(BCReferenceType.InternalTransactionNumber, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_INTERNAL_TRANSACTION_NUMBER),
    DEFAULT(null, com.e2open.watermill.proto.logistics.BKReferenceType.REFERENCE_TYPE_UNSPECIFIED);

    private final BCReferenceType value;
    private final com.e2open.watermill.proto.logistics.BKReferenceType protobufValue;

    BCReferenceTypeMap(BCReferenceType value, com.e2open.watermill.proto.logistics.BKReferenceType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.BKReferenceType resolve(BCReferenceType referenceType) {
        BCReferenceTypeMap[] values = BCReferenceTypeMap.values();
        for (BCReferenceTypeMap val : values) {
            if (val.value == referenceType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }


}

