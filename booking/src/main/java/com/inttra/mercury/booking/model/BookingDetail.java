package com.inttra.mercury.booking.model;

import java.util.Date;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEpochDate;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.ContractTypeConverter;
import com.inttra.mercury.booking.dynamodb.Auditable;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.booking.dynamodb.Versioned;
import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = "BookingDetail")
@Data
@NoArgsConstructor
public class BookingDetail implements Versioned, Auditable, Expires {

  @DynamoDBHashKey
  private String bookingId;

  @DynamoDBVersionAttribute
  private Integer version;

  @DynamoDBAttribute private Audit audit;

  @DynamoDBRangeKey private Integer sequenceNumber;

  @DynamoDBAttribute
  @DynamoDBTypeConverted(converter = ContractTypeConverter.class)
  private Object payload;

  @DynamoDBAttribute @DynamoDBTypeConvertedEpochDate private Date expiresOn;

  public BookingDetail(Integer version, Date expiresOn) {
    this.version = version;
    this.expiresOn = expiresOn;
  }
}
