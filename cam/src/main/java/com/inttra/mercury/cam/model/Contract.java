package com.inttra.mercury.cam.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName="CamContract")
public class Contract {

    @DynamoDBAttribute(attributeName="carrierName")
    private String carrierName;

    @DynamoDBHashKey(attributeName="contractNumber")
    private Long contractNumber; //TODO : evaluate how long it could be

    @DynamoDBAttribute(attributeName="effectiveFrom")
    private Date effectiveFrom;

    @DynamoDBAttribute(attributeName="effectiveUntil")
    private Date effectiveUntil;

    @DynamoDBAttribute(attributeName="comments")
    private String comments;

    @DynamoDBTypeConverted(converter = CommitmentTypeConverter.class)
    @DynamoDBAttribute(attributeName="commitments")
    private List<Commitment> commitments;
}
