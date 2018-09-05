package com.inttra.mercury.cfast.ddbmodel;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Data
@DynamoDBDocument
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Audit {
    private String createdBy;

    @DynamoDBTypeConverted(converter = LocalDateWithOptionalTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd['T']HH:mm:ss")
    private LocalDateTime createdDateUtc;

    private String lastModifiedBy;

    @DynamoDBTypeConverted(converter = LocalDateWithOptionalTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd['T']HH:mm:ss")
    private LocalDateTime lastModifiedDateUtc;
}
