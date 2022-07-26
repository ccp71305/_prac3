package com.inttra.mercury.shippinginstruction.model.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = DynamoDBSIDraft.TABLE_NAME)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class DynamoDBSIDraft implements DynamoHashKey<String> {
    public static final String TABLE_NAME = "siDraft";
    public static final String PRIMARY_KEY_ATTRIBUTE = "id";

    public static final String DRAFT_ORACLE_DRAFT_ID_INDEX = "draft_oracle_draft_id_index";


    @DynamoDBHashKey(attributeName = PRIMARY_KEY_ATTRIBUTE)
    private String hashKey;

    @DynamoDBTypeConverted(converter = SIDraftConverter.class)
    private Object siDraft;

    @DynamoDBAttribute(attributeName = "sequenceNumber")
    public String sequenceNumber;

    @DynamoDBAttribute(attributeName = "siID")
    private String siID;

    @DynamoDBAttribute(attributeName = "draftID")
    @DynamoDBIndexHashKey(globalSecondaryIndexName = DRAFT_ORACLE_DRAFT_ID_INDEX)
    private String draftID;

}
