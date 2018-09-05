package com.inttra.mercury.cfast.ddbmodel;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.amazonaws.util.StringUtils.trim;
import static com.amazonaws.util.StringUtils.upperCase;
import static com.inttra.mercury.cfast.ddbmodel.Contract.TABLE_NAME;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@DynamoDBTable(tableName = TABLE_NAME)
public class Contract implements HasKey<String>, Versioned, Auditable {

    public static final String TABLE_NAME = "contract";

    @DynamoDBHashKey(attributeName = "uniqueId")
    private String uniqueId;

    @DynamoDBIndexHashKey(attributeName = "globalParticipantId", globalSecondaryIndexName = "globalParticipantId-index")
    private int globalParticipantId;

    @DynamoDBAttribute(attributeName = "carrierParticipantId")
    private Integer carrierParticipantId;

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
    private Integer contractLevelMqcs;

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
    public Double totalBookedTeu() {
        if (this.bookings == null)
            return 0d;
        return bookings.stream().mapToDouble(Booking::getBookedTeu).sum();
    }

    private Integer version;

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
    public boolean isActive(LocalDate date) {
        return !(date.isBefore(effectiveFrom) || date.isAfter(effectiveUntil));
    }

    @DynamoDBIgnore
    public boolean isFuture(LocalDate date) {
        return date.isBefore(effectiveFrom);
    }

    @DynamoDBIgnore
    @Override
    public String getKey() {
        return uniqueId;
    }
}
