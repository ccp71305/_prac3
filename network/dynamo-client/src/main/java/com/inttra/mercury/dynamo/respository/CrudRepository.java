package com.inttra.mercury.dynamo.respository;

import java.util.List;

public interface CrudRepository<T, ID> {

    T findOne(ID id);

    List<T> findAll(Iterable<ID> ids);

    <S extends T> S save(S entity);

    <S extends T> List<S> save(Iterable<S> entities);

    boolean exists(ID id);

    List<T> findAll();

    long count();

    void deleteById(ID id);

    void delete(T entity);

    void delete(Iterable<? extends T> entities);

    void deleteAll();

    List<T> loadBatch(Iterable<ID> ids);

    T load(ID id);
}
