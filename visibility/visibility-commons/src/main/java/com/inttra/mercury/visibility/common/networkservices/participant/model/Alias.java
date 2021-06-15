package com.inttra.mercury.visibility.common.networkservices.participant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.visibility.common.networkservices.geography.model.OwnerEntityType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Alias {
    private int id;
    private OwnerEntityType ownerType;
    private int ownerId;
    private String alias;
    private int refId;
    private String refName;
    private boolean prime;
    private boolean active;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;
    private String lastModifiedBy;
    private boolean defaultCompany;
    private Integer refInttraCompanyId;
}
