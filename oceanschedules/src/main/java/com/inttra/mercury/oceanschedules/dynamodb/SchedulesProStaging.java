package com.inttra.mercury.oceanschedules.dynamodb;


import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.amazonaws.services.dynamodbv2.model.StreamViewType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.annotation.DynamoDBStream;
import com.inttra.mercury.dynamo.converter.DateToEpochSecond;
import com.inttra.mercury.dynamo.respository.TimeToLive;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@DynamoDBTable(tableName = "schedules_pro_staging_null_test")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBStream(StreamViewType.KEYS_ONLY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SchedulesProStaging<T> implements TimeToLive, DynamoHashKey<String> {


    @DynamoDBHashKey(attributeName = "scac")
    private String scac;

    @DynamoDBRangeKey(attributeName = "portPairIndicator")
    private String portPairIndicator;

    @DynamoDBAttribute
    @DynamoDBIndexHashKey(globalSecondaryIndexName = "schedules_pro_source_index")
    private String scheduleSource;

    @DynamoDBAttribute
    private String scheduleJson;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date lastUpdated;


    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;


    @Override
    @JsonIgnore
    public String getHashKey() {
        return scac;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.scac = hashKey;
    }


}
