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
public class CargoVisibilitySubscription implements DynamoHashKey<String> {

    public static final String BOOKING_NUMBER_CARRIER_SCAC_INDEX = "bookingNumber-carrierScac-index";
    public static final String BILL_OF_LADING_CARRIER_SCAC_INDEX = "billOfLading-carrierScac-index";
    public static final String SUBSCRIPTION_REFERENCE_INDEX = "subscriptionReference-index";

    @DynamoDBHashKey(attributeName = "id")
    private String hashKey;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBAttribute
    private Date createdOn;

    @DynamoDBAttribute
    private Date modifiedOn;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = BOOKING_NUMBER_CARRIER_SCAC_INDEX)
    private String carrierBookingNumber;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = BILL_OF_LADING_CARRIER_SCAC_INDEX)
    private String billOfLadingNumber;

    @DynamoDBTypeConvertedEnum
    private SubscriptionState state;

    @DynamoDBTypeConvertedEnum
    private SubscriptionSource type;

    @DynamoDBTypeConvertedEnum
    private ClientType clientType;

    private String callbackAddress;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = SUBSCRIPTION_REFERENCE_INDEX)
    private String subscriptionReference;

    @DynamoDBIndexRangeKey(globalSecondaryIndexNames = {BOOKING_NUMBER_CARRIER_SCAC_INDEX, BILL_OF_LADING_CARRIER_SCAC_INDEX})
    private String carrierScac;

    private String carrierName;

    private String carrierIntttraId;

    private String originUNLOC;

    private String destinationUNLOC;

    private boolean enableLocationTracking;

    private String serviceType;

    private List<Reference> references;

    private List<TransportLeg> transportLegs;

    private Set<String> requestedRecipients;

    private List<String> responseReason;

    @DynamoDBIgnore
    public static void sortByModifiedOnDesc(List<CargoVisibilitySubscription> subscriptions) {
        if (subscriptions == null || subscriptions.size() < 2) return;
        subscriptions.sort(Comparator.comparing(
                CargoVisibilitySubscription::getModifiedOn,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
    }
}
