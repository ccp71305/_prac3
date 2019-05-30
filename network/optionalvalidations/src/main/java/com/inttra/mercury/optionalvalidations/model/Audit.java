package com.inttra.mercury.optionalvalidations.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.InttraPrincipal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Clock;
import java.time.OffsetDateTime;

@Data
@DynamoDBDocument
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Audit {
    private String createdById;

    private String createdByType;

    private String createdBy;

    private String createdByChannel;

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime createdDateUtc;

    private String lastModifiedById;

    private String lastModifiedByType;

    private String lastModifiedBy;

    private String lastModifiedByChannel;

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime lastModifiedDateUtc;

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