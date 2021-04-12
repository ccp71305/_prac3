package com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IntegrationProfileFormat {
    private int integrationProfileFormatId;
    private Integer integrationProfileId;
    private int formatId;
    private String formatCode;
    private String format;
    private String archiveFormatType;
    private String envelopeVersion;
    private String directionCode;
    private String transformer;
    private Boolean active;
    private List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes;
    private String createdBy;
    private String createdDateUtc;
    private String lastModifiedBy;
    private String lastModifiedByDateUtc;

}
