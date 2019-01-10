package com.inttra.mercury.cam.allocation.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.OnAllocationMatchConfirmed;
import com.inttra.mercury.cam.bookingnotice.events.OnAllocationMatchReleased;
import com.inttra.mercury.cam.bookingnotice.events.OnAllocationMatched;
import com.inttra.mercury.cam.contract.model.AllocationBooking;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import com.inttra.mercury.cam.core.model.TenantSpecific;
import com.inttra.mercury.cam.core.model.TypedEntity;
import com.inttra.mercury.cam.core.model.Versioned;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import com.inttra.mercury.cam.forecast.model.Forecast;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.toList;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
@EqualsAndHashCode(of = {"supplyId", "forecastId"})
@DynamoDBTable(tableName = Forecast.TABLE_NAME)
@JsonIgnoreProperties({"distinguishedName", "entityType"})
public class Allocation implements Auditable, TenantSpecific, TypedEntity, Versioned,
        OnAllocationMatched, OnAllocationMatchConfirmed, OnAllocationMatchReleased {

    private String allocationId;

    @DynamoDBIndexHashKey(attributeName = "supplyId", globalSecondaryIndexName = "supplyId-index")
    private String supplyId;

    @DynamoDBHashKey(attributeName = "uniqueId")
    private String forecastId;

    private int quantity;

    private Audit audit;

    @DynamoDBVersionAttribute
    private Integer version;

    private List<AllocationBooking> bookings;

    @JsonIgnore
    private int bookedTeuOld; //for backward compatibility

    @DynamoDBAttribute
    public int getBookedTeu() {
        if (bookings == null) {
            return bookedTeuOld;
        }
        return bookings.stream()
                .mapToInt(AllocationBooking::getBookedTeu)
                .sum();
    }

    public void setBookedTeu(int bookedTeu) {
        if (bookings == null) {
            this.bookedTeuOld = bookedTeu;
        }
    }

    public List<String> getFFReferenceNumbers() {
        if (bookings == null) {
            return null;
        }
        return bookings.stream()
                .map(AllocationBooking::getFFReferenceNumber)
                .filter(Objects::nonNull)
                .distinct()
                .collect(toList());
    }

    public void setFFReferenceNumbers(List<String> any) {
        //ignore
    }

    /**
     * Attributes used for index
     */
    @DynamoDBIndexHashKey(attributeName = "globalParticipantId", globalSecondaryIndexName = Forecast.GLOBALPARTICIPANTID_INDEX)
    private int globalParticipantId;

    @ValidYearAndWeek
    @DynamoDBIndexRangeKey(attributeName = "yearAndWeek",
            globalSecondaryIndexNames = {Forecast.GLOBALPARTICIPANTID_INDEX, Forecast.HEADER_INDEX})
    private int yearAndWeek;

    @DynamoDBRangeKey
    private String distinguishedName;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = Forecast.HEADER_INDEX)
    @JsonIgnore
    private String headerHashKey;

    public String getDistinguishedName() {
        if (distinguishedName != null) {
            return distinguishedName;
        } else {
            if (supplyId == null) {
                throw new RuntimeException("supplyId should not be null");
            }
            return getSortKey(supplyId);
        }
    }

    public static String getSortKey(String supplyId) {
        return TypedEntity.ALLOCATION_ENTITY_TYPE + "_" + supplyId;
    }

    public void setDistinguishedName(String distinguishedName) {
        this.distinguishedName = distinguishedName;
    }

    @Override
    public void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched) {
        AllocationBooking allocationBooking = AllocationBooking.builder()
                .matchId(allocationMatched.getUniqueMatchId())
                .allocationId(allocationMatched.getAllocationId())
                .bookingRequestId(allocationMatched.getParentBookingRequestId())
                .build();

        if (bookings == null) {
            bookings = new ArrayList<>();
        }
        bookings.removeIf(oldBooking -> allocationBooking.getMatchId().equals(oldBooking.getMatchId()));
        bookings.add(allocationBooking);
    }

    @Override
    public void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
        AllocationBooking allocationBooking = AllocationBooking.builder()
                .matchId(allocationMatchConfirmed.getUniqueMatchId())
                .allocationId(allocationMatchConfirmed.getAllocationId())
                .bookingRequestId(allocationMatchConfirmed.getParentBookingRequestId())
                .bookedTeu(allocationMatchConfirmed.getBookedTeuQuantity())
                .fFReferenceNumber(allocationMatchConfirmed.getFreightForwarderReference())
                .build();

        if (bookings == null) {
            bookings = new ArrayList<>();
        }
        bookings.removeIf(oldBooking -> allocationBooking.getMatchId().equals(oldBooking.getMatchId()));
        bookings.add(allocationBooking);
    }

    @Override
    public void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
        if (bookings != null) {
            bookings.removeIf(releasedBooking -> allocationMatchReleased.getUniqueMatchId().equals(releasedBooking.getMatchId()));
        }
    }
}
