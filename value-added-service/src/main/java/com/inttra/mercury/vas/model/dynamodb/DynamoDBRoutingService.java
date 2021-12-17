package com.inttra.mercury.vas.model.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.converter.DateToEpochSecond;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.vas.dynamodb.CarrierResponseConverter;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@DynamoDBTable(tableName = DynamoDBValueAddedService.TABLE_NAME)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class DynamoDBRoutingService  implements DynamoHashKey<String> {

    @DynamoDBHashKey(attributeName = DynamoDBValueAddedService.PRIMARY_KEY_ATTRIBUTE)
    private String hashKey;

    @DynamoDBAttribute
    private String scacCode;

    @DynamoDBTypeConverted(converter = CarrierResponseConverter.class)
    private Object carrierResponse;

    @DynamoDBTypeConverted(converter = CarrierResponseConverter.class)
    private RoutingsResponse inttraResponse;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = DynamoDBValueAddedService.BOOKING_NUMBER_INDEX)
    private String bookingNumber;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBAttribute
    private Audit audit;
}
