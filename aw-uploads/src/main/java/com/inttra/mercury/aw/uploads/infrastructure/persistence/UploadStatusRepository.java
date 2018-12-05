package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.toList;

@Singleton
public class UploadStatusRepository {
    private final DynamoDBMapper dynamoDBMapper;
    private final DynamoDBTableMapper<UploadStatusDynamoDB, String, ?> tableMapper;
    private final UploadStatusDynamoDBKeyFactory uploadStatusDynamoDBKeyFactory;
    private final UploadStatusMapper uploadStatusMapper;

    @Inject
    public UploadStatusRepository(
            DynamoDBMapper dynamoDBMapper,
            DynamoDBTableMapper<UploadStatusDynamoDB, String, ?> tableMapper, // NIE MA
            UploadStatusDynamoDBKeyFactory uploadStatusDynamoDBKeyFactory,
            UploadStatusMapper uploadStatusMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
        this.tableMapper = tableMapper;
        this.uploadStatusDynamoDBKeyFactory = uploadStatusDynamoDBKeyFactory;
        this.uploadStatusMapper = uploadStatusMapper;
    }

    public void save(UploadStatus uploadStatus) {
        UploadStatusDynamoDB uploadStatusDynamoDB = uploadStatusMapper.toUploadStatusDynamoDB(uploadStatus);
        dynamoDBMapper.save(uploadStatusDynamoDB);
    }

    public Optional<UploadStatus> getById(String uploadTrackingId, TenantContext tenantContext) {
        return Optional.ofNullable(dynamoDBMapper.load(UploadStatusDynamoDB.class, uploadTrackingId))
                .map(uploadStatusMapper::toUploadStatus)
                .filter(tenantContext);
    }

    public List<UploadStatus> getByApplication(String application, TenantContext tenantContext) {
        String searchHashKey = uploadStatusDynamoDBKeyFactory
                .searchHashKey(application, tenantContext.getGlobalParticipantId());

        DynamoDBQueryExpression<UploadStatusDynamoDB> queryExpression = new DynamoDBQueryExpression<UploadStatusDynamoDB>()
                .withIndexName(UploadStatusDynamoDB.SEARCH_INDEX_NAME)
                .withConsistentRead(false)
                .withKeyConditionExpression("searchHashKey = :hashKey")
                .withExpressionAttributeValues(
                        Collections.singletonMap(":hashKey", new AttributeValue().withS(searchHashKey))
                );

        PaginatedQueryList<UploadStatusDynamoDB> queryList = dynamoDBMapper.query(UploadStatusDynamoDB.class, queryExpression);
        queryList.loadAllResults();

        return tableMapper.batchLoad(new ArrayList<>(queryList)).stream()
                .map(uploadStatusMapper::toUploadStatus)
                .sorted(orderComparator())
                .collect(toList());
    }

    public List<UploadStatus> getByApplicationAndType(String application, String type, TenantContext tenantContext) {
        String searchHashKey = uploadStatusDynamoDBKeyFactory
                .searchHashKey(application, tenantContext.getGlobalParticipantId());
        String searchRangeKey = uploadStatusDynamoDBKeyFactory
                .searchRangeKey(type);

        DynamoDBQueryExpression<UploadStatusDynamoDB> queryExpression = new DynamoDBQueryExpression<UploadStatusDynamoDB>()
                .withIndexName(UploadStatusDynamoDB.SEARCH_INDEX_NAME)
                .withConsistentRead(false)
                .withKeyConditionExpression("searchHashKey = :hashKey and searchRangeKey = :rangeKey")
                .withExpressionAttributeValues(
                        ImmutableMap.of(
                                ":hashKey", new AttributeValue().withS(searchHashKey),
                                ":rangeKey", new AttributeValue().withS(searchRangeKey)
                        )
                );

        PaginatedQueryList<UploadStatusDynamoDB> queryList = dynamoDBMapper.query(UploadStatusDynamoDB.class, queryExpression);
        queryList.loadAllResults();

        return tableMapper.batchLoad(new ArrayList<>(queryList)).stream()
                .map(uploadStatusMapper::toUploadStatus)
                .sorted(orderComparator())
                .collect(toList());
    }

    private Comparator<UploadStatus> orderComparator() {
        return comparing(UploadStatus::getUploadDate).reversed();
    }
}
