package com.inttra.mercury.manage.geography.model;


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
@JsonIgnoreProperties(ignoreUnknown=true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Audit {

    private int id;

    private String auditType;

    private Integer stagingId;

    private String importStatus;

    private String importStatusReason;

    private String action;

    private GeographyStagingDetail masterData;

    private GeographyStagingDetail stagingData;

    private String fileName;

    private String importFileLocation;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date processedAt;

    private String processedById;

    private String processedByName;
}
