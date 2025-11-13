package com.inttra.mercury.subscriptions.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeSerializer;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeTypeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;

import java.time.Clock;
import java.time.OffsetDateTime;

/**
 * Audit information for subscription entities.
 * <p>
 * Uses AWS SDK v2 Enhanced Client with cloud-sdk annotations.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDbBean
public class Audit {
    private String createdById;
    private String createdBy;

    @JsonSerialize(using = OffsetDateTimeSerializer.class)
    private OffsetDateTime createdDateUtc;

    private String lastModifiedById;
    private String lastModifiedBy;
    
    @JsonSerialize(using = OffsetDateTimeSerializer.class)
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
    
    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    public OffsetDateTime getCreatedDateUtc() {
        return createdDateUtc;
    }
    
    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    public OffsetDateTime getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }
    
}
