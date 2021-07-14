package com.inttra.mercury.visibility.common.processor.matcher.model;

import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import lombok.Getter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class ElasticsearchFields {
    @Getter
    private String lastModifiedDate;

    @Getter
    private String carrierId;

    @Getter
    private String companyIds;

    private Map<ReferenceType, String> references;

    private ElasticsearchFields(String lastModifiedDate,
                                String carrierId,
                                String companyIds) {
        this.lastModifiedDate = lastModifiedDate;
        this.carrierId = carrierId;
        this.companyIds = companyIds;
        this.references = new ConcurrentHashMap<>();
    }

    public String getReference(ReferenceType referenceType) {
        return references.get(referenceType);
    }

    public static ElasticsearchFields getFields(ElasticsearchTypeName elasticsearchTypeName) {
        ElasticsearchFields elasticsearchFields;
        if (ElasticsearchTypeName.Booking == elasticsearchTypeName) {
            elasticsearchFields = new ElasticsearchFields(
                    "lastModifiedDateUtc",
                    "carrierId",
                    "companyIds");
            elasticsearchFields.references.put(ReferenceType.CarrierBookingReference, "carrierReferenceNumber");
            elasticsearchFields.references.put(ReferenceType.BillOfLadingNumber, "billOfLadingNumbers");
            elasticsearchFields.references.put(ReferenceType.PurchaseOrderNumber, "purchaseOrderNumbers");
            elasticsearchFields.references.put(ReferenceType.ContractPartyReferenceNumber, "contractPartyReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.ConsigneeReferenceNumber, "consigneeReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.ShipperReferenceNumber, "shipperReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.FreightForwarderRefNumber, "forwarderReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.INTTRAReferenceNumber, "inttraReferenceNumber");
            elasticsearchFields.references.put(ReferenceType.ShipmentID, "shipmentId");
        } else if (ElasticsearchTypeName.si == elasticsearchTypeName) {
            elasticsearchFields = new ElasticsearchFields(
                    "lastModifiedDateUtc",
                    "carrierId",
                    "companiesWithAccess");
            elasticsearchFields.references.put(ReferenceType.CarrierBookingReference, "carrierBookingNumbers");
            elasticsearchFields.references.put(ReferenceType.BillOfLadingNumber, "blReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.PurchaseOrderNumber, "purchaseOrderNumbers");
            elasticsearchFields.references.put(ReferenceType.ContractPartyReferenceNumber, "contractReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.ConsigneeReferenceNumber, "consigneeOrderReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.ShipperReferenceNumber, "shipperReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.FreightForwarderRefNumber, "forwarderReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.INTTRAReferenceNumber, "inttraReferenceNumber");
            elasticsearchFields.references.put(ReferenceType.ShipmentID, "shipmentId");
        } else if (ElasticsearchTypeName.bl == elasticsearchTypeName) {
            elasticsearchFields = new ElasticsearchFields(
                    "lastModifiedDateUtc",
                    "carrierId",
                    "companiesWithAccess");
            elasticsearchFields.references.put(ReferenceType.CarrierBookingReference, "carrierBookingNumbers");
            elasticsearchFields.references.put(ReferenceType.BillOfLadingNumber, "blReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.PurchaseOrderNumber, "purchaseOrderNumbers");
            elasticsearchFields.references.put(ReferenceType.ContractPartyReferenceNumber, "contractReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.ConsigneeReferenceNumber, "consigneeOrderReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.ShipperReferenceNumber, "shipperReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.FreightForwarderRefNumber, "forwarderReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.INTTRAReferenceNumber, "inttraReferenceNumber");
            elasticsearchFields.references.put(ReferenceType.ShipmentID, "shipmentId");
        } else {
            throw new IllegalArgumentException("Invalid enum " + elasticsearchTypeName);
        }
        return elasticsearchFields;
    }
}
