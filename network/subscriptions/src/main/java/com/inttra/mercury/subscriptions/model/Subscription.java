package com.inttra.mercury.subscriptions.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.DynamoCompositeId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = "subscription")
public class Subscription implements DynamoCompositeId<String> {

    @DynamoDBIgnore
    private SubscriptionId subscriptionId;

    @Valid
    @NotEmpty
    @DynamoDBAttribute(attributeName = "actions")
    private List<Action> actions;

    @Override
    @JsonIgnore
    @DynamoDBHashKey(attributeName = "inttraCompanyId_module")
    public String getHashKey() {
        return subscriptionId.getHashKey();
    }

    public void setHashKey(String hashKey) {
        if (subscriptionId == null) {
            subscriptionId = new SubscriptionId();
        }
        subscriptionId.setHashKey(hashKey);
    }

    @Override
    @JsonIgnore
    @DynamoDBRangeKey(attributeName = "contextCode")
    public String getSortKey() {
        return subscriptionId.getSortKey();
    }

    public void setSortKey(String sortKey) {
        if (subscriptionId == null) {
            subscriptionId = new SubscriptionId();
        }
        subscriptionId.setSortKey(sortKey);
    }
}
