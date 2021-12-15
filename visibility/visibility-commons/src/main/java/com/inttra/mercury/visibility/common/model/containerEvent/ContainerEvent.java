package com.inttra.mercury.visibility.common.model.containerEvent;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.converter.OffsetDateTimeTypeConverter;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.model.DateToEpochSecond;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.ContainerEventEnrichedPropertiesConverter;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.ContainerEventSubmissionConverter;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.MetaDataConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBTable(tableName = "container_events")
public class ContainerEvent implements DynamoHashKey<String> {
    public static final String CONTAINER_EVENTS_TABLE_NAME = "container_events";
    public static final String PRIMARY_KEY_PREFIX = "ce:";
    public static final String BK_REFERENCE_NUMBER_EQUIPMENT_IDENTIFIER_INDEX = "bkInttraReferenceNumber-equipmentIdentifier-index";
    public static final String BOOKING_NUMBER_INDEX = "bookingNumber-index";
    public static final String EQUIPMENT_IDENTIFIER_INDEX = "equipmentIdentifier-index";
    public static final String SI_REFERENCE_NUMBER_INDEX = "siInttraReferenceNumber-index";
    public static final String BL_NUMBER_INDEX = "blNumber-index";

    @DynamoDBHashKey(attributeName = "id")
    private String hashKey;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = ContainerEventSubmissionConverter.class)
    private ContainerEventSubmission containerEventSubmission;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = ContainerEventEnrichedPropertiesConverter.class)
    private ContainerEventEnrichedProperties enrichedProperties;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime lastModifiedDateUtc;

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime createdDate;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = BOOKING_NUMBER_INDEX)
    private String bookingNumber;
    public void setBookingNumber(String bookingNumber) {
        if (bookingNumber != null) {
            this.bookingNumber = bookingNumber.toUpperCase();
        } else {
            this.bookingNumber = null;
        }
    }

    @DynamoDBIndexHashKey(globalSecondaryIndexName = BL_NUMBER_INDEX, attributeName = "blNumber")
    private String billOfLading;
    public void setBillOfLading(String billOfLading) {
        if (billOfLading != null) {
            this.billOfLading = billOfLading.toUpperCase();
        } else {
            this.billOfLading = null;
        }
    }

    @DynamoDBIndexRangeKey(globalSecondaryIndexName = BK_REFERENCE_NUMBER_EQUIPMENT_IDENTIFIER_INDEX)
    @DynamoDBIndexHashKey(globalSecondaryIndexName = EQUIPMENT_IDENTIFIER_INDEX)
    private String equipmentIdentifier;
    public void setEquipmentIdentifier(String equipmentIdentifier) {
        if (equipmentIdentifier != null) {
            this.equipmentIdentifier = equipmentIdentifier.toUpperCase();
        } else {
            this.equipmentIdentifier = null;
        }
    }

    @DynamoDBIndexHashKey(globalSecondaryIndexName = BK_REFERENCE_NUMBER_EQUIPMENT_IDENTIFIER_INDEX)
    private String bkInttraReferenceNumber;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = SI_REFERENCE_NUMBER_INDEX)
    private String siInttraReferenceNumber;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = MetaDataConverter.class)
    private MetaData metaData;
}
