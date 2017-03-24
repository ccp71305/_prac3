package com.inttra.mercury.model.integrationprofile;


import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * Integration Profile Object
 */
@Data
public class IntegrationProfile {

    private int integrationProfileID;

    private String networkParticipantID;

    private String name;

    private String integrationProtocolCode;

    private List<IntegrationProfileAttribute> integrationProfileAttributes;

    private String status;

    private String createdBy;

    private Date createdDateUtc;

    private String lastModifiedBy;

    private Date lastModifiedByDateUtc;

    private Long version;

}
