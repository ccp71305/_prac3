package com.inttra.mercury.connectors.db.aurora.builder;

import java.util.Map;

/**
 * MyBatis Query Builder Interface for CRUD scenarios
 */
public interface IMyBatisQueryBuilder<T> {

    String getPrimaryKey(T t);

    String getSelectByPrimaryKeyQuery();
    String getInsertQuery();
    String getUpdateQuery();
    String getDeleteQuery();

    Map<String,Object> getObjectMap(T t);

}
