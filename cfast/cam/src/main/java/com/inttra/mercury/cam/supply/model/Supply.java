package com.inttra.mercury.cam.supply.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.OnSupplyMatchConfirmed;
import com.inttra.mercury.cam.bookingnotice.events.OnSupplyMatchReleased;
import com.inttra.mercury.cam.bookingnotice.events.OnSupplyMatched;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.TenantSpecific;
import com.inttra.mercury.cam.core.model.Versioned;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static java.util.Collections.emptyList;
import static org.apache.commons.lang3.ObjectUtils.defaultIfNull;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = Supply.TABLE_NAME)
public class Supply implements TenantSpecific, Versioned, Auditable,
        OnSupplyMatched, OnSupplyMatchConfirmed, OnSupplyMatchReleased {
    public static final String TABLE_NAME = "supply";

    public static final String HEADER_INDEX = "header-index";
    public static final String GLOBALPARTICIPANTID_INDEX = "globalParticipantId-index";

    @DynamoDBHashKey(attributeName = "uniqueId")
    private String uniqueId;

    @DynamoDBIndexHashKey(attributeName = "globalParticipantId", globalSecondaryIndexName = GLOBALPARTICIPANTID_INDEX)
    private int globalParticipantId;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = HEADER_INDEX)
    @JsonIgnore
    private String headerHashKey;

    /**
     * Represents year and week in format YYYYWW, e.g 201701, 201752
     */
    @DynamoDBIndexRangeKey(globalSecondaryIndexNames = {GLOBALPARTICIPANTID_INDEX, HEADER_INDEX})
    private int yearAndWeek;

    @DynamoDBAttribute
    private SupplyDetails details;

    @DynamoDBTypeConvertedEnum
    private RateType rateType;

    /**
     * Count of TEUs
     */
    @ContainerQuantity
    @DynamoDBAttribute
    private int teuQuantity;

    @DynamoDBIgnore
    public int getTeuAllocated() {
        if (allocations != null) {
            return allocations.stream()
                    .mapToInt(Allocation::getQuantity)
                    .sum();
        }
        return 0;
    }

    /**
     * Used if details.SupplyBy.PORT
     */
    @DynamoDBAttribute
    private Seaport port;

    @DynamoDBAttribute
    private Audit audit;

    @DynamoDBVersionAttribute
    private Integer version;

    @DynamoDBIgnore
    private List<Allocation> allocations;

    @DynamoDBIgnore
    public Integer getAllocatedQuantity() {
        if (allocations != null) {
            return allocations.stream()
                    .mapToInt(Allocation::getQuantity)
                    .sum();
        }
        return null;
    }

    public void setAllocatedQuantity(Integer allocatedQuantity) {
        // ignore
    }

    /**
     * Keeps list of ports of load for when supply is "by service"
     */
    @DynamoDBIgnore
    private List<Integer> portsOfLoad;

    @DynamoDBAttribute(attributeName = "bookings")
    private List<SupplyBooking> bookings;

    @DynamoDBIgnore
    public int getTeuBooked() {
        int allocationBookedTeuTotal = getAllocationBookedTeu();
        int supplyBookedTeuTotal = getSupplyBookedTeu();
        return allocationBookedTeuTotal + supplyBookedTeuTotal;
    }

    private int getSupplyBookedTeu() {
        List<SupplyBooking> supplyBookingsList = defaultIfNull(bookings, emptyList());
        return supplyBookingsList.stream()
                .mapToInt(SupplyBooking::getBookedTeu).sum();
    }

    private int getAllocationBookedTeu() {
        List<Allocation> allocationBookingsList = defaultIfNull(allocations, emptyList());

        return allocationBookingsList.stream()
                .mapToInt(Allocation::getBookedTeu).sum();
    }

    @Override
    public void onSupplyMatchConfirmed(BookingEvent.SupplyMatchConfirmed supplyMatchConfirmed) {
        if (bookings == null) {
            bookings = new ArrayList<>();
        }
        SupplyBooking supplyBooking = SupplyBooking.builder()
                .bookingRequestId(supplyMatchConfirmed.getParentBookingRequestId())
                .supplyId(supplyMatchConfirmed.getSupplyId())
                .fFReferenceNumber(supplyMatchConfirmed.getFreightForwarderReference())
                .bookedTeu(supplyMatchConfirmed.getBookedTeuQuantity())
                .build();
        bookings.removeIf(bookingToRemove -> Objects.equals(supplyBooking.getBookingRequestId(), bookingToRemove.getBookingRequestId()));
        bookings.add(supplyBooking);
    }

    @Override
    public void onSupplyMatched(BookingEvent.SupplyMatched supplyMatched) {
        if (bookings == null) {
            bookings = new ArrayList<>();
        }
        SupplyBooking supplyBooking = SupplyBooking.builder()
                .bookingRequestId(supplyMatched.getParentBookingRequestId())
                .supplyId(supplyMatched.getSupplyId())
                .fFReferenceNumber(supplyMatched.getFreightForwarderReference())
                .build();
        bookings.removeIf(bookingToRemove -> Objects.equals(supplyBooking.getBookingRequestId(), bookingToRemove.getBookingRequestId()));
        bookings.add(supplyBooking);
    }

    @Override
    public void onSupplyMatchReleased(BookingEvent.SupplyMatchReleased supplyMatchReleased) {
        if (bookings != null) {
            bookings.removeIf(bookingToRemove ->
                    Objects.equals(supplyMatchReleased.getParentBookingRequestId(), bookingToRemove.getBookingRequestId()));
        }
    }
}
