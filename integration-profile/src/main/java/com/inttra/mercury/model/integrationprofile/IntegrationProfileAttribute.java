package com.inttra.mercury.model.integrationprofile;


import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@Data
@EqualsAndHashCode
public class IntegrationProfileAttribute {

    @JsonIgnore
    private int integrationProfileId;

    private int integrationProfileAttributeId;

    private String code;

    private String value;

    private String createdBy;

    private Date createdDateUtc;

    private String lastModifiedBy;

    private Date lastModifiedByDateUtc;

}
