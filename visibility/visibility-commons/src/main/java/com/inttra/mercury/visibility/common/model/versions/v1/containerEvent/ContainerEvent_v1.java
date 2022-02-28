package com.inttra.mercury.visibility.common.model.versions.v1.containerEvent;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContainerEvent_v1 {
    private String hashKey;
    private ContainerEventSubmission_v1 containerEventSubmission;
    private ContainerEventEnrichedProperties enrichedProperties;
    private Date expiresOn;
    private OffsetDateTime lastModifiedDateUtc;
    private OffsetDateTime createdDate;
    private String bookingNumber;
    private String billOfLading;
    private String equipmentIdentifier;
    private String bkInttraReferenceNumber;
    private String siInttraReferenceNumber;
    private MetaData metaData;
}

