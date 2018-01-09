package com.inttra.mercury.cam.core.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.inttra.mercury.cam.core.repository.DynamoDBRepository;

import java.util.List;
import java.util.Optional;

public interface DynamoDBOneToManySupportedRepository<T1, T2> extends DynamoDBRepository<T1, String> {

    public Optional<T2> findRelationRecord(String hashKey, String rangeKey);

    public T2 saveRelationRecord(T2 object);

    public List<T2> queryRelationRecords(DynamoDBQueryExpression<T2> queryExpression);

}
