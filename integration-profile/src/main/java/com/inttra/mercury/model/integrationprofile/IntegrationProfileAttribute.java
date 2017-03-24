package com.inttra.mercury.model.integrationprofile;


import lombok.Data;

import java.util.Date;

@Data
public class IntegrationProfileAttribute {

    private String code;

    private String value;

    private String createdBy;

    private Date createdDateUtc;

    private String lastModifiedBy;

    private Date lastModifiedDateUtc;

}
