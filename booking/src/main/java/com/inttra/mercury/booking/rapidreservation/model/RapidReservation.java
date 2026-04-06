package com.inttra.mercury.booking.rapidreservation.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = "RapidReservation")
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RapidReservation implements DynamoHashAndSortKey<String, String> {

    @DynamoDBIgnore
    private String inttraCompanyId;

    @DynamoDBIgnore
    private String name;

    @DynamoDBAttribute
    private List<Condition> conditionList;

    @DynamoDBAttribute
    private Range range1;

    @DynamoDBAttribute
    private Range range2;

    @DynamoDBAttribute
    private String prefix;

    @DynamoDBAttribute
    private String suffix;

    @DynamoDBAttribute
    @DynamoDBVersionAttribute
    private Long version;

    @DynamoDBAttribute
    private Long lastUsedValue;

    @DynamoDBAttribute
    private Audit audit;

    @DynamoDBAttribute
    private String paddingCharacter;

    @DynamoDBAttribute
    private Integer valueMaxLength;

    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "inttraCompanyId")
    public String getHashKey() {
        return this.inttraCompanyId;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.inttraCompanyId = hashKey;
    }

    @Override
    @DynamoDBAttribute(attributeName = "name")
    @JsonIgnore
    @DynamoDBRangeKey
    public String getSortKey() {
        return this.name;
    }

    @Override
    public void setSortKey(String sortKey) {
        this.name = sortKey;
    }

    @JsonIgnore
    @DynamoDBIgnore
    public boolean hasConditions() {
        return (this.conditionList != null && !this.conditionList.isEmpty());
    }

    @JsonIgnore
    @DynamoDBIgnore
    public boolean hasRange() {
        return (this.range1 != null || this.range2 != null);
    }

}
