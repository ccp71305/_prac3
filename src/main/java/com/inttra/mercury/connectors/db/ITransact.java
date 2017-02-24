package com.inttra.mercury.connectors.db;

import java.text.ParseException;
import java.util.Map;

/**
 * ITransact
 * Generic Interface to connect & transact with Persistence Layer
 * <p>
 * Created by rnd001 on 2/10/2017.
 */
public interface ITransact<T> {

    /**
     * Method to insert an Item/ Object in to a database Table Note: insert always inserts the
     * record, Overwrites (CLOBBER) existing record with same Primary Key
     *
     * @param t - Object / POJO that contains the model
     */
    public void insert(T t);

    /**
     * Method to update an Item/ Object in to a database Table
     * Note: update method does full update of the record with matching primary key
     * Equivalent of Update with set of all elements
     *
     * @param t - Object / POJO that contains the model
     */
    public void update(T t);

    /**
     * Method to update an Item/ Object in to a database Table Note: update_SkipNulls method does
     * incremental update of the record with matching primary key Equivalent of Update with set for
     * selective elements (Repeating Aggregates are updated as a whole)
     *
     * @param t - Object / POJO that contains the model
     */
    public void update_SkipNulls(T t);

    /**
     * Method to update an Item/ Object in to a database table Note: update_Append_SkipNulls method
     * does incremental update of the record with matching primary key Equivalent of Update with set
     * for selective elements (Repeating Aggregates are appended to)
     *
     * @param t - Object / POJO that contains the model
     */
    public void update_Append_SkipNulls(T t);

    /**
     * Method to retrieve Item/ Object from a Table in the Database
     *
     * @param t - Object / POJO that contains the model
     */
    public T select(T t) throws ParseException;

    /**
     * Method to retrieve Item/ Object from a Database Table based on condition
     *
     * @param t - Object / POJO that contains the model
     * @param queryCondition - Map of Key and Value for querying
     * @param filterCondition - Map of Key and Value for filter
     * @return Object Array
     */
    public T[] select(T t, Map<String, String> queryCondition, Map<String, String> filterCondition,
          String indexName) throws ParseException;

    /**
     * Method to delete Item/ Object from a database table based on primary key
     *
     * @param t - Object / POJO that contains the model
     */
    public void delete(T t);

    /**
     * Returns true iff the associated database is reachable. Used for Health Checks.
     *
     * @return true iff the associated database is reachable.
     */
    public boolean isReachable();
}
