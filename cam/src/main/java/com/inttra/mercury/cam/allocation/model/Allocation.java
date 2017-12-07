package com.inttra.mercury.cam.allocation.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
@EqualsAndHashCode(of = {"supplyId", "forecastId"})
public class Allocation implements Auditable {

    private String allocationId;

    private String supplyId;

    private String forecastId;

    private int quantity;

    private double bookedTeu;

    private String fFReferenceNumber;

    private String inttraReferenceNumber;

    private Audit audit;
}
