package com.inttra.mercury.booking.dynamodb;

import java.time.Clock;
import java.time.OffsetDateTime;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.InttraPrincipal;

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

    private String createdByType;

    private String createdBy;
    
    private String createdByFullName;

    private String createdByChannel;

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime createdDateUtc;

    private String lastModifiedBy;

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime lastModifiedDateUtc;
    
    private String lastModifiedByFullName;

    public Audit(InttraPrincipal actor) {
    	this(actor, OffsetDateTime.now(Clock.systemUTC()));
    }

    public Audit(InttraPrincipal createdBy, OffsetDateTime createdDateUtc) {
    	this(createdBy, createdDateUtc, null, null);
    }

    public Audit(InttraPrincipal createdBy, InttraPrincipal lastModifiedBy) {
    	this(createdBy, OffsetDateTime.now(Clock.systemUTC()), lastModifiedBy, OffsetDateTime.now(Clock.systemUTC()));
    }
    
    public Audit(InttraPrincipal createdBy, OffsetDateTime createdDateUtc, InttraPrincipal lastModifiedBy, OffsetDateTime lastModifiedDateUtc) {
    	setCreatedById(createdBy.getId());
    	setCreatedByType(createdBy.getPrincipalType());
    	setCreatedBy(createdBy.getName());
    	setCreatedByFullName(createdBy.calcFullName());
    	setCreatedByChannel(createdBy.getChannel());
    	setCreatedDateUtc(createdDateUtc);
    	setLastModifiedDateUtc(createdDateUtc);
    	if (lastModifiedBy != null) {
    		setLastModifiedBy(lastModifiedBy.getId());
    		setLastModifiedByFullName(lastModifiedBy.calcFullName());
    	}
    	if (lastModifiedDateUtc != null) {
    		setLastModifiedDateUtc(lastModifiedDateUtc);
    	}
    }
    
}
