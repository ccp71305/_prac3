package com.inttra.mercury.cam.contract.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.core.converter.LocalDateTypeConverter;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Versioned;
import io.dropwizard.validation.ValidationMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static com.amazonaws.util.StringUtils.trim;
import static com.amazonaws.util.StringUtils.upperCase;
import static com.inttra.mercury.cam.contract.model.Contract.TABLE_NAME;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = TABLE_NAME)
public class Contract implements Versioned, Auditable {

    public static final String TABLE_NAME = "contract";

    @DynamoDBHashKey(attributeName = "uniqueId")
    private String uniqueId;

    @DynamoDBIndexHashKey(attributeName = "globalParticipantId", globalSecondaryIndexName = "globalParticipantId-index")
    private int globalParticipantId;

    @NotNull
    @DynamoDBAttribute(attributeName = "carrierParticipantId")
    private Integer carrierParticipantId;

    @NotEmpty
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

    @DynamoDBAttribute(attributeName = "comments")
    private String comments;

    @DynamoDBAttribute
    private Audit audit;

    @Valid
    @NotEmpty
    @DynamoDBAttribute(attributeName = "commitments")
    private List<Commitment> commitments;

    @Valid
    @DynamoDBAttribute(attributeName = "bookings")
    private List<Booking> bookings;

    @DynamoDBIgnore
    @JsonGetter("totalBookedTeu")
    protected Double totalBookedTeu(){
        if(this.bookings == null)
            return 0d;
        return bookings.stream().mapToDouble(Booking::getBookedTeu).sum();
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

    @DynamoDBIgnore
    public boolean isActive() {
        final LocalDate now = LocalDate.now();
        return (effectiveFrom == null && effectiveUntil == null)
                || !(now.isBefore(effectiveFrom) || now.isAfter(effectiveUntil));
    }

    @ValidationMethod(message = "Incorrect effectiveFrom date. Should be in (-2 years, +3 years) range.")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isEffectiveFromValid() {
        if (effectiveFrom != null) {
            final LocalDate now = LocalDate.now();
            final LocalDate startDateBoundary = now.minus(2, ChronoUnit.YEARS);
            final LocalDate endDateBoundary = now.plus(3, ChronoUnit.YEARS);

            return (effectiveFrom.isEqual(startDateBoundary) || effectiveFrom.isAfter(startDateBoundary))
                    && (effectiveFrom.isBefore(endDateBoundary) || effectiveFrom.isEqual(endDateBoundary));
        }
        return true;
    }

    @ValidationMethod(message = "Incorrect effectiveUntil date. Should be in (effectiveFrom, +3 years) range.")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isEffectiveUntilValid() {
        if (effectiveFrom != null && effectiveUntil != null) {
            final LocalDate startDateBoundary = effectiveFrom;
            final LocalDate endDateBoundary = effectiveFrom.plus(3, ChronoUnit.YEARS);

            return effectiveUntil.isAfter(startDateBoundary)
                    && (effectiveUntil.isBefore(endDateBoundary) || effectiveUntil.isEqual(endDateBoundary));
        }
        return true;
    }

    @ValidationMethod(message = "Both effectiveFrom and effectiveUntil dates must be present or none of them.")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isEffectiveDateFromAndUntilPresent() {
        return (effectiveFrom != null) == (effectiveUntil != null);
    }

    @ValidationMethod(message = "Contract could contain only one term with type FAK.")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isCommitmentListWithMaxOneFAK() {
        if (commitments != null && !commitments.isEmpty()) {
            final long fakTypeCount = commitments.stream()
                    .map(Commitment::getRateType)
                    .filter(rateType -> RateType.FAK == rateType)
                    .count();
            return fakTypeCount <= 1;
        }
        return true;
    }

    @ValidationMethod(message = "A named account cannot appear in multiple account terms.")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isCommitmentListWithDistinctAccounts() {
        return commitments == null ||
                commitments.isEmpty() ||
                commitments.stream()
                        .map(Commitment::getAccountKey)
                        .filter(StringUtils::isNotBlank)
                        .allMatch(new HashSet<>()::add);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Contract)) return false;

        Contract contract = (Contract) o;

        return this.constructPrimaryKey().equals(contract.constructPrimaryKey());
    }

    @Override
    public int hashCode() {
        return this.constructPrimaryKey().hashCode();
    }
}
