package com.inttra.mercury.cam.contract.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.OnAllocationMatchConfirmed;
import com.inttra.mercury.cam.bookingnotice.events.OnAllocationMatchReleased;
import com.inttra.mercury.cam.bookingnotice.events.OnSupplyMatchConfirmed;
import com.inttra.mercury.cam.bookingnotice.events.OnSupplyMatchReleased;
import com.inttra.mercury.cam.core.converter.LocalDateTypeConverter;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.TenantSpecific;
import com.inttra.mercury.cam.core.model.Versioned;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBooking;
import io.dropwizard.validation.ValidationMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.amazonaws.util.StringUtils.trim;
import static com.amazonaws.util.StringUtils.upperCase;
import static com.inttra.mercury.cam.contract.model.Contract.TABLE_NAME;
import static java.util.Collections.emptyList;
import static org.apache.commons.lang3.ObjectUtils.defaultIfNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@DynamoDBTable(tableName = TABLE_NAME)
public class Contract implements TenantSpecific, Versioned, Auditable,
        OnAllocationMatchReleased, OnAllocationMatchConfirmed,
        OnSupplyMatchReleased, OnSupplyMatchConfirmed {
    public static final String TABLE_NAME = "contract";
    public static final String CONTRACT_NUMBER_PATTERN = "[a-zA-Z0-9_. /-]{0,1024}";

    @DynamoDBHashKey(attributeName = "uniqueId")
    private String uniqueId;

    @DynamoDBIndexHashKey(attributeName = "globalParticipantId", globalSecondaryIndexName = "globalParticipantId-index")
    private int globalParticipantId;

    @NotNull
    @DynamoDBAttribute(attributeName = "carrierParticipantId")
    private Integer carrierParticipantId;

    @NotBlank
    @Pattern(regexp = CONTRACT_NUMBER_PATTERN)
    @DynamoDBAttribute(attributeName = "contractNumber")
    private String contractNumber;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @DynamoDBAttribute(attributeName = "effectiveFrom")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @DynamoDBAttribute(attributeName = "effectiveUntil")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveUntil;

    @DynamoDBAttribute(attributeName = "carrierName")
    private String carrierName;

    @NotNull
    @DynamoDBTypeConvertedEnum
    private MqcType mqcType;

    @DynamoDBAttribute
    @Min(ContainerQuantity.MIN)
    private Integer contractLevelMqcs;

    @DynamoDBAttribute(attributeName = "comments")
    private String comments;

    @DynamoDBAttribute
    private Audit audit;

    @Valid
    @NotEmpty
    @DynamoDBAttribute(attributeName = "commitments")
    private List<Commitment> commitments;

    @DynamoDBAttribute(attributeName = "bookings")
    private List<AllocationBooking> bookings;

    @DynamoDBAttribute(attributeName = "supplyBookings")
    private List<SupplyBooking> supplyBookings;

    @DynamoDBIgnore
    @JsonGetter("totalBookedTeu")
    public int totalBookedTeu() {
        List<AllocationBooking> allocationBookingsList = defaultIfNull(bookings, emptyList());
        List<SupplyBooking> supplyBookingsList = defaultIfNull(supplyBookings, emptyList());

        int allocationBookedTeuTotal = allocationBookingsList.stream()
                .mapToInt(AllocationBooking::getBookedTeu).sum();

        int supplyBookedTeuTotal = supplyBookingsList.stream()
                .mapToInt(SupplyBooking::getBookedTeu).sum();

        return allocationBookedTeuTotal + supplyBookedTeuTotal;
    }

    @DynamoDBVersionAttribute
    private Integer version;

    @DynamoDBIgnore
    private boolean associationExists;

    public String constructPrimaryKey() {
        return Contract.constructPrimaryKey(globalParticipantId, contractNumber, effectiveFrom, effectiveUntil);
    }

    public static String constructPrimaryKey(Integer globalParticipantId, String contractNumber, LocalDate effectiveFrom, LocalDate effectiveUntil) {
        return globalParticipantId + "|"
                + trim(upperCase(contractNumber)) + "|"
                + (effectiveFrom == null ? "" : effectiveFrom.toEpochDay()) + "|"
                + (effectiveUntil == null ? "" : effectiveUntil.toEpochDay());
    }


    public static Optional<LocalDate> getEffectiveFrom(String uniqueId) {
        if (uniqueId == null) {
            return Optional.empty();
        }
        String[] parts = uniqueId.split("\\|");
        if (parts.length > 2) {
            String epochDaysFrom = parts[2];
            if (StringUtils.isNotBlank(epochDaysFrom)) {
                LocalDate localDate = LocalDate.ofEpochDay(Integer.valueOf(epochDaysFrom));
                return Optional.of(localDate);
            }
        }
        return Optional.empty();
    }

    public static Optional<LocalDate> getEffectiveUntil(String uniqueId) {
        if (uniqueId == null) {
            return Optional.empty();
        }
        String[] parts = uniqueId.split("\\|");
        if (parts.length > 3) {
            String epochDaysTo = parts[3];
            if (StringUtils.isNotBlank(epochDaysTo)) {
                LocalDate localDate = LocalDate.ofEpochDay(Integer.valueOf(epochDaysTo));
                return Optional.of(localDate);
            }
        }
        return Optional.empty();
    }

    @ValidationMethod(message = "Effective Until cannot occur sooner than Effective From.")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isEffectiveDateOrderValid() {
        return effectiveFrom == null || effectiveUntil == null ||
                effectiveFrom.isBefore(effectiveUntil);
    }

    @ValidationMethod(message = "Effective Until cannot be blank when Effective From is present.")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isEffectiveUntilDatePresent() {
        return !(effectiveFrom != null && effectiveUntil == null);
    }

    @ValidationMethod(message = "Effective From cannot be blank when Effective Until is present.")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isEffectiveFromDatePresent() {
        return !(effectiveUntil != null && effectiveFrom == null);
    }

    @ValidationMethod(message = "A contract can contain only one FAK term.")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isCommitmentListWithOnlyOneFak() {
        if (commitments != null && !commitments.isEmpty()) {
            final long fakTypeCount = commitments.stream()
                    .filter(Objects::nonNull)
                    .map(Commitment::getRateType)
                    .filter(rateType -> rateType == RateType.FAK)
                    .count();
            return fakTypeCount <= 1;
        }
        return true;
    }

    @ValidationMethod(message = "A named account cannot appear multiple times in a contract.")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isCommitmentListWithDistinctAccounts() {
        return commitments == null || commitments.stream()
                .filter(Objects::nonNull)
                .map(Commitment::getAccounts)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .filter(Objects::nonNull)
                .map(Account::getKey)
                .filter(StringUtils::isNotBlank)
                .allMatch(new HashSet<>()::add);
    }

    @ValidationMethod(message = "Commitments cannot contain null.")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isCommitmentListWithoutNulls() {
        return commitments == null || commitments.stream().allMatch(Objects::nonNull);
    }

    @ValidationMethod(message = "Contract data must contain either a Contract MQC or a Term MQC.")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isMqcValid() {
        if (mqcType == MqcType.CONTRACT) {
            return contractLevelMqcs != null;
        } else if (mqcType == MqcType.TERM) {
            return commitments != null && commitments.stream()
                    .filter(Objects::nonNull).allMatch(commitment -> commitment.getMqcsInTEUs() != null);
        }
        return true;
    }

    public void onAllocationDeleted(Allocation allocation) {
        if (getBookings() != null) {
            getBookings().removeIf(booking ->
                    Objects.equals(booking.getAllocationId(), allocation.getAllocationId()));
        }
    }

    public void onSupplyDeleted(Supply supply) {
        if (getSupplyBookings() != null) {
            getSupplyBookings().removeIf(booking ->
                    Objects.equals(booking.getSupplyId(), supply.getUniqueId()));
        }
    }

    @Override
    public void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
        final AllocationBooking allocationBooking = AllocationBooking.builder()
                .matchId(allocationMatchConfirmed.getUniqueMatchId())
                .allocationId(allocationMatchConfirmed.getAllocationId())
                .bookingRequestId(allocationMatchConfirmed.getParentBookingRequestId())
                .bookedTeu(allocationMatchConfirmed.getBookedTeuQuantity())
                .fFReferenceNumber(allocationMatchConfirmed.getFreightForwarderReference())
                .build();

        if (bookings == null) {
            bookings = new ArrayList<>();
        }
        bookings.removeIf(oldBooking -> allocationMatchConfirmed.getUniqueMatchId().equals(oldBooking.getMatchId()));
        bookings.add(allocationBooking);
    }

    @Override
    public void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
        if (bookings != null) {
            bookings.removeIf(oldBooking -> allocationMatchReleased.getUniqueMatchId().equals(oldBooking.getMatchId()));
        }
    }

    @Override
    public void onSupplyMatchConfirmed(BookingEvent.SupplyMatchConfirmed supplyMatchConfirmed) {
        final SupplyBooking supplyBooking = SupplyBooking.builder()
                .supplyId(supplyMatchConfirmed.getSupplyId())
                .bookingRequestId(supplyMatchConfirmed.getParentBookingRequestId())
                .bookedTeu(supplyMatchConfirmed.getBookedTeuQuantity())
                .fFReferenceNumber(supplyMatchConfirmed.getFreightForwarderReference())
                .build();

        if (supplyBookings == null) {
            supplyBookings = new ArrayList<>();
        }
        supplyBookings.removeIf(oldBooking -> supplyMatchConfirmed.getParentBookingRequestId().equals(oldBooking.getBookingRequestId()));
        supplyBookings.add(supplyBooking);
    }

    @Override
    public void onSupplyMatchReleased(BookingEvent.SupplyMatchReleased supplyMatchReleased) {
        if (supplyBookings != null) {
            supplyBookings.removeIf(oldBooking -> supplyMatchReleased.getParentBookingRequestId().equals(oldBooking.getBookingRequestId()));
        }
    }
}
