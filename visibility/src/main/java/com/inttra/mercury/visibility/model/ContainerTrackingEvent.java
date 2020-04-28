package com.inttra.mercury.visibility.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@DynamoDBTable(tableName = "container_events")
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContainerTrackingEvent implements DynamoHashKey<String> {
    public static final String CONTAINER_EVENTS_TABLE_NAME = "container_events";
    public static final String BK_REFERENCE_NUMBER_EQUIPMENT_IDENTIFIER_INDEX = "bkInttraReferenceNumber-equipmentIdentifier-index";
    public static final String BOOKING_NUMBER_INDEX = "bookingNumber-index";
    public static final String EQUIPMENT_IDENTIFIER_INDEX = "equipmentIdentifier-index";
    public static final String SI_REFERENCE_NUMBER_INDEX = "siInttraReferenceNumber-index";
    public static final String BL_NUMBER_INDEX = "blNumber-index";

    @DynamoDBHashKey(attributeName = "id")
    private String hashKey;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = BOOKING_NUMBER_INDEX)
    private String bookingNumber;

    @DynamoDBAttribute(attributeName = "blNumber")
    private String billOfLading;

    private String carrierId;

    @DynamoDBIndexRangeKey(globalSecondaryIndexName = BK_REFERENCE_NUMBER_EQUIPMENT_IDENTIFIER_INDEX)
    @DynamoDBIndexHashKey(globalSecondaryIndexName = EQUIPMENT_IDENTIFIER_INDEX)
    private String equipmentIdentifier;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = BK_REFERENCE_NUMBER_EQUIPMENT_IDENTIFIER_INDEX)
    private String bkInttraReferenceNumber;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = SI_REFERENCE_NUMBER_INDEX)
    private String siInttraReferenceNumber;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = BL_NUMBER_INDEX)
    private String blNumber;

    private EnrichedAttributes enrichedAttributes;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = ContainerTrackingEventMessageConverter.class)
    private ExportSEPartInt message;

    public void setExpiresOn(Date expiresOn) {
        // drop millisec precision
        this.expiresOn = new Date((expiresOn.getTime() / 1000) * 1000);
    }
}
