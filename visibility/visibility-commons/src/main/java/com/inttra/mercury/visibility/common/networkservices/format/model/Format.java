package com.inttra.mercury.visibility.common.networkservices.format.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Format {
    private int id;
    private String code;
    private String format;
    private String directionCode;
    private String envelopeCode;
    private String contextCode;
    private String description;
    private String envelopeVersion;
    private String inttraVersion;
    private boolean grouped;
    private boolean active;
    private Date createdDateUtc;
    private String createdBy;
    private Date lastModifiedDateUtc;
    private String lastModifiedBy;
}
