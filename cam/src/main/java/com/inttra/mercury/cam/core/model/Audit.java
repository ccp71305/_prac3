package com.inttra.mercury.cam.core.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.inttra.mercury.cam.core.converter.LocalDateTypeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@DynamoDBDocument
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Audit {
    private String createdBy;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    protected LocalDate createdDateUtc;

    protected String lastModifiedBy;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    protected LocalDate lastModifiedDateUtc;
}
