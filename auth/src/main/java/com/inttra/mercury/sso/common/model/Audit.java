package com.inttra.mercury.sso.common.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeSerializer;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeTypeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;

import java.time.Clock;
import java.time.OffsetDateTime;

/**
 * Audit information for tracking entity changes.
 * <p>
 * Uses AWS SDK v2 annotations for DynamoDB mapping.
 * </p>
 */
@Data
@DynamoDbBean
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Audit {

    private String createdById;
    private String createdBy;

    private OffsetDateTime createdDateUtc;

    private String lastModifiedById;
    private String lastModifiedBy;

    private OffsetDateTime lastModifiedDateUtc;

    public Audit(InttraPrincipal actor) {
        this(actor, OffsetDateTime.now(Clock.systemUTC()));
    }

    public Audit(InttraPrincipal actor, OffsetDateTime createdDateUtc) {
        setCreatedById(actor.getId());
        setCreatedBy(actor.getName());
        setCreatedDateUtc(createdDateUtc);
    }

    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    @JsonSerialize(using = OffsetDateTimeSerializer.class)
    public OffsetDateTime getCreatedDateUtc() {
        return createdDateUtc;
    }
    
    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    @JsonSerialize(using = OffsetDateTimeSerializer.class)
    public OffsetDateTime getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }

    @JsonIgnore
    @DynamoDbIgnore
    public void updateLastModified(InttraPrincipal actor) {
        setLastModifiedById(actor.getId());
        setLastModifiedBy(actor.getName());
        setLastModifiedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
    }
    
}
