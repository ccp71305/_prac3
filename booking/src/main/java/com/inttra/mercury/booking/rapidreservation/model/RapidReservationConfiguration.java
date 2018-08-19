package com.inttra.mercury.booking.rapidreservation.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.networkservices.common.model.Condition;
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

    @DynamoDBIgnore
    private String carrierId;

    @DynamoDBIgnore
    private String conditionId;

    @DynamoDBAttribute
    private List<Condition> conditionList;

    @DynamoDBAttribute
    private List<Range> rangeList;

    @DynamoDBAttribute
    private Long lastUsedValue;

    @DynamoDBAttribute
    private String prefix;

    @DynamoDBAttribute
    private String suffix;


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
    @DynamoDBAttribute(attributeName = "conditionId")
    @JsonIgnore
    public String getSortKey() {
        return this.conditionId;
    }

    @Override
    public void setSortKey(String sortKey) {
        this.conditionId = sortKey;
    }

    @JsonIgnore
    @DynamoDBIgnore
    public String getActiveRangeId() {
        Range activeRange = getActiveRange();
        if(activeRange != null) {
            return activeRange.getRangeId();
        }
        return "";
    }

    @JsonIgnore
    @DynamoDBIgnore
    public Range getActiveRange() {
        return this.rangeList.stream().filter(Range::isActive).findFirst().orElse(null);
    }
}
