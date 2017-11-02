package com.inttra.mercury.cam.contract.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.core.converter.LocalDateTypeConverter;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Versioned;
import io.dropwizard.validation.ValidationMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@EqualsAndHashCode(of = {"globalParticipantId", "contractNumber", "effectiveFrom", "effectiveUntil"})
@DynamoDBTable(tableName = "CAM_CONTRACT")
public class Contract implements Versioned, Auditable {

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

    @DynamoDBVersionAttribute
    private Integer version;

    @DynamoDBAttribute(attributeName = "allocations")
    private List<Allocation> allocations;

    public static String constructPrimaryKey(Integer globalParticipantId, String contractNumber, LocalDate effectiveFrom, LocalDate effectiveUntil) {
        return globalParticipantId + "|"
                + contractNumber + "|"
                + (effectiveFrom == null ? "" : effectiveFrom.toEpochDay()) + "|"
                + (effectiveUntil == null ? "" : effectiveUntil.toEpochDay());
    }

    public static String constructPrimaryKey(Contract contract) {
        return constructPrimaryKey(contract.getGlobalParticipantId(), contract.getContractNumber(), contract.getEffectiveFrom(), contract.getEffectiveUntil());
    }

    public String constructPrimaryKey() {
        return Contract.constructPrimaryKey(globalParticipantId, contractNumber, effectiveFrom, effectiveUntil);
    }

    @DynamoDBIgnore
    public boolean isActive(){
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

    @ValidationMethod(message = "Contract could contain only one commitment with type FAK")
    @JsonIgnore
    @DynamoDBIgnore
    public boolean isCommitmentListValid() {
        if (commitments != null && !commitments.isEmpty()) {
            final long fakTypeCount = commitments.stream()
                    .map(Commitment::getRateType)
                    .filter(rateType -> RateType.FAK == rateType)
                    .count();
            return fakTypeCount <= 1;
        }
        return true;
    }
}
