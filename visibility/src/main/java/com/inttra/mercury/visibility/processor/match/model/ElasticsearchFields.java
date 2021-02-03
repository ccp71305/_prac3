package com.inttra.mercury.visibility.processor.match.model;

import lombok.Getter;


public class ElasticsearchFields {
    @Getter
    private String lastModifiedDate;

    @Getter
    private String carrierId;

    @Getter
    private String carrierReference;

    @Getter
    private String billOfLadingReference;

    private ElasticsearchFields(String lastModifiedDate,
                                String carrierId,
                                String carrierReference,
                                String billOfLadingReference) {
        this.lastModifiedDate = lastModifiedDate;
        this.carrierId = carrierId;
        this.carrierReference = carrierReference;
        this.billOfLadingReference = billOfLadingReference;
    }

    public static ElasticsearchFields getFields(ElasticsearchIndex elasticsearchIndex) {
        if (ElasticsearchIndex.booking == elasticsearchIndex) {
            return new ElasticsearchFields(
                    "lastModifiedDateUtc",
                    "carrierId",
                    "carrierReferenceNumber",
                    "billOfLadingNumbers");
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
