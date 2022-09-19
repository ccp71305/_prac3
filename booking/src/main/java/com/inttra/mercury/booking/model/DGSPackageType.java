package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DGSPackageType {
    private String code;
    private int id;
    private String standardName;
    private String shortName;
    private String description;
    private String edifactCode;
    private String x12Code;
    private String xmlCode;
    private String type;
    private Status statusCode;
    private Date lastModifiedDateUtc;
    private String lastModifiedBy;
}
