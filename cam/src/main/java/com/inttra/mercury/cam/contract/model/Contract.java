package com.inttra.mercury.cam.contract.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.contract.converter.CommitmentTypeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true, value = {"globalParticipantId", "uniqueId"})
@EqualsAndHashCode(of ={"globalParticipantId", "contractNumber", "effectiveFrom", "effectiveUntil"})
@DynamoDBTable(tableName="CAM_CONTRACT")
public class Contract {

    @DynamoDBHashKey(attributeName = "uniqueId")
    private String uniqueId;

    @DynamoDBIndexHashKey(attributeName="globalParticipantId", globalSecondaryIndexName = "globalParticipantId-carrerParticipantId-index")
    private int globalParticipantId;

    @DynamoDBIndexRangeKey(attributeName = "carrierParticipantId", globalSecondaryIndexName = "globalParticipantId-carrerParticipantId-index")
    private int carrierParticipantId;

    @DynamoDBAttribute(attributeName="contractNumber")
    private long contractNumber; //TODO : evaluate how long it could be

    @DynamoDBAttribute(attributeName="effectiveFrom")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date effectiveFrom;

    @DynamoDBAttribute (attributeName="effectiveUntil")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date effectiveUntil;

    @DynamoDBAttribute(attributeName="carrierName")
    private String carrierName;

    @DynamoDBAttribute(attributeName="comments")
    private String comments;

    @DynamoDBTypeConverted(converter = CommitmentTypeConverter.class)
    @DynamoDBAttribute(attributeName="commitments")
    private List<Commitment> commitments;

    public String constructPrimaryKey() {
        return globalParticipantId + "|"
                + contractNumber + "|"
                + (effectiveFrom == null ? "" : effectiveFrom.getTime()) + "|"
                + (effectiveUntil == null ? "" : effectiveUntil.getTime());
    }
}
