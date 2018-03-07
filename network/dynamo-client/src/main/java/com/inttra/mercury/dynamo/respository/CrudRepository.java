package com.inttra.mercury.dynamo.respository;

import java.util.List;

public interface CrudRepository<T> {

    T findOne(DynamoID id);

    List<T> findAll(Iterable<DynamoID> ids);

    <S extends T> S save(S entity);

    <S extends T> List<S> save(Iterable<S> entities);

    boolean exists(DynamoID id);

    List<T> findAll();

    long count();

    void delete(DynamoID id);

    void delete(T entity);

    void delete(Iterable<? extends T> entities);

    void deleteAll();

    List<T> loadBatch(Iterable<DynamoID> ids);

    T load(DynamoID id);
}
