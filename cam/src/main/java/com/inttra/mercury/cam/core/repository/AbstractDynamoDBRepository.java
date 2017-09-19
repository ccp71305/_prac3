package com.inttra.mercury.cam.core.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedList;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedScanList;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
public abstract class AbstractDynamoDBRepository<T, K> implements DynamoDBRepository<T, K> {

    protected final DynamoDBTableMapper<T, K, ?> tableMapper;

    public AbstractDynamoDBRepository(final DynamoDBTableMapper<T, K, ?> tableMapper) {
        this.tableMapper = tableMapper;
    }

    @Override
    public T save(final T entity) {
        tableMapper.save(entity);
        return entity;
    }

    @Override
    public List<T> saveAll(final List<T> entities) {
        List<DynamoDBMapper.FailedBatch> failedBatches = tableMapper.batchSave(entities);

        //TODO: apply retry and error handling
        for (DynamoDBMapper.FailedBatch batch : failedBatches) {
            log.error("Failed to saving items: " + batch.getException());
        }
        return entities;
    }

    @Override
    public T findOne(final K hashKey) {
        return tableMapper.load(hashKey);
    }

    @Override
    public List<T> findAll() {
        final PaginatedScanList<T> scanResult = tableMapper.scan(new DynamoDBScanExpression());
        return fetchAllResults(scanResult);
    }

    @Override
    public List<T> query(final DynamoDBQueryExpression<T> queryExpression) {
        final PaginatedQueryList<T> queryResult = tableMapper.query(queryExpression);
        return fetchAllResults(queryResult);
    }

    @Override
    public void delete(final K hashKey) {
        final T toDelete = this.findOne(hashKey);
        if (Objects.nonNull(toDelete)) {
            tableMapper.delete(toDelete);
        }
    }

    private List<T> fetchAllResults(PaginatedList<T> paginatedList) {
        paginatedList.loadAllResults();
        return new ArrayList<>(paginatedList);
    }
}
