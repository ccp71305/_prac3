package com.inttra.mercury.booking.model;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.util.Date;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEpochDate;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.Auditable;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.booking.dynamodb.Versioned;
import com.inttra.mercury.util.CollectionSupport;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@DynamoDBTable(tableName = "Booking")
@Data
@NoArgsConstructor
public class Booking implements Versioned, Auditable, Expires {

  public static final String CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX =
          "carrierId_carrierReferenceNumber";

  public static final String BOOKER_ID_SHIPMENT_ID_INDEX = "bookerId_shipmentId";

  @NotNull
  @Min(1)
  @Max(35)
  @DynamoDBHashKey
  private String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");

  @DynamoDBVersionAttribute private Integer version;

  @DynamoDBAttribute private Audit audit;

  @DynamoDBAttribute private String parentBookingId;

  @DynamoDBIndexHashKey(globalSecondaryIndexName = CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
  private String carrierId;

  @DynamoDBAttribute private String shipperId;

  @DynamoDBAttribute private String forwarderId;

  @DynamoDBIndexHashKey(globalSecondaryIndexName = BOOKER_ID_SHIPMENT_ID_INDEX)
  private String bookerId;

  @DynamoDBIndexRangeKey(globalSecondaryIndexName = BOOKER_ID_SHIPMENT_ID_INDEX)
  private String shipmentId;

  @DynamoDBIndexRangeKey(globalSecondaryIndexName = CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
  private String carrierReferenceNumber;

  @DynamoDBAttribute @DynamoDBTypeConvertedEnum private BookingState state;

  @DynamoDBAttribute @DynamoDBTypeConvertedEpochDate private Date expiresOn;

  public Set<String> calcCarrierCounterParties() {
    return CollectionSupport.list(getShipperId(), getForwarderId())
            .stream()
            .filter(x -> x != null)
            .collect(Collectors.toSet());
  }

}
