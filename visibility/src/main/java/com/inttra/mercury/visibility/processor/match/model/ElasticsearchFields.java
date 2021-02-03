package com.inttra.mercury.visibility.processor.match.model;

import com.inttra.mercury.visibility.model.containerEvent.Reference;
import com.inttra.mercury.visibility.model.containerEvent.ReferenceType;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class ElasticsearchFields {
    @Getter
    private String lastModifiedDate;

    @Getter
    private String carrierId;

    private Map<ReferenceType, String> reference;

    private ElasticsearchFields(String lastModifiedDate,
                                String carrierId) {
        this.lastModifiedDate = lastModifiedDate;
        this.carrierId = carrierId;
        this.reference = new ConcurrentHashMap<>();
    }

    public static ElasticsearchFields getFields(ElasticsearchIndex elasticsearchIndex) {
        if (ElasticsearchIndex.booking == elasticsearchIndex) {
            ElasticsearchFields elasticsearchFields = new ElasticsearchFields(
                    "lastModifiedDateUtc",
                    "carrierId");
            elasticsearchFields.reference.put(ReferenceType.CarrierBookingReference, "carrierReferenceNumber");
            elasticsearchFields.reference.put(ReferenceType.BillOfLadingNumber, "billOfLadingNumbers");
            elasticsearchFields.reference.put(ReferenceType.PurchaseOrderNumber, "purchaseOrderNumbers");
            elasticsearchFields.reference.put(ReferenceType.ContractPartyReferenceNumber, "contractPartyReferenceNumbers");
            elasticsearchFields.reference.put(ReferenceType.ConsigneeReferenceNumber, "consigneeReferenceNumbers");
            elasticsearchFields.reference.put(ReferenceType.ShipperReferenceNumber, "shipperReferenceNumbers");
            elasticsearchFields.reference.put(ReferenceType.FreightForwarderRefNumber, "forwarderReferenceNumbers");
            elasticsearchFields.reference.put(ReferenceType.INTTRAReferenceNumber, "inttraReferenceNumber");
            elasticsearchFields.reference.put(ReferenceType.ShipmentID, "ShipmentID");

        } else if (ElasticsearchIndex.si == elasticsearchIndex) {
                return new ElasticsearchFields(
                        "lastModifiedDateUtc",
                        "carrierId",
                        "carrierBookingNumbers",
                        "blReferenceNumbers");
        } else if (ElasticsearchIndex.bl == elasticsearchIndex) {
            return new ElasticsearchFields(
                    "lastModifiedDateUtc",
                    "carrierId",
                    "carrierBookingNumbers",
                    "blReferenceNumbers");
        } else {
            throw new IllegalArgumentException("Invalid enum " + elasticsearchIndex);
        }
    }
}
