package com.inttra.mercury.booking.networkservices.referencedata.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.networkservices.Status;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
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

    private String imoCode;

    private String type;
}
