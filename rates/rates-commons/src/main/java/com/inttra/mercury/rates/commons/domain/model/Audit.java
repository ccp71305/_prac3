package com.inttra.mercury.rates.commons.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class Audit {
    private List<UpdateLogItem> changeLog;
    private Map<String, Object> metaData;

    @DynamoDBIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonFormat(pattern = "yyyy-MM-dd['T']HH:mm:ss")
    public LocalDateTime getCreatedUtc() {
        if (changeLog != null) {
            return changeLog.stream()
                    .map(UpdateLogItem::getDateTimeUtc)
                    .min(LocalDateTime::compareTo).orElse(null);
        }
        return null;
    }

    @DynamoDBIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonFormat(pattern = "yyyy-MM-dd['T']HH:mm:ss")
    public LocalDateTime getLastUpdatedUtc() {
        if (changeLog != null) {
            return changeLog.stream()
                    .map(UpdateLogItem::getDateTimeUtc)
                    .max(LocalDateTime::compareTo).orElse(null);
        }
        return null;
    }
}
