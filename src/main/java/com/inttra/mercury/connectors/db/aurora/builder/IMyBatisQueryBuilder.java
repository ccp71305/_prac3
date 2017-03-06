package com.inttra.mercury.connectors.db.aurora.builder;

import java.util.Map;

/**
 * MyBatis Query Builder Interface for CRUD scenarios
 */
public interface IMyBatisQueryBuilder<T> {

    /**
     * @param t - The POJO representing the Model for Marshall/ Unmarshall
     * @return Primary Key
     */
    String getPrimaryKey(T t);

    /**
     * Gets the Select Query Name in MyBatis Configuration file
     * @return Query Name in the MyBatis Config File
     */
    String getSelectByPrimaryKeyQuery();

    /**
     * Gets the Insert Query Name in MyBatis Configuration file
     * @return
     */
    String getInsertQuery();

    /**
     * Gets the Update Query Name in MyBatis Configuration file
     * @return Query Name in the MyBatis Config File
     */
    String getUpdateQuery();

    /**
     Gets the Delete Query name in MyBatis Configuration file
     * @return Query Name in the MyBatis Config File
     */
    String getDeleteQuery();

    /**
     * @param t The POJO representing the Model for Marshall/ Unmarshall
     * @return Query Name in the MyBatis Config File
     */
    Map<String, Object> getObjectMap(T t);

}
