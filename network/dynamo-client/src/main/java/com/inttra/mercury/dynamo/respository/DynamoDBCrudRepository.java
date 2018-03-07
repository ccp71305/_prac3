package com.inttra.mercury.dynamo.respository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.KeyPair;
import com.inttra.mercury.dynamo.respository.config.DynamoDBAccessConfig;
import com.inttra.mercury.dynamo.respository.config.EnableScanPermissions;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class DynamoDBCrudRepository<T> implements CrudRepository<T, DynamoID> {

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
    public T findOne(DynamoID id) {
        if (entityInformation.isRangeKeyAware()) {
            return dynamoDBOperations.load(domainType, id.getHashKey(), id.getRangeKey());
        } else {
            return dynamoDBOperations.load(domainType, id.getHashKey());
        }
    }

    @Override
    public List<T> findAll(Iterable<DynamoID> ids) {
        Map<Class<?>, List<KeyPair>> keyPairsMap = new HashMap<>();
        List<KeyPair> keyPairs = new ArrayList<>();
        for (DynamoID id : ids) {
            if (entityInformation.isRangeKeyAware()) {
                keyPairs.add(new KeyPair().withHashKey(
                    id.getHashKey()).withRangeKey(
                    id.getRangeKey()));
            } else {
                keyPairs.add(new KeyPair().withHashKey(id));
            }
        }
        keyPairsMap.put(domainType, keyPairs);
        return (List<T>) dynamoDBOperations.batchLoad(keyPairsMap)
            .get(getOverriddenTableName());
    }

    @Override
    public T load(DynamoID id) {
        if (entityInformation.isRangeKeyAware()) {
            return dynamoDBOperations.load(domainType, id.getHashKey(), id.getRangeKey());
        } else {
            return dynamoDBOperations.load(domainType, id.getHashKey());
        }
    }

    @Override
    public List<T> loadBatch(Iterable<DynamoID> ids) {
        Map<Class<?>, List<KeyPair>> keyPairsMap = new HashMap<>();
        List<KeyPair> keyPairs = new ArrayList<>();
        for (DynamoID id : ids) {
            if (entityInformation.isRangeKeyAware()) {
                keyPairs.add(new KeyPair().withHashKey(
                    id.getHashKey()).withRangeKey(
                    id.getRangeKey()));
            } else {
                keyPairs.add(new KeyPair().withHashKey(id));

            }
        }
        keyPairsMap.put(domainType, keyPairs);
        return (List<T>) dynamoDBOperations.batchLoad(keyPairsMap).get(domainType);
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
    public boolean exists(@NonNull DynamoID id) {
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
    public void deleteById(@NonNull DynamoID id) {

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
