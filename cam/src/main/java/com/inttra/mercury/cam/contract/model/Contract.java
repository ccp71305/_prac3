package com.inttra.mercury.cam.contract.model;

import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.cam.contract.converter.CommitmentTypeConverter;
import lombok.*;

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
    @JsonProperty(value = "carrierParticipantId")
    private int carrierParticipantId;

    @DynamoDBAttribute(attributeName="contractNumber")
    @JsonProperty(value = "contractNumber")
    private long contractNumber; //TODO : evaluate how long it could be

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
        return globalParticipantId + "|"
                + contractNumber + "|"
                + (effectiveFrom == null ? "" : effectiveFrom.getTime()) + "|"
                + (effectiveUntil == null ? "" : effectiveUntil.getTime());
    }
}
