package com.inttra.mercury.booking.rapidreservation.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.networkservices.subscription.model.Condition;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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
    public Range getActiveRange() {
        return this.rangeList.stream().filter(Range::isActive).findFirst().orElse(null);
    }

    @JsonIgnore
    @DynamoDBIgnore
    public void updateRange(Range range) {
        if(range.isActive()) {
            // disable other ranges.
            this.rangeList.forEach(r -> r.setActive(false));
        }

        if(!Strings.isNullOrEmpty(range.getRangeId())) {
            Optional<Range> rangeOptional = this.rangeList.stream().filter(r -> r.getRangeId().equals(range.getRangeId())).findFirst();
            if(rangeOptional.isPresent()) {
                if(range.getStartingValue() != null) {
                    rangeOptional.get().setStartingValue(range.getStartingValue());
                }

                if(range.getEndingValue() != null) {
                    rangeOptional.get().setEndingValue(range.getEndingValue());
                }
                rangeOptional.get().setActive(range.isActive());
            }
        }
        else {
            range.setRangeId(UUID.randomUUID().toString());
            this.rangeList.add(range);
        }

    }
}
