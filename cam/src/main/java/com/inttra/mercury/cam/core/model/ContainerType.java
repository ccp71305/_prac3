package com.inttra.mercury.cam.core.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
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
            .displayCategory(CFAST_GENERIC_TEU)
            .shortDescription(CFAST_GENERIC_TEU)
            .build();

    private int id;

    private String typeCode;

    private String groupCode;

    private String shortDescription;

    private String displayCategory;

    private double teu;
}
