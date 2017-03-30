package com.inttra.mercury.model.integrationprofile;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

/**
 * Integration Profile Object
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IntegrationProfile {

    private int integrationProfileId;

    private String networkParticipantId;

    private String name;

    private String integrationProtocolCode;

    private List<IntegrationProfileAttribute> integrationProfileAttributes;

    private String status;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    private String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedByDateUtc;

    @JsonIgnore
    private Long version;

}
