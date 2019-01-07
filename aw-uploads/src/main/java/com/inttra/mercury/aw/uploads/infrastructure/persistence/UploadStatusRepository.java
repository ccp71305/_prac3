package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.QueryResultPage;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.application.status.SearchResponse;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.toList;

@Singleton
@Slf4j
public class UploadStatusRepository {
    private final DynamoDBMapper dynamoDBMapper;
    private final DynamoDBTableMapper<UploadStatusDynamoDB, String, ?> tableMapper;
    private final UploadStatusDynamoDBKeyFactory uploadStatusDynamoDBKeyFactory;
    private final UploadStatusMapper uploadStatusMapper;
    private final PageCursorEncoder pageCursorEncoder;

    @Inject
    public UploadStatusRepository(
            DynamoDBMapper dynamoDBMapper,
            DynamoDBTableMapper<UploadStatusDynamoDB, String, ?> tableMapper,
            UploadStatusDynamoDBKeyFactory uploadStatusDynamoDBKeyFactory,
            UploadStatusMapper uploadStatusMapper,
            PageCursorEncoder pageCursorEncoder) {
        this.dynamoDBMapper = dynamoDBMapper;
        this.tableMapper = tableMapper;
        this.uploadStatusDynamoDBKeyFactory = uploadStatusDynamoDBKeyFactory;
        this.uploadStatusMapper = uploadStatusMapper;
        this.pageCursorEncoder = pageCursorEncoder;
    }

    public void saveIfNotExists(UploadStatus uploadStatus) {
        try {
            UploadStatusDynamoDB uploadStatusDynamoDB = uploadStatusMapper
                    .toUploadStatusDynamoDB(uploadStatus);
            tableMapper.saveIfNotExists(uploadStatusDynamoDB);
        } catch (ConditionalCheckFailedException ex) {
            log.debug("UploadStatus with id " + uploadStatus.getUploadTrackingId() + " already exists.", ex);
        }
    }

    public void save(UploadStatus uploadStatus) {
        UploadStatusDynamoDB uploadStatusDynamoDB = uploadStatusMapper
                .toUploadStatusDynamoDB(uploadStatus);
        dynamoDBMapper.save(uploadStatusDynamoDB);
    }

    public Optional<UploadStatus> getById(String uploadTrackingId, TenantContext tenantContext) {
        return Optional.ofNullable(dynamoDBMapper.load(UploadStatusDynamoDB.class, uploadTrackingId))
                .map(uploadStatusMapper::toUploadStatus)
                .filter(tenantContext);
    }

    public SearchResponse getByApplication(
            String application,
            TenantContext tenantContext,
            Optional<Integer> pageSize,
            Optional<String> pageCursor) {
        String searchHashKey = uploadStatusDynamoDBKeyFactory
                .searchByAppHashKey(tenantContext.getGlobalParticipantId(), application);

        DynamoDBQueryExpression<UploadStatusDynamoDB> queryExpression = new DynamoDBQueryExpression<UploadStatusDynamoDB>()
                .withIndexName(UploadStatusDynamoDB.SEARCH_BY_APP_INDEX)
                .withConsistentRead(false)
                .withScanIndexForward(false)
                .withLimit(pageSize.orElse(null))
                .withExclusiveStartKey(pageCursor.map(pageCursorEncoder::decode).orElse(null))
                .withKeyConditionExpression("searchByAppHashKey = :hashKey")
                .withExpressionAttributeValues(
                        Collections.singletonMap(":hashKey", new AttributeValue().withS(searchHashKey))
                );

        QueryResultPage<UploadStatusDynamoDB> queryResultPage = tableMapper.queryPage(queryExpression);
        return searchResponse(
                tableMapper.batchLoad(queryResultPage.getResults()),
                queryResultPage.getLastEvaluatedKey()
        );
    }

    public SearchResponse getByApplicationAndType(
            String application,
            String type,
            TenantContext tenantContext,
            Optional<Integer> pageSize,
            Optional<String> pageCursor) {
        String searchHashKey = uploadStatusDynamoDBKeyFactory
                .searchByAppAndTypeHashKey(tenantContext.getGlobalParticipantId(), application, type);

        DynamoDBQueryExpression<UploadStatusDynamoDB> queryExpression = new DynamoDBQueryExpression<UploadStatusDynamoDB>()
                .withIndexName(UploadStatusDynamoDB.SEARCH_BY_APP_AND_TYPE_INDEX)
                .withConsistentRead(false)
                .withScanIndexForward(false)
                .withLimit(pageSize.orElse(null))
                .withExclusiveStartKey(pageCursor.map(pageCursorEncoder::decode).orElse(null))
                .withKeyConditionExpression("searchByAppAndTypeHashKey = :hashKey")
                .withExpressionAttributeValues(
                        Collections.singletonMap(":hashKey", new AttributeValue().withS(searchHashKey))
                );

        QueryResultPage<UploadStatusDynamoDB> queryResultPage = tableMapper.queryPage(queryExpression);
        return searchResponse(
                tableMapper.batchLoad(queryResultPage.getResults()),
                queryResultPage.getLastEvaluatedKey()
        );
    }

    private SearchResponse searchResponse(List<UploadStatusDynamoDB> uploadStatusesDynamoDB,
                                          Map<String, AttributeValue> lastEvaluatedKey) {
        List<UploadStatus> uploadStatuses = uploadStatusesDynamoDB.stream()
                .map(uploadStatusMapper::toUploadStatus)
                .sorted(orderComparator())
                .collect(toList());

        boolean hasNextPage = lastEvaluatedKey != null;
        return SearchResponse.builder()
                .cursorNextPage(hasNextPage ? pageCursorEncoder.encode(lastEvaluatedKey) : null)
                .hasNextPage(hasNextPage)
                .uploadStatuses(uploadStatuses)
                .build();
    }

    private Comparator<UploadStatus> orderComparator() {
        return comparing(UploadStatus::getUploadDate).reversed();
    }
}
