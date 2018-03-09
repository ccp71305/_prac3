package com.inttra.mercury.dynamo.respository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.KeyPair;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.dynamo.respository.config.DynamoDBAccessConfig;
import com.inttra.mercury.dynamo.respository.config.EnableScanPermissions;
import com.inttra.mercury.dynamo.respository.id.DynamoCompositeId;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKeyId;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
public abstract class DynamoDBCrudRepository<T, ID> implements CrudRepository<T, ID> {

    protected DynamoDBAccessConfig entityInformation;

    protected Class<T> domainType;

    protected DynamoDBMapper dynamoDBOperations;

    protected DynamoDBMapperConfig dynamoDBMapperConfig;

    private EnableScanPermissions enableScanPermissions;

    private String tableName;

    public DynamoDBCrudRepository(
        DynamoDBMapper dynamoDBMapper,
        DynamoDBMapperConfig dynamoDBMapperConfig,
        DynamoDBAccessConfig entityInformation) {

        this.entityInformation = entityInformation;
        this.dynamoDBOperations = dynamoDBMapper;
        this.dynamoDBMapperConfig = dynamoDBMapperConfig;
        this.domainType = entityInformation.getDomainType();
        this.enableScanPermissions = entityInformation.getEnableScanPermissions();
    }

    @Override
    public Optional<T> findOne(ID id) {
        if (id instanceof DynamoCompositeId) {
            DynamoCompositeId compositeId = (DynamoCompositeId) id;
            return Optional.ofNullable(dynamoDBOperations.load(domainType, compositeId.getHashKey(), compositeId.getSortKey()));
        } else if (id instanceof DynamoHashKeyId) {
            DynamoHashKeyId hashKeyId = (DynamoHashKeyId) id;
            return Optional.ofNullable(dynamoDBOperations.load(domainType, hashKeyId.getHashKey()));
        } else {
            throw new RuntimeException("Dynamo Domain should implements DynamoCompositeId or DynamoHashKeyId interface");
        }
    }

    @Override
    public List<T> findAll(Iterable<ID> ids) {
        Map<Class<?>, List<KeyPair>> keyPairsMap = new HashMap<>();
        List<KeyPair> keyPairs = new ArrayList<>();
        for (ID id : ids) {
            if (id instanceof DynamoCompositeId) {
                DynamoCompositeId compositeId = (DynamoCompositeId) id;
                keyPairs.add(new KeyPair().withHashKey(
                    compositeId.getHashKey()).withRangeKey(
                    compositeId.getSortKey()));
            } else if (id instanceof DynamoHashKeyId) {
                DynamoHashKeyId hashKeyId = (DynamoHashKeyId) id;
                keyPairs.add(new KeyPair().withHashKey(hashKeyId.getHashKey()));
            }
        }
        keyPairsMap.put(domainType, keyPairs);
        return (List<T>) dynamoDBOperations.batchLoad(keyPairsMap)
            .get(getOverriddenTableName());
    }

    @Override
    public <S extends T> S save(S entity) {

        dynamoDBOperations.save(entity);
        return entity;
    }

    @Override
    public <S extends T> List<S> save(Iterable<S> entities) {
        final List<S> entityList = new ArrayList<>();
        for (S entity : entities) {
            entityList.add(entity);
        }

        List<DynamoDBMapper.FailedBatch> failedBatches = dynamoDBOperations.batchSave(entities);

        if (!failedBatches.isEmpty()) {
            for (DynamoDBMapper.FailedBatch batch : failedBatches) {
                log.error("Failed to save items: " + batch.getException());
                log.error("Unable to save " + batch.getUnprocessedItems());
            }
        }
        return entityList;
    }

    @Override
    public boolean exists(@NonNull ID id) {
        return findOne(id) != null;
    }

    @Override
    public List<T> findAll() {

        assertScanEnabled(enableScanPermissions.isFindAllUnpaginatedScanEnabled(), "findAll");
        DynamoDBScanExpression scanExpression = new DynamoDBScanExpression();
        return dynamoDBOperations.scan(domainType, scanExpression);
    }

    @Override
    public long count() {
        assertScanEnabled(enableScanPermissions.isCountUnpaginatedScanEnabled(), "count");
        final DynamoDBScanExpression scanExpression = new DynamoDBScanExpression();
        return dynamoDBOperations.count(domainType, scanExpression);
    }

    @Override
    public void deleteById(@NonNull ID id) {

        Optional<T> entity = findOne(id);
        if (!entity.isPresent()) {
            throw new RuntimeException(String.format("No %s entity with id %s exists!", domainType, id));
        }
        dynamoDBOperations.delete(entity.get());
    }

    @Override
    public void delete(@NonNull T entity) {
        dynamoDBOperations.delete(entity);
    }

    @Override
    public void delete(@NonNull Iterable<? extends T> entities) {

        List<T> entityList = new ArrayList<>();
        for (T entity : entities) {
            entityList.add(entity);
        }
        dynamoDBOperations.batchDelete(entityList);
    }

    @Override
    public void deleteAll() {

        assertScanEnabled(enableScanPermissions.isDeleteAllUnpaginatedScanEnabled(), "deleteAll");
        dynamoDBOperations.batchDelete(findAll());
    }

    protected List<T> queryWithExpression(String hashKey, String sortKey, String queryExpression) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":hashKey", new AttributeValue().withS(hashKey));
        eav.put(":sortKey", new AttributeValue().withS(sortKey));

        final DynamoDBQueryExpression<T> dynamoDBQueryExpression = new DynamoDBQueryExpression<T>()
            .withConsistentRead(false)
            .withKeyConditionExpression(queryExpression)
            .withExpressionAttributeValues(eav);
        PaginatedQueryList<T> results = this.dynamoDBOperations.query(domainType, dynamoDBQueryExpression);
        results.loadAllResults();
        return new ArrayList<>(results);
    }

    private String getOverriddenTableName() {
        if (tableName == null) {
            tableName = new DynamoDBMapperConfig.DefaultTableNameResolver().getTableName(domainType, dynamoDBMapperConfig);
        }
        return tableName;
    }

    private void assertScanEnabled(boolean scanEnabled, String methodName) {
        if (!scanEnabled) {
            throw new RuntimeException("Scanning for " + methodName + "() queries is not enabled.");
        }
    }

}
