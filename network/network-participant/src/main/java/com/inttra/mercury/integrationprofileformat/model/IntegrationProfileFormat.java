package com.inttra.mercury.integrationprofileformat.model;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    private String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedByDateUtc;

}
