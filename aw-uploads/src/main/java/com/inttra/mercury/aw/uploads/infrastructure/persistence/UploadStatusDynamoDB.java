package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.inttra.mercury.aw.uploads.domain.StatusType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@DynamoDBTable(tableName = "status")
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class UploadStatusDynamoDB {
    public static final String SEARCH_INDEX_NAME = "search-index";

    private String fileName;
    @DynamoDBVersionAttribute
    private Integer version;
    private String dataApplication;
    private String type;
    @DynamoDBHashKey
    private String uploadTrackingId;
    @DynamoDBTypeConvertedEnum
    private StatusType statusType;
    private List<String> errors;
    @DynamoDBTypeConverted(converter = LocalDateTimeTypeConverter.class)
    private LocalDateTime uploadDate;
    private Integer globalParticipantId;
    private String uploadedBy;
    @DynamoDBIndexHashKey(globalSecondaryIndexName = SEARCH_INDEX_NAME)
    private String searchHashKey;
    @DynamoDBIndexRangeKey(globalSecondaryIndexName = SEARCH_INDEX_NAME)
    private String searchRangeKey;
}
