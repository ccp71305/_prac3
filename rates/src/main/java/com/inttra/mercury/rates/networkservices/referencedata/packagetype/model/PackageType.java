package com.inttra.mercury.rates.networkservices.referencedata.packagetype.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.rates.networkservices.referencedata.model.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
public class PackageType {

    private int id;

    private String standardName;

    private String shortName;

    private String description;

    private String edifactCode;

    private String x12Code;

    private String xmlCode;

    @DynamoDBTypeConvertedEnum
    private Status statusCode;

    private Date lastModifiedDateUtc;

    private String lastModifiedBy;
}
