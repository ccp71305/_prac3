package com.inttra.mercury.rates.commons.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(description = "Audit keeps info about date and source of changes done to the rate")
public class Audit {
    @ApiModelProperty(value = "Defines list of audit update log")
    private List<UpdateLogItem> changeLog;

    @ApiModelProperty(value = "Custom audit data, for debug purposes")
    private Map<String, Object> metaData;

    @DynamoDBIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonFormat(pattern = "yyyy-MM-dd['T']HH:mm:ss")
    @ApiModelProperty(value = "Rate creation date-time in UTC", example = "2019-03-14[T]15:15:45")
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
    @ApiModelProperty(value = "Rate last update date-time in UTC", example = "2019-03-14[T]15:15:45")
    public LocalDateTime getLastUpdatedUtc() {
        if (changeLog != null) {
            return changeLog.stream()
                    .map(UpdateLogItem::getDateTimeUtc)
                    .max(LocalDateTime::compareTo).orElse(null);
        }
        return null;
    }
}
