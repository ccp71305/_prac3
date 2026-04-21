package com.inttra.mercury.booking.dynamodb;

import java.time.Clock;
import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.inttra.mercury.auth.model.InttraPrincipal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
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

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", timezone = "UTC")
    @JsonDeserialize(using = OffsetDateTimeTypeConverter.class)
    private OffsetDateTime createdDateUtc;

    private String lastModifiedBy;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", timezone = "UTC")
    @JsonDeserialize(using = OffsetDateTimeTypeConverter.class)
    private OffsetDateTime lastModifiedDateUtc;

    public Audit(InttraPrincipal actor) {
    	this(actor, OffsetDateTime.now(Clock.systemUTC()));
    }

    public Audit(InttraPrincipal actor, OffsetDateTime createdDateUtc) {
    	setCreatedById(actor.getId());
    	setCreatedByType(actor.getPrincipalType());
    	setCreatedBy(actor.getName());
    	setCreatedByFullName(actor.calcFullName());
    	setCreatedByChannel(actor.getChannel());
    	setCreatedDateUtc(createdDateUtc);
    }
    
}
