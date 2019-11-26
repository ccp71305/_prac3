package com.inttra.mercury.rates.networkservices.referencedata.containertype.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.rates.networkservices.referencedata.model.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDBDocument
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContainerType {

    public static final String TYPE_CATEGORY_REEFER = "Reefer";

    public static final String TYPE_CATEGORY_HYBRID = "Hybrid";

    public static final String TYPE_CATEGORY_NOT_CONTROLLED = "Not Controlled";

    private int id;

    private String typeCode;

    private String groupCode;

    private String typeCategory;

    private String description;

    private String shortDescription;

    private boolean oogFlag;

    private String listHeight;

    private Double height;

    private String listLength;

    private Double length;

    private String listWidth;

    private Double width;

    private boolean spareIndicator;

    private String nonStandardType;

    private boolean displayFlag;

    private String displayCategory;

    @DynamoDBTypeConvertedEnum
    private Status statusCode;

    private double teu;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    private String lastModifiedBy;
}

