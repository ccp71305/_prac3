package com.inttra.mercury.cam.model;

import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.cam.persistence.converter.CommitmentTypeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true, value = {"userId", "primaryKey"})
@DynamoDBTable(tableName="CamContract")
public class Contract {

    @DynamoDBHashKey(attributeName = "primaryKey")
    private String primaryKey;

    @DynamoDBIndexHashKey(attributeName="userId", globalSecondaryIndexName = "userIdIndex")
    private Integer userId;

    @DynamoDBAttribute(attributeName="contractNumber")
    @JsonProperty(value = "contractNumber")
    private Long contractNumber; //TODO : evaluate how long it could be

    @DynamoDBAttribute(attributeName="effectiveFrom")
    @JsonProperty(value = "effectiveFrom")
    private Date effectiveFrom;

    @DynamoDBAttribute (attributeName="effectiveUntil")
    @JsonProperty(value = "effectiveUntil")
    private Date effectiveUntil;

    @DynamoDBAttribute(attributeName="carrierName")
    @JsonProperty(value = "carrierName")
    private String carrierName;

    @DynamoDBAttribute(attributeName="comments")
    @JsonProperty(value = "comments")
    private String comments;

    @DynamoDBTypeConverted(converter = CommitmentTypeConverter.class)
    @DynamoDBAttribute(attributeName="commitments")
    @JsonProperty(value = "commitments")
    private List<Commitment> commitments;

    public String constructPrimaryKey() {
        return contractNumber.toString() + effectiveFrom.getTime() + effectiveUntil.getTime();
    }
}
