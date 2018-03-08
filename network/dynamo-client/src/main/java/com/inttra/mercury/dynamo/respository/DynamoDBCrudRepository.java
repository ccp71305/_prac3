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
import com.inttra.mercury.dynamo.respository.id.DynamoDBId;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKeyId;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class DynamoDBCrudRepository<T> implements CrudRepository<T, DynamoDBId> {

    protected DynamoDBAccessConfig entityInformation;

    protected Class<T> domainType;

    protected DynamoDBMapper dynamoDBOperations;

    protected DynamoDBMapperConfig dynamoDBMapperConfig;

    private EnableScanPermissions enableScanPermissions;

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
    public T findOne(DynamoDBId id) {
        if (id instanceof DynamoCompositeId) {
            DynamoCompositeId compositeId = (DynamoCompositeId) id;
            return dynamoDBOperations.load(domainType, compositeId.getHashKey(), compositeId.getSortKey());
        } else if (id instanceof DynamoHashKeyId) {
            DynamoHashKeyId hashKeyId = (DynamoHashKeyId) id;
            return dynamoDBOperations.load(domainType, hashKeyId.getHashKey());
        } else {
            throw new RuntimeException("Dynamo Domain should implements DynamoCompositeId or DynamoHashKeyId interface");
        }
    }

    @Override
    public List<T> findAll(Iterable<DynamoDBId> ids) {
        Map<Class<?>, List<KeyPair>> keyPairsMap = new HashMap<>();
        List<KeyPair> keyPairs = new ArrayList<>();
        for (DynamoDBId id : ids) {
            if (id instanceof DynamoCompositeId) {
                DynamoCompositeId compositeId = (DynamoCompositeId) id;
                keyPairs.add(new KeyPair().withHashKey(
                    compositeId.getHashKey()).withRangeKey(
                    compositeId.getSortKey()));
            } else if (id instanceof DynamoHashKeyId) {
                DynamoHashKeyId hashKeyId = (DynamoHashKeyId) id;
                keyPairs.add(new KeyPair().withHashKey(hashKeyId));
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
        final List<S> entityList = new ArrayList<S>();
        for (S entity : entities) {
            entityList.add(entity);
        }
        dynamoDBOperations.batchSave(entityList);
        return entityList;
    }

    @Override
    public boolean exists(@NonNull DynamoDBId id) {
        return findOne(id) != null;
    }

    @Override
    public List<T> findAll() {

        assertScanEnabled(
            enableScanPermissions.isFindAllUnpaginatedScanEnabled(),
            "findAll");
        DynamoDBScanExpression scanExpression = new DynamoDBScanExpression();
        return dynamoDBOperations.scan(domainType, scanExpression);
    }

    @Override
    public long count() {
        assertScanEnabled(
            enableScanPermissions.isCountUnpaginatedScanEnabled(), "count");
        final DynamoDBScanExpression scanExpression = new DynamoDBScanExpression();
        return dynamoDBOperations.count(domainType, scanExpression);
    }

    @Override
    public void deleteById(@NonNull DynamoDBId id) {

        T entity = findOne(id);
        if (entity == null) {
            throw new RuntimeException(String.format("No %s entity with id %s exists!", domainType, id));
        }
        dynamoDBOperations.delete(entity);
    }

    @Override
    public void delete(@NonNull T entity) {
        dynamoDBOperations.delete(entity);
    }

    @Override
    public void delete(@NonNull Iterable<? extends T> entities) {

        List<T> entityList = new ArrayList<T>();
        for (T entity : entities) {
            entityList.add(entity);
        }
        dynamoDBOperations.batchDelete(entityList);
    }

    @Override
    public void deleteAll() {

        assertScanEnabled(
            enableScanPermissions.isDeleteAllUnpaginatedScanEnabled(),
            "deleteAll");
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
        String tableName = dynamoDBMapperConfig.getTableNameResolver().getTableName(domainType, dynamoDBMapperConfig);
        if (dynamoDBMapperConfig.getTableNameOverride() != null) {
            if (dynamoDBMapperConfig.getTableNameOverride().getTableName() != null) {
                tableName = dynamoDBMapperConfig.getTableNameOverride().getTableName();
            } else {
                tableName = dynamoDBMapperConfig.getTableNameOverride().getTableNamePrefix() + tableName;
            }
        }

        return tableName;
    }

    private void assertScanEnabled(boolean scanEnabled, String methodName) {
        if (!scanEnabled) {
            throw new RuntimeException("Scanning for " + methodName + "() queries is not enabled.");
        }
    }

}
