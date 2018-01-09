package com.inttra.mercury.cam.core.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedScanList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.cam.core.model.TypedEntity;
import com.inttra.mercury.cam.core.model.Versioned;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public abstract class AbstractOneToManySupportedDynamoDBSupportedRepository<T1 extends Versioned & TypedEntity, T2 extends TypedEntity>
    implements DynamoDBOneToManySupportedRepository<T1, T2> {

    protected DynamoDBTableMapper<T2, String, String> relationRecordsMapper;
    protected DynamoDBTableMapper<T1, String, String> mainRecordMapper;
    private ConcreteMainObjectRepository mainObjectRepository;

    @Inject
    public AbstractOneToManySupportedDynamoDBSupportedRepository(final DynamoDBTableMapper<T1, String, String> mainRecordMapper,
                                                                 final DynamoDBTableMapper<T2, String, String> relationRecordsMapper) {
        this.mainRecordMapper = mainRecordMapper;
        this.relationRecordsMapper = relationRecordsMapper;
        this.mainObjectRepository = new ConcreteMainObjectRepository(mainRecordMapper);
    }

    @Override
    public T1 save(T1 entity) {
        entity.setDistinguishedName(TypedEntity.MAIN_ENTITY_TYPE);
        entity.setEntityType(TypedEntity.MAIN_ENTITY_TYPE);
        this.mainObjectRepository.save(entity);
        return entity;
    }

    @Override
    public List<T1> saveAll(List<T1> entities) {
        entities.forEach(entity -> entity.setDistinguishedName(TypedEntity.MAIN_ENTITY_TYPE));
        entities.forEach(entity -> entity.setEntityType(TypedEntity.MAIN_ENTITY_TYPE));
        return this.mainObjectRepository.saveAll(entities);
    }

    @Override
    public Optional<T1> findOne(String hashKey) {
        T1 loadedObject = mainRecordMapper.load(hashKey, TypedEntity.MAIN_ENTITY_TYPE);
        return Optional.ofNullable(loadedObject);
    }

    @Override
    public List<T1> findAll() {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":entityType", new AttributeValue().withS(TypedEntity.MAIN_ENTITY_TYPE));

        final DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                .withConsistentRead(false)
                .withFilterExpression("distinguishedName = :entityType")
                .withExpressionAttributeValues(eav);

        final PaginatedScanList<T1> scanResult = mainRecordMapper.scan(scanExpression);
        scanResult.loadAllResults();
        return new ArrayList<>(scanResult);
    }

    @Override
    public List<T1> query(DynamoDBQueryExpression<T1> queryExpression) {
        final PaginatedQueryList<T1> queryResult = mainRecordMapper.query(queryExpression);
        queryResult.loadAllResults();
        return new ArrayList<>(queryResult);
    }

    @Override
    public void delete(String hashKey) {
        final Optional<T1> toDelete = this.findOne(hashKey);
        toDelete.ifPresent(mainRecordMapper::delete);
    }

    @Override
    public boolean exists(DynamoDBQueryExpression<T1> queryExpression) {
        return this.mainObjectRepository.exists(queryExpression);
    }

    /**
     * Methods to support the operation on relational side
     */
    @Override
    public Optional<T2> findRelationRecord(String hashKey, String rangeKey) {
        T2 loadedObject = this.relationRecordsMapper.load(hashKey, rangeKey);
        return Optional.ofNullable(loadedObject);
    }

    @Override
    public T2 saveRelationRecord(T2 entity) {
        this.relationRecordsMapper.save(entity);
        return entity;
    }

    @Override
    public List<T2> queryRelationRecords(DynamoDBQueryExpression<T2> queryExpression) {
        final PaginatedQueryList<T2> queryResult = relationRecordsMapper.query(queryExpression);
        queryResult.loadAllResults();
        return new ArrayList<>(queryResult);
    }

    private class ConcreteMainObjectRepository extends AbstractDynamoDBRepository<T1, String> {
        @Inject
        public ConcreteMainObjectRepository(final DynamoDBTableMapper<T1, String, ?> mainObjectMapper) {
            super(mainObjectMapper);
        }
    }
}
