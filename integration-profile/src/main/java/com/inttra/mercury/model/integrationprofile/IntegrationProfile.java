package com.inttra.mercury.model.integrationprofile;


import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

/**
 * Integration Profile Object
 */
@Data
public class IntegrationProfile {

    private int integrationProfileId;

    private String networkParticipantId;

    private String name;

    private String integrationProtocolCode;

    private List<IntegrationProfileAttribute> integrationProfileAttributes;

    private String status;

    private String createdBy;

    private Date createdDateUtc;

    private String lastModifiedBy;

    private Date lastModifiedByDateUtc;

    @JsonIgnore
    private Long version;

}
