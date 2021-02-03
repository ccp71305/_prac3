package com.inttra.mercury.visibility.processor.match.model;

import com.inttra.mercury.visibility.model.containerEvent.ReferenceType;
import lombok.Getter;

import javax.ws.rs.HEAD;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class ElasticsearchFields {
    @Getter
    private String lastModifiedDate;

    @Getter
    private String carrierId;

    private Map<ReferenceType, String> references;

    private ElasticsearchFields(String lastModifiedDate,
                                String carrierId) {
        this.lastModifiedDate = lastModifiedDate;
        this.carrierId = carrierId;
        this.references = new ConcurrentHashMap<>();
    }

    public String getReference(ReferenceType referenceType) {
        return references.get(referenceType);
    }

    public static ElasticsearchFields getFields(ElasticsearchIndex elasticsearchIndex) {
        ElasticsearchFields elasticsearchFields;
        if (ElasticsearchIndex.booking == elasticsearchIndex) {
            elasticsearchFields = new ElasticsearchFields(
                    "lastModifiedDateUtc",
                    "carrierId");
            elasticsearchFields.references.put(ReferenceType.CarrierBookingReference, "carrierReferenceNumber");
            elasticsearchFields.references.put(ReferenceType.BillOfLadingNumber, "billOfLadingNumbers");
            elasticsearchFields.references.put(ReferenceType.PurchaseOrderNumber, "purchaseOrderNumbers");
            elasticsearchFields.references.put(ReferenceType.ContractPartyReferenceNumber, "contractPartyReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.ConsigneeReferenceNumber, "consigneeReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.ShipperReferenceNumber, "shipperReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.FreightForwarderRefNumber, "forwarderReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.INTTRAReferenceNumber, "inttraReferenceNumber");
            elasticsearchFields.references.put(ReferenceType.ShipmentID, "ShipmentID");
        } else if (ElasticsearchIndex.si == elasticsearchIndex) {
            elasticsearchFields = new ElasticsearchFields(
                    "lastModifiedDateUtc",
                    "carrierId");
            elasticsearchFields.references.put(ReferenceType.CarrierBookingReference, "carrierBookingNumbers");
            elasticsearchFields.references.put(ReferenceType.BillOfLadingNumber, "blReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.PurchaseOrderNumber, "purchaseOrderNumbers");
            elasticsearchFields.references.put(ReferenceType.ContractPartyReferenceNumber, "contractPartyReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.ConsigneeReferenceNumber, "consigneeReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.ShipperReferenceNumber, "shipperReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.FreightForwarderRefNumber, "forwarderReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.INTTRAReferenceNumber, "inttraReferenceNumber");
            elasticsearchFields.references.put(ReferenceType.ShipmentID, "ShipmentID");
        } else if (ElasticsearchIndex.bl == elasticsearchIndex) {
            elasticsearchFields = new ElasticsearchFields(
                    "lastModifiedDateUtc",
                    "carrierId");
            elasticsearchFields.references.put(ReferenceType.CarrierBookingReference, "carrierBookingNumbers");
            elasticsearchFields.references.put(ReferenceType.BillOfLadingNumber, "blReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.PurchaseOrderNumber, "purchaseOrderNumbers");
            elasticsearchFields.references.put(ReferenceType.ContractPartyReferenceNumber, "contractPartyReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.ConsigneeReferenceNumber, "consigneeReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.ShipperReferenceNumber, "shipperReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.FreightForwarderRefNumber, "forwarderReferenceNumbers");
            elasticsearchFields.references.put(ReferenceType.INTTRAReferenceNumber, "inttraReferenceNumber");
            elasticsearchFields.references.put(ReferenceType.ShipmentID, "ShipmentID");
        } else {
            throw new IllegalArgumentException("Invalid enum " + elasticsearchIndex);
        }
        return elasticsearchFields;
    }
}
