package com.inttra.mercury.oceanschedules.dynamodb;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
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

import jakarta.ws.rs.core.GenericType;
import java.util.Date;

@DynamoDBTable(tableName = "os_realtime_cache")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBStream(StreamViewType.KEYS_ONLY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RealTimeCache<T> implements TimeToLive,DynamoHashKey<String> {


    @DynamoDBHashKey(attributeName = "cacheKey")
    private String hashKey;

    @DynamoDBAttribute
    private String carrierConfigName;


    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date writeDateTime;



    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;


    @DynamoDBAttribute
    private String inttraSchedules;

    @DynamoDBAttribute
    private String locked;

    private boolean readWriteError;


    @Override
    @JsonIgnore
    public String getHashKey() {
        return hashKey;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.hashKey = hashKey;
    }


}
