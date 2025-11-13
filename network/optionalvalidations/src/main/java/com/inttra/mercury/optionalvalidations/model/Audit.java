package com.inttra.mercury.optionalvalidations.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeTypeConverter;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;

import java.time.Clock;
import java.time.OffsetDateTime;

/**
 * Audit information for optional validation entities.
 * Uses AWS SDK 2.x Enhanced Client annotations.
 */
@Data
@DynamoDbBean
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Audit {
    private String createdById;
    private String createdByType;
    private String createdBy;
    private String createdByChannel;
    private OffsetDateTime createdDateUtc;
    private String lastModifiedById;
    private String lastModifiedByType;
    private String lastModifiedBy;
    private String lastModifiedByChannel;
    private OffsetDateTime lastModifiedDateUtc;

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

    public Audit(InttraPrincipal actor) {
        this(actor, OffsetDateTime.now(Clock.systemUTC()));
    }

    public Audit(InttraPrincipal actor, OffsetDateTime createdDateUtc) {
        setCreatedById(actor.getId());
        setCreatedByType(actor.getPrincipalType());
        setCreatedBy(actor.getName());
        setCreatedByChannel(actor.getChannel());
        setCreatedDateUtc(createdDateUtc);
    }

    public void updateLastModified(InttraPrincipal actor) {
        updateLastModified(actor, OffsetDateTime.now(Clock.systemUTC()));
    }

    private void updateLastModified(InttraPrincipal actor, OffsetDateTime lastModifiedDateUtc) {
        setLastModifiedById(actor.getId());
        setLastModifiedByType(actor.getPrincipalType());
        setLastModifiedBy(actor.getName());
        setLastModifiedByChannel(actor.getChannel());
        setLastModifiedDateUtc(lastModifiedDateUtc);
    }
}