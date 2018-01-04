package com.inttra.mercury.booking.model;

import java.util.Date;

import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.inttra.mercury.booking.dynamodb.*;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = "BookingDetail")
@Data
@NoArgsConstructor
public class BookingDetail implements Versioned, Auditable, Expires {

  @DynamoDBHashKey private String bookingId;

  @DynamoDBVersionAttribute private Integer version;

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
