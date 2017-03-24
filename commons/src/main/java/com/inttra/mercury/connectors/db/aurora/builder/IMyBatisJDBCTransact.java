package com.inttra.mercury.connectors.db.aurora.builder;

import java.util.List;

/**
 * MySql + JDBC with MyBatis + Annotations
 */
public interface IMyBatisJDBCTransact<T> {

    T selectById(T t);

    List<T> select(T t);

    void insert(T t);

    void update(T t);

    void delete(T t);
}
