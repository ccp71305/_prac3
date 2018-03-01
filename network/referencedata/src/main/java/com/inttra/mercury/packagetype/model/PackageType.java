package com.inttra.mercury.packagetype.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.model.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PackageType {

    private int id;

    private String standardName;

    private String shortName;

    private String description;

    private String edifactCode;

    private String x12Code;

    private String xmlCode;

    private Status statusCode;

    private Date lastModifiedDateUtc;

    private String lastModifiedBy;

}
