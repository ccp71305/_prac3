package com.inttra.mercury.cam.bookingnotice.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperFieldModel;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTyped;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.core.converter.LocalDateTimeConverters;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import com.inttra.mercury.cam.core.model.TenantSpecific;
import com.inttra.mercury.cam.core.model.Versioned;
import com.inttra.mercury.cam.redshift.model.ReferenceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(exclude = {"bookingEvents"})
@DynamoDBTable(tableName = "bookingnotice_v2")
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingNotice implements TenantSpecific, Versioned, Auditable {
    public static final String EXCEPTIONS_INDEX = "exceptions-index";
    public static final String INTTRA_REFERENCE_INDEX = "globalInttraReference-index";
    public static final String FREIGHT_FORWARDER_REFERENCE_INDEX = "globalFreightForwarderReference-index";
    public static final String CARRIER_BOOKING_NUMBER_INDEX = "globalCarrierBookingNumber-index";
    public static final String TRACKING_ID_INDEX = "trackingId-index";

    @DynamoDBHashKey
    private String uniqueId;

    private int globalParticipantId;
    private Integer bookerParticipantId;

    private String state;
    private String source;

    @DynamoDBIndexHashKey(attributeName = "trackingId", globalSecondaryIndexName = TRACKING_ID_INDEX)
    private String trackingId;

    @DynamoDBTypeConverted(converter = LocalDateTimeConverters.ExternalBookingTimeConverter.class)
    private LocalDateTime createdDateTimeUTC;

    private Carrier carrier;
    private List<Party> parties;
    private FirstMainCarriage firstMainCarriage;
    private LastMainCarriage lastMainCarriage;
    private List<Container> containers;
    private List<Reference> references;

    private boolean isException = true;
    private boolean isDismissed = false;

    @DynamoDBVersionAttribute
    private Integer version;

    @DynamoDBAttribute
    private Audit audit;

    @JsonIgnore
    @DynamoDBIndexHashKey(globalSecondaryIndexName = EXCEPTIONS_INDEX)
    private String exceptionsIndexHashKey;

    @DynamoDBTypeConverted(converter = LocalDateTimeConverters.OptionalTimeTypeConverter.class)
    @DynamoDBIndexRangeKey(attributeName = "submittedDateUtc", globalSecondaryIndexName = EXCEPTIONS_INDEX)
    @JsonIgnore
    public LocalDateTime getSubmittedDateUtc() {
        return audit.getCreatedDateUtc();
    }

    public void setSubmittedDateUtc(LocalDateTime localDateTime) {
        //ignore
    }

    private String freightForwarderReference;
    @DynamoDBIndexHashKey(attributeName = "inttraReference", globalSecondaryIndexName = INTTRA_REFERENCE_INDEX)
    private String inttraReference;
    private String carrierBookingNumber;

    @DynamoDBIndexHashKey(attributeName = "freightForwarderReference", globalSecondaryIndexName = FREIGHT_FORWARDER_REFERENCE_INDEX)
    public String getFreightForwarderReference() {
        return BookingNoticeUtil.getReference(this, ReferenceType.FFReferenceNumber).orElse(null);
    }

    @DynamoDBIndexHashKey(attributeName = "carrierBookingNumber", globalSecondaryIndexName = CARRIER_BOOKING_NUMBER_INDEX)
    public String getCarrierBookingNumber() {
        return BookingNoticeUtil.getReference(this, ReferenceType.CarrierBookingNumber).orElse(null);
    }

    @JsonIgnore
    @DynamoDBIgnore
    public String getContractNumber() {
        return BookingNoticeUtil.getReference(this, ReferenceType.CarrierContractNumber).orElse(null);
    }

    @DynamoDBTyped(DynamoDBMapperFieldModel.DynamoDBAttributeType.L)
    private List<BookingEvent> bookingEvents;
}
