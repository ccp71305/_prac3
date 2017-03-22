package com.inttra.mercury.connectors.db;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

/**
 * Generic Interface to connect & transact with Persistence Layer
 *      @param<T> The Concrete Implementation of Transact (Mongo/ Dynamo DB/ Aurora)
 * <p>
 */
public interface ITransact<T> {

    /**
     * Inserts an Item/ Object in to a database Table Note: insert always inserts the
     * record, Overwrites (CLOBBER) existing record with same Primary Key
     *
     * @param t - Object / POJO that contains the model
     */
    public void insert(T t);

    /**
     * Update an Item/ Object in to a database Table
     * Note: update method does full update of the record with matching primary key
     * Equivalent of Update with set of all elements
     *
     * @param t - Object / POJO that contains the model
     */
    public void update(T t);

    /**
     * Update an Item/ Object in to a database Table Note: update_SkipNulls method does
     * incremental update of the record with matching primary key Equivalent of Update with set for
     * selective elements (Repeating Aggregates are updated as a whole)
     *
     * @param t - Object / POJO that contains the model
     */
    public void update_SkipNulls(T t);

    /**
     * Update an Item/ Object in to a database table Note: update_Append_SkipNulls method
     * does incremental update of the record with matching primary key Equivalent of Update with set
     * for selective elements (Repeating Aggregates are appended to)
     *
     * @param t - Object / POJO that contains the model
     */
    public void update_Append_SkipNulls(T t);

    /**
     * Retrieve Item/ Object from a Table in the Database
     *
     * @param t - Object / POJO that contains the model
     */
    public T select(T t) throws ParseException;

    /**
     * Retrieve Item/ Object from a Database Table based on condition
     *
     * @param t               - Object / POJO that contains the model
     * @param queryCondition  - Map of Key and Value for querying (Hash or Range Keys)
     * @param filterCondition - Map of Key and Value for filter (Any other field)
     * @return Array of POJO containing the model constructed from result set
     */
    public List<T> select(T t, Map<String, String> queryCondition, Map<String, String> filterCondition,
                          String indexName) throws ParseException;

    /**
     * Delete Item/ Object from a database table based on primary key
     *
     * @param t - Object / POJO that contains the model
     */
    public void delete(T t);

    /**
     * Returns true if the associated database is reachable. Used for Health Checks.
     *
     * @return true iff the associated database is reachable.
     */
    public boolean isReachable();
}
