package com.inttra.mercury.bkfeed.transform.mapping;

import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.common.schema.visibility.core.v1.ReferenceTypeValues;

import java.util.HashMap;

public class ReferenceTypeMapper {

    private HashMap<ReferenceTypeValues, ReferenceType> referenceTypeMap;

    private static ReferenceTypeMapper instance;

    private ReferenceTypeMapper() {
        referenceTypeMap = getRefernceTypeMap();
    }

    public static ReferenceTypeMapper getInstance() {
        if(instance == null) {
            instance = new ReferenceTypeMapper();
        }
        return instance;
    }

    private HashMap<ReferenceTypeValues, ReferenceType> getRefernceTypeMap() {
        HashMap<ReferenceTypeValues, ReferenceType> refTypeMap = new HashMap<>();

        refTypeMap.put(ReferenceTypeValues.FREIGHT_TARIFF_NUMBER, ReferenceType.FreightTariffNumber);
        refTypeMap.put(ReferenceTypeValues.CONTRACT_PARTY_REFERENCE_NUMBER, ReferenceType.ContractPartyReferenceNumber);
        refTypeMap.put(ReferenceTypeValues.OUTBOUND_BOOKING_AGENT_REF_NUMBER, ReferenceType.OutboundBookingAgentRefNumber);
        refTypeMap.put(ReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER, ReferenceType.VehicleIdentificationNumber);
        refTypeMap.put(ReferenceTypeValues.CONSIGNEE_REFERENCE_NUMBER, ReferenceType.ConsigneeReferenceNumber);
        refTypeMap.put(ReferenceTypeValues.BILL_OF_LADING_NUMBER, ReferenceType.BillOfLadingNumber);
        refTypeMap.put(ReferenceTypeValues.BOOKING_NUMBER, ReferenceType.BookingNumber);
        refTypeMap.put(ReferenceTypeValues.CARRIER_SOURCE_BOOKING_NUMBER, ReferenceType.CarrierSourceBookingNumber);
        refTypeMap.put(ReferenceTypeValues.LOCAL_BOOKING_NUMBER, ReferenceType.LocalBookingNumber);
        refTypeMap.put(ReferenceTypeValues.CONTRACT_NUMBER, ReferenceType.ContractNumber);
        refTypeMap.put(ReferenceTypeValues.INVOICE_NUMBER, ReferenceType.InvoiceNumber);
        refTypeMap.put(ReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER, ReferenceType.FreightForwarderRefNumber);
        refTypeMap.put(ReferenceTypeValues.CONTRACT_LINE_ITEM_NUMBER, ReferenceType.ContractLineItemNumber);
        refTypeMap.put(ReferenceTypeValues.PURCHASE_ORDER_NUMBER, ReferenceType.PurchaseOrderNumber);
        refTypeMap.put(ReferenceTypeValues.SHIPPER_REFERENCE_NUMBER, ReferenceType.ShipperReferenceNumber);
        refTypeMap.put(ReferenceTypeValues.INTTRA_REFERENCE_NUMBER, ReferenceType.INTTRAReferenceNumber);
        refTypeMap.put(ReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER, ReferenceType.CanadianCargoControlNumber);
        refTypeMap.put(ReferenceTypeValues.INTERNAL_TRANSACTION_NUMBER, ReferenceType.InternalTransactionNumber);
        refTypeMap.put(ReferenceTypeValues.GOVT_ASSIGNED_IDENTIFIER, ReferenceType.GovtAssignedIdentifier);
        refTypeMap.put(ReferenceTypeValues.EXPORT_LICENSE_NUMBER, ReferenceType.ExportLicenseNumber);
        refTypeMap.put(ReferenceTypeValues.EXPORTERS_REFERENCE_NUMBER, ReferenceType.ExportersReferenceNumber);
        refTypeMap.put(ReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER, ReferenceType.UniqueConsignmentNumber);
        refTypeMap.put(ReferenceTypeValues.CONTAINER_RELEASE_NUMBER, ReferenceType.ContainerReleaseNumber);
        refTypeMap.put(ReferenceTypeValues.SHIPMENT_ID, ReferenceType.ShipmentID);

        // Todo: Needs corrections
        refTypeMap.put(ReferenceTypeValues.BROKER_REFERENCE_NUMBER, null); // SO
        refTypeMap.put(ReferenceTypeValues.CUSTOMS_RELEASE_CODE, null); // Not Booking
        refTypeMap.put(ReferenceTypeValues.HOUSE_BILL_NUMBER, null); // can be ignored
        refTypeMap.put(ReferenceTypeValues.LOGICAL_CONTAINER_NUMBER, null); // Equipement
        refTypeMap.put(ReferenceTypeValues.CUSTOMER_LOAD_REFERENCE, null); // Equipement
        refTypeMap.put(ReferenceTypeValues.CONSIGNEE_ORDER_NUMBER, null); // ?? Header
        refTypeMap.put(ReferenceTypeValues.SAMSUNG_EXTENDED_INFORMATION, null); // Not a booking
        refTypeMap.put(ReferenceTypeValues.EXPORT_REGISTRY_NUMBER, null); // Not booking
        refTypeMap.put(ReferenceTypeValues.LETTER_OF_CREDIT_NUMBER, null); // Not supported
        refTypeMap.put(ReferenceTypeValues.STOCK_KEEPING_UNIT, null);  // Done

        return refTypeMap;
    }

    public ReferenceType getReferenceType(ReferenceTypeValues referenceType) {
        return referenceTypeMap.getOrDefault(referenceType, null);
    }
}
