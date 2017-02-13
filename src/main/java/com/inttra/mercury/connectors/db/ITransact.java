package com.inttra.mercury.connectors.db;

import java.util.Map;

/**
 * Created by rnd001 on 2/10/2017.
 * Interface to connect & transact with Dynamo DB
 */
public interface ITransact {

    /**
     * Method to insert an Item/ Object in to a database Table
     * Note: insert always inserts the record, Overwrites (CLOBBER) existing record with same Primary Key
     *
     * @param object
     * @return
     */
    public void insert(Object object);

    /**
     * Method to update an Item/ Object in to a database Table
     * Note: update method does full update of the record with matching primary key
     *          Equivalent of Update with set of all elements
     *
     * @param object
     * @return
     */
    public void update(Object object);

    /**
     * Method to update an Item/ Object in to a database Table
     * Note: update_SkipNulls method does incremental update of the record with matching primary key
     *          Equivalent of Update with set for selective elements (Repeating Aggregates are updated as a whole)
     *
     * @param object
     * @return
     */
    public void update_SkipNulls(Object object);

    /**
     * Method to update an Item/ Object in to a database table
     * Note: update_Append_SkipNulls method does incremental update of the record with matching primary key
     *          Equivalent of Update with set for selective elements (Repeating Aggregates are appended to)
     *
     * @param object
     * @return
     */
    public void update_Append_SkipNulls(Object object);

    /**
     * Method to retrieve Item/ Object from a Table in the Database
     * @param object
     * @return
     */
    public Object select(Object object);

    /**
     * Method to retrieve Item/ Object from a Database Table based on condition
     *
     * @param object
     * @return Object Array
     */
    public Object[] select(Object object, Map selectCriteria);

    /**
     * Method to delete Item/ Object from a database table based on primary key
     *
     * @param object
     */
    public void delete(Object object);

}
