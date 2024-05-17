package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;

@Data
public class LocationIdentifierAssociation implements Serializable {

    private int id;

    private LocationIdentifierType type;

    private String value;

    private boolean active;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    @Size(max = 35)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;
}
