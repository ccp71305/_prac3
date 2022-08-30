package com.inttra.mercury.connections.model.connectionrules;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = "connections_connectionrules")
public class ConnectionRule implements DynamoHashKey<String> {

    public static final String NETWORK_PARTICIPANT_ID_INDEX = "NetworkParticipantId_Index";
    public static final String RULE_NAME_INDEX = "Rule_Name_Index";
    public static final String RULE_STATUS_INDEX = "Rule_Status_Index";

    @DynamoDBIgnore
    private String ruleId;

    @DynamoDBAttribute
    @DynamoDBIndexHashKey(globalSecondaryIndexName = NETWORK_PARTICIPANT_ID_INDEX)
    private int networkParticipantId;


    @DynamoDBAttribute
    @DynamoDBIndexHashKey(globalSecondaryIndexName = RULE_NAME_INDEX)
    private String ruleName;


    @Size(min = 1)
    @DynamoDBAttribute
    private List<DataField> fields;

    @DynamoDBAttribute
    private List<ConnectionRuleCountry> countriesWhereRulesApplied;

    @DynamoDBAttribute
    private boolean sendNotificationForNewRequests;

    @DynamoDBAttribute
    @Size(max = 6)
    private List<String> notificationEmailAddresses;

    @DynamoDBAttribute
    private String auditTrailId;

    @DynamoDBAttribute
    @DynamoDBIndexHashKey(globalSecondaryIndexName = RULE_NAME_INDEX)
    private boolean active;

    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "ruleId")
    public String getHashKey() {
        return ruleId;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.ruleId = hashKey;
    }
}
