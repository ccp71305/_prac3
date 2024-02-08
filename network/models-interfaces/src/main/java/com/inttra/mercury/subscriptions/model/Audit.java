package com.inttra.mercury.subscriptions.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.auth.model.InttraPrincipal;
import java.time.Clock;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    @JsonSerialize(using = OffsetDateTimeTypeConverter.class)
    private OffsetDateTime createdDateUtc;

    private String lastModifiedById;
    private String lastModifiedBy;
    
    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonSerialize(using = OffsetDateTimeTypeConverter.class)
    private OffsetDateTime lastModifiedDateUtc;

    public Audit(InttraPrincipal actor) {
    	this(actor, OffsetDateTime.now(Clock.systemUTC()));
    }

    public Audit(InttraPrincipal actor, OffsetDateTime createdDateUtc) {
    	setCreatedById(actor.getId());
    	setCreatedBy(actor.getName());
    	setCreatedDateUtc(createdDateUtc);
    }

    public void updateLastModified(InttraPrincipal actor) {
        setLastModifiedById(actor.getId());
        setLastModifiedBy(actor.getName());
        setLastModifiedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
    }
    
}
