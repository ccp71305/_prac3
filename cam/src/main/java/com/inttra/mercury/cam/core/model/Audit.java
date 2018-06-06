package com.inttra.mercury.cam.core.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.cam.core.converter.LocalDateWithOptionalTimeTypeConverter;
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

    public Map<String, Object> toMap() {
        final LocalDateWithOptionalTimeTypeConverter localDateWithOptionalTimeTypeConverter = new LocalDateWithOptionalTimeTypeConverter();
        return new HashMap<String, Object>() {{
            put("createdBy", createdBy);
            put("createdDateUtc", localDateWithOptionalTimeTypeConverter.convert(createdDateUtc));
            put("lastModifiedBy", lastModifiedBy);
            put("lastModifiedDateUtc", localDateWithOptionalTimeTypeConverter.convert(lastModifiedDateUtc));
        }};
    }
}
