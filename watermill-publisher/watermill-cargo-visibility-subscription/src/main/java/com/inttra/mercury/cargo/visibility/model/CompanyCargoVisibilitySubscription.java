package com.inttra.mercury.cargo.visibility.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.dynamo.converter.DateToEpochSecond;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@DynamoDBTable(tableName = "CargoVisibilitySubscription")
public class CompanyCargoVisibilitySubscription implements DynamoHashKey<String> {

    public static final String BOOKING_NUMBER_CARRIER_SCAC_INDEX = "bookingNumber-carrierScac-index";
    public static final String SUBSCRIPTION_REFERENCE_INDEX = "subscriptionReference-index";

    @DynamoDBHashKey(attributeName = "id")
    private String hashKey;

   private String companyId;

   private List<String> subscriptions;
}
