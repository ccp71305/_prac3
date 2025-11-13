package com.inttra.mercury.connections.persistence.model.mercury;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cloudsdk.database.annotation.GsiConfig;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeSerializer;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeTypeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.math.NumberUtils;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * ConnectionsAuditTrail entity for tracking connection-related updates.
 * Migrated to AWS SDK 2.x Enhanced Client with cloud-sdk wrapper.
 * Uses composite key: auditTrailId (partition key) + sequence (sort key).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDbBean
@Table(name = "connections_auditTrail")
public class ConnectionsAuditTrail {

    public static final String AUDIT_TRAIL_ID_FEATURE_INDEX = "AuditTrailId_Feature_Index";
    public static final String SEQUENCE_FORMAT = "%s|%s|%s";

    private String auditTrailId;
    private String sequence;

    @NotNull
    private Feature feature;

    @Valid
    private List<Field> updates;

    @JsonSerialize(using = OffsetDateTimeSerializer.class)
    private OffsetDateTime createdDate;

    private String createdBy;

    @DynamoDbPartitionKey
    @DynamoDbSecondaryPartitionKey(indexNames = {AUDIT_TRAIL_ID_FEATURE_INDEX})
    @GsiConfig(indexName = AUDIT_TRAIL_ID_FEATURE_INDEX, projection = ProjectionType.KEYS_ONLY)
    @DynamoDbAttribute("auditTrailId")
    public String getAuditTrailId() {
        return auditTrailId;
    }

    @DynamoDbSortKey
    @DynamoDbAttribute("sequence")
    public String getSequence() {
        return this.sequence;
    }

    @DynamoDbSecondarySortKey(indexNames = {AUDIT_TRAIL_ID_FEATURE_INDEX})
    public Feature getFeature() {
        return feature;
    }

    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    public OffsetDateTime getCreatedDate() {
        return createdDate;
    }

    @JsonIgnore
    @DynamoDbIgnore
    public void setAudit(InttraPrincipal inttraPrincipal) {
        this.createdDate = OffsetDateTime.now(Clock.systemUTC());
        this.createdBy = inttraPrincipal.calcFullName();
    }

    @JsonIgnore
    @DynamoDbIgnore
    public long getKeyToSortByEpoch() {
        if (Strings.isNullOrEmpty(this.sequence)) {
            return 0L;
        }

        final String[] sequenceArr = this.sequence.split("\\|");
        if(sequenceArr != null && sequenceArr.length > 1 && NumberUtils.isNumber(sequenceArr[1])) {
            return Long.parseLong(sequenceArr[1]);
        }

        return 0L;
    }
}
