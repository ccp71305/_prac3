package com.inttra.mercury.alliancepartner.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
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
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class AlliancePartnerStagingDetail {

    private Integer id;
    private Integer fileId;
    private AlliancePartnerEntityType entityType;
    private String apRowId;
    private AlliancePartner alliancePartner;
    private Integer commercialEntityId;
    private AlliancePartnerImportStatus importStatus;
    private String importStatusReason;
    private String fileName;
    private String importFileLocation;
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    private String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;
}
