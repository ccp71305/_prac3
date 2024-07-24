package com.inttra.mercury.booking.bridge.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.model.StreamViewType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.bridge.dynamo.Expires;
import com.inttra.mercury.dynamo.annotation.DynamoDBStream;
import com.inttra.mercury.dynamo.converter.DateToEpochSecond;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@DynamoDBTable(tableName = "XlogDetail")
@Data
@Builder
@NoArgsConstructor
@DynamoDBStream(StreamViewType.KEYS_ONLY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class XlogDetail implements Expires, DynamoHashKey<String> {

    public static final String XLOG_ID_INDEX = "XLOG_ID_INDEX";
	
    @DynamoDBIgnore
    private String xlogId;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date createdDate;
	
	@DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    public XlogDetail(String xlogId, Date createdDate,Date expiresOn) {
        this.xlogId = xlogId;
        this.createdDate = createdDate;
		setExpiresOn(expiresOn);
    }

    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "xlogId")
    public String getHashKey() {
        return xlogId;
    }
	
		

    @Override
    public void setHashKey(String hashKey) {
        this.xlogId = hashKey;
    }
	
	 public Date getExpiresOn() {
        return this.expiresOn;
    }

    public void setExpiresOn(Date expiresOn) {
        // drop millisec precision
        expiresOn.setTime((expiresOn.getTime() / 1000) * 1000);
        this.expiresOn = expiresOn;
    }



}
