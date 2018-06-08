package com.inttra.mercury.cam.core.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.Status;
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
@DynamoDBDocument
public class ContainerType {
    public static final String GENERIC_CONTAINER_CODE = "TEU";
    public static final String CFAST_GENERIC_TEU = "Generic (TEU)";

    /**
     * Container Type of unknown type (C-FAST specific) of size 1 TEU
     */
    public static ContainerType TEU1 = ContainerType.builder()
            .id(Integer.MIN_VALUE)
            .groupCode(GENERIC_CONTAINER_CODE)
            .typeCode(GENERIC_CONTAINER_CODE)
            .teu(1d)
            .typeCategory(CFAST_GENERIC_TEU)
            .displayCategory(CFAST_GENERIC_TEU)
            .description(CFAST_GENERIC_TEU)
            .shortDescription(CFAST_GENERIC_TEU)
            .statusCode(Status.active)
            .build();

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

    private Status statusCode;

    private double teu;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    private String lastModifiedBy;

}
