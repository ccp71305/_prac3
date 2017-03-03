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
     * Get the Select Query Name
     * @return Query Name in the MyBatis Config File
     */
    String getSelectByPrimaryKeyQuery();

    /**
     * Get the Insert Query Name
     * @return
     */
    String getInsertQuery();

    /**
     * Get the Update Query Name
     * @return Query Name in the MyBatis Config File
     */
    String getUpdateQuery();

    /**
     * @return Query Name in the MyBatis Config File
     */
    String getDeleteQuery();

    /**
     * @param t The POJO representing the Model for Marshall/ Unmarshall
     * @return Query Name in the MyBatis Config File
     */
    Map<String,Object> getObjectMap(T t);

}
