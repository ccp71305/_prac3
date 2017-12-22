package com.inttra.mercury.cam.core.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.inttra.mercury.cam.core.converter.LocalDateWithOptionalTimeTypeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@DynamoDBDocument
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Audit {
    private String createdBy;

    @DynamoDBTypeConverted(converter = LocalDateWithOptionalTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd['T']HH:mm:ss")
    protected LocalDateTime createdDateUtc;

    protected String lastModifiedBy;

    @DynamoDBTypeConverted(converter = LocalDateWithOptionalTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd['T']HH:mm:ss")
    protected LocalDateTime lastModifiedDateUtc;
}
