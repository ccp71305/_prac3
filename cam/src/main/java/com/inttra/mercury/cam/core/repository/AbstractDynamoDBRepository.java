package com.inttra.mercury.cam.core.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedList;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedScanList;
import com.amazonaws.services.dynamodbv2.datamodeling.QueryResultPage;
import com.inttra.mercury.cam.core.exceptions.BatchSaveFailedException;
import com.inttra.mercury.cam.core.model.Versioned;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

    /**
     * Use for initial save only of Versioned entities
     * @param entities
     * @return saved entities
     */
    @Override
    public List<T> saveAll(final List<T> entities) {
        // batch saveAll does not set version automatically
        entities.forEach(each -> {
            if (each instanceof Versioned) {
                Versioned versioned = (Versioned) each;
                versioned.setVersion(1);
            }
        });

        List<DynamoDBMapper.FailedBatch> failedBatches = tableMapper.batchSave(entities);

        /*
         * Splitting to 25-items chunks and retry is already inside of default implementation of DynamoDBMapper.
         * Failed items are guaranteed to fail again on attempt to save them (hash/key invalid,
         * size limit, insufficient provisioned throughput, duplicates in the batch, etc.)
         * Best action to start with is to log and throw an exception.
         */
        if (!failedBatches.isEmpty()) {
            for (DynamoDBMapper.FailedBatch batch : failedBatches) {
                log.error("Failed to save items: " + batch.getException());
                log.error("Unable to save " + batch.getUnprocessedItems());
            }
            throw new BatchSaveFailedException(failedBatches);
        }

        return entities;
    }

    @Override
    public Optional<T> findOne(final K hashKey) {
        T loadedObject = tableMapper.load(hashKey);
        return Optional.ofNullable(loadedObject);
    }

    @Override
    public List<T> findAll() {
        final PaginatedScanList<T> scanResult = tableMapper.scan(new DynamoDBScanExpression());
        return fetchAllResults(scanResult);
    }

    @Override
    public boolean exists(final DynamoDBQueryExpression<T> queryExpression) {
        // QueryPage() will load only first page and limit result size to 1 to help improve performance
        queryExpression.withLimit(1);
        final QueryResultPage<T> queryResult = tableMapper.queryPage(queryExpression);
        return queryResult.getCount() != 0;
    }

    @Override
    public List<T> query(final DynamoDBQueryExpression<T> queryExpression) {
        final PaginatedQueryList<T> queryResult = tableMapper.query(queryExpression);
        List<T> results = fetchAllResults(queryResult);
        if (queryExpression.getIndexName() != null) {
            // for index-based queries no data may be returned except keys
            return tableMapper.batchLoad(results);
        }
        return results;
    }

    @Override
    public void delete(final K hashKey) {
        final Optional<T> toDelete = this.findOne(hashKey);
        toDelete.ifPresent(tableMapper::delete);
    }

    private List<T> fetchAllResults(PaginatedList<T> paginatedList) {
        paginatedList.loadAllResults();
        return new ArrayList<>(paginatedList);
    }
}
