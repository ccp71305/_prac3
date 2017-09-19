package com.inttra.mercury.cam.core.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;

import java.util.List;

public interface DynamoDBRepository<T, K> {

    T save(T entity);

    List<T> saveAll(List<T> entity);

    T findOne(K key);

    List<T> findAll();

    List<T> query(DynamoDBQueryExpression<T> queryExpression);

    void delete(K key);
}
