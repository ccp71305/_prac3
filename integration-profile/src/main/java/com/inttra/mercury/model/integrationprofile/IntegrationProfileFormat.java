package com.inttra.mercury.model.integrationprofile;


import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

@Data
@EqualsAndHashCode
public class IntegrationProfileFormat {

    private int integrationProfileFormatId;

    private int integrationProfileId;

    private int formatId;

    private String format;

    private String transformer;

    private boolean active;

    private List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes;

    private String createdBy;

    private Date createdDateUtc;

    private String lastModifiedBy;

    private Date lastModifiedByDateUtc;

}
