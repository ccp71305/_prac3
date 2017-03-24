package com.inttra.mercury.model.integrationprofile;


import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class IntegrationProfileFormat {

    private String integrationProfileId;

    private String formatId;

    private String format;

    private String transformer;

    private boolean active;

    private List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes;

    private String createdBy;

    private Date createdDateUtc;

    private String lastModifiedBy;

    private Date lastModifiedDateUtc;

}
