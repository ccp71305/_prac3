package com.inttra.mercury.booking.rapidreservation.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = "RapidReservation_Configuration")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RapidReservationConfiguration implements DynamoHashAndSortKey<String, String> {

    @JsonIgnore
    @DynamoDBIgnore
    public static final String LAST_UPD_CONFIGID_PREFIX = "LAST_UPD";

    @DynamoDBIgnore
    private String carrierId;

    @DynamoDBIgnore
    private String configId;

    @DynamoDBAttribute
    private String configName;

    @DynamoDBAttribute
    private List<Condition> conditionList;

    @DynamoDBAttribute
    private Range range1;

    @DynamoDBAttribute
    private Range range2;

    @DynamoDBAttribute
    private Long lastUsedValue;

    @DynamoDBAttribute
    private String prefix;

    @DynamoDBAttribute
    private String suffix;

    @DynamoDBAttribute
    private Audit audit;

    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "carrierId")
    public String getHashKey() {
        return this.carrierId;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.carrierId = hashKey;
    }

    @Override
    @DynamoDBAttribute(attributeName = "configId")
    @JsonIgnore
    public String getSortKey() {
        return this.configId;
    }

    @Override
    public void setSortKey(String sortKey) {
        this.configId = sortKey;
    }

    @JsonIgnore
    @DynamoDBIgnore
    public boolean hasConditions() {
        return (this.conditionList != null || !this.conditionList.isEmpty());
    }

    @JsonIgnore
    @DynamoDBIgnore
    public boolean hasRange() {
        return (this.range1 != null || this.range2 != null);
    }

}
