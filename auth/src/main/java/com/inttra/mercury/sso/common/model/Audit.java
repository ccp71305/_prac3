package com.inttra.mercury.sso.common.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.converter.OffsetDateTimeTypeConverter;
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
    private String createdBy;

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime createdDateUtc;

    private String lastModifiedById;
    private String lastModifiedBy;

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime lastModifiedDateUtc;

    public Audit(InttraPrincipal actor) {
        this(actor, OffsetDateTime.now(Clock.systemUTC()));
    }

    public Audit(InttraPrincipal actor, OffsetDateTime createdDateUtc) {
        setCreatedById(actor.getId());
        setCreatedBy(actor.getName());
        setCreatedDateUtc(createdDateUtc);
    }

    @JsonIgnore
    @DynamoDBIgnore
    public void updateLastModified(InttraPrincipal actor) {
        setLastModifiedById(actor.getId());
        setLastModifiedBy(actor.getName());
        setLastModifiedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
    }
    
}
