package com.inttra.mercury.cam.allocation.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import com.inttra.mercury.cam.core.model.TypedEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
@EqualsAndHashCode(of = {"supplyId", "forecastId"})
@DynamoDBTable(tableName = "forecast_allocations")
@JsonIgnoreProperties({"distinguishedName", "entityType"})
public class Allocation implements Auditable, TypedEntity {

    private String allocationId;

    private String supplyId;

    @DynamoDBHashKey(attributeName = "uniqueId")
    private String forecastId;

    private int quantity;

    private double bookedTeu;

    private String fFReferenceNumber;

    private String inttraReferenceNumber;

    private Audit audit;

    /**
     * Attributes used for index
     */
    private int globalParticipantId;

    private int yearAndWeek;

    @DynamoDBRangeKey
    private String distinguishedName;

    private String entityType;


    public String getDistinguishedName() {
        return  TypedEntity.ALLOCATION_ENTITY_TYPE + "_" + this.getSupplyId();
    }

    public void setDistinguishedName(String distinguishedName) {
        // empty
    }

    public String getEntityType() {
        return ALLOCATION_ENTITY_TYPE;
    }

    public void setEntityType(String entityType) {
        // empty
    }
}
