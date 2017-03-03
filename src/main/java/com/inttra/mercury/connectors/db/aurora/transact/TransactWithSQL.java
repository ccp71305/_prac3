package com.inttra.mercury.connectors.db.aurora.transact;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.connectors.db.aurora.client.AuroraDBClient;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

/**
 * Class for transacting with Aurora DB using MyBatis
 */
public class TransactWithSQL<T>  implements ITransact<T>{

    private static SqlSessionFactory sqlSessionFactory = null;
    private static Map<String, IMyBatisQueryBuilder> myBatisQueryBuilderMap;

    @Inject
    public TransactWithSQL(AuroraDBClient auroraDBClient, Map<String, IMyBatisQueryBuilder> myBatisQueryBuilderMap) {
        this.sqlSessionFactory = auroraDBClient.getSqlSessionFactory();
        this.myBatisQueryBuilderMap = myBatisQueryBuilderMap;
    }

    /**
     * Inserts an Item/ Object in to a database Table Note: insert always inserts the
     * record, Overwrites (CLOBBER) existing record with same Primary Key
     *
     * @param t - Object / POJO that contains the model
     */
    @Override
    public void insert(T t) {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            IMyBatisQueryBuilder<T> queryBuilder =  myBatisQueryBuilderMap.get(t.getClass().getName());
            session.insert(queryBuilder.getInsertQuery(), queryBuilder.getObjectMap(t));
        }
    }

    /**
     * Update an Item/ Object in to a database Table
     * Note: update method does full update of the record with matching primary key
     * Equivalent of Update with set of all elements
     *
     * @param t - Object / POJO that contains the model
     */
    @Override
    public void update(T t) {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            IMyBatisQueryBuilder<T> queryBuilder =  myBatisQueryBuilderMap.get(t.getClass().getName());
            session.update(queryBuilder.getUpdateQuery(), queryBuilder.getObjectMap(t));
        }
    }

    /**
     * Update an Item/ Object in to a database Table Note: update_SkipNulls method does
     * incremental update of the record with matching primary key Equivalent of Update with set for
     * selective elements (Repeating Aggregates are updated as a whole)
     *
     * @param t - Object / POJO that contains the model
     */
    @Override
    public void update_SkipNulls(T t) {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            IMyBatisQueryBuilder<T> queryBuilder =  myBatisQueryBuilderMap.get(t.getClass().getName());
            session.update(queryBuilder.getUpdateQuery(), queryBuilder.getObjectMap(t));
        }
    }

    /**
     * Update an Item/ Object in to a database table Note: update_Append_SkipNulls method
     * does incremental update of the record with matching primary key Equivalent of Update with set
     * for selective elements (Repeating Aggregates are appended to)
     *
     * @param t - Object / POJO that contains the model
     */
    @Override
    public void update_Append_SkipNulls(T t) {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            IMyBatisQueryBuilder<T> queryBuilder =  myBatisQueryBuilderMap.get(t.getClass().getName());
            session.update(queryBuilder.getUpdateQuery(), queryBuilder.getObjectMap(t));
        }
    }

    /**
     * Retrieve Item/ Object from a Table in the Database
     *
     * @param t - Object / POJO that contains the model
     */
    @Override
    public T select(T t) throws ParseException {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            IMyBatisQueryBuilder<T> queryBuilder =  myBatisQueryBuilderMap.get(t.getClass().getName());
            return session.selectOne(queryBuilder.getSelectByPrimaryKeyQuery(), t);
        }
    }

    /**
     * Retrieve Item/ Object from a Database Table based on condition
     *
     * @param t               - Object / POJO that contains the model
     * @param queryCondition  - Map of Key and Value for querying (Hash or Range Keys)
     * @param filterCondition - Map of Key and Value for filter (Any other field)
     * @param indexName
     * @return Array of POJO containing the model constructed from result set
     */
    @Override
    public List<T> select(T t, Map<String, String> queryCondition, Map<String, String> filterCondition, String indexName) throws ParseException {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            IMyBatisQueryBuilder<T> queryBuilder =  myBatisQueryBuilderMap.get(t.getClass().getName());
            return session.selectList(queryBuilder.getSelectByPrimaryKeyQuery(), t);
        }
    }

    /**
     * Delete Item/ Object from a database table based on primary key
     *
     * @param t - Object / POJO that contains the model
     */
    @Override
    public void delete(T t) {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            IMyBatisQueryBuilder<T> queryBuilder =  myBatisQueryBuilderMap.get(t.getClass().getName());
            session.delete(queryBuilder.getDeleteQuery(), queryBuilder.getPrimaryKey(t));
        }
    }

    /**
     * Returns true if the associated database is reachable. Used for Health Checks.
     *
     * @return true iff the associated database is reachable.
     */
    @Override
    public boolean isReachable() {
        //TODO: Implement this
        return false;
    }
}
