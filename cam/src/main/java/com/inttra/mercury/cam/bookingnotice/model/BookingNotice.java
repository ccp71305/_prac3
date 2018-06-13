package com.inttra.mercury.cam.bookingnotice.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperFieldModel;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTyped;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.core.converter.LocalDateTimeTypeConverter;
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
@DynamoDBTable(tableName = "bookingnotice")
@JsonIgnoreProperties(ignoreUnknown = true)
@EqualsAndHashCode(of = {"uniqueId"})
public class BookingNotice implements TenantSpecific, Versioned, Auditable {
    @DynamoDBHashKey
    private String uniqueId;
    private int globalParticipantId;
    private Integer bookerParticipantId;
    private String state;
    @DynamoDBTypeConverted(converter = LocalDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
    private LocalDateTime createdDateTimeUTC;
    private Carrier carrier;
    private List<Party> parties;
    @DynamoDBIndexHashKey(attributeName = "inttraReference", globalSecondaryIndexName = "globalInttraReference-index")
    private String inttraReference;
    private FirstMainCarriage firstMainCarriage;
    private LastMainCarriage lastMainCarriage;
    private List<Container> containers;
    private List<Reference> references;
    @DynamoDBVersionAttribute
    private Integer version;
    private String trackingId;
    @DynamoDBAttribute
    private Audit audit;
    private String freightForwarderReference;
    private String carrierBookingNumber;
    private boolean matched;
    private String source;

    @DynamoDBTyped(DynamoDBMapperFieldModel.DynamoDBAttributeType.L)
    private List<BookingEvent> bookingEvents;

    @DynamoDBIndexHashKey(attributeName = "freightForwarderReference", globalSecondaryIndexName = "globalFreightForwarderReference-index")
    public String getFreightForwarderReference() {
        return BookingNoticeUtil.getReference(this, ReferenceType.FFReferenceNumber).orElse(null);
    }

    @DynamoDBIndexHashKey(attributeName = "carrierBookingNumber", globalSecondaryIndexName = "globalCarrierBookingNumber-index")
    public String getCarrierBookingNumber() {
        return BookingNoticeUtil.getReference(this, ReferenceType.CarrierBookingNumber).orElse(null);
    }
}
