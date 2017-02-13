package com.inttra.mercury.connectors.db.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.amazonaws.services.dynamodbv2.document.*;
import java.util.Map;

/**
 * Created by rnd001 on 2/12/2017.
 */
public class TransactWithDocument implements ITransact {

    private static DynamoDB dynamoDB;


    /**
     * Constructor for building the transact object
     * Needs AmazonDynamoDB object to create Interfaces to interact with Dynamo DB
     * @param amazonDynamoDBClient
     */
    @Inject
    public TransactWithDocument(AmazonDynamoDBClient amazonDynamoDBClient) {
        this.dynamoDB = new DynamoDB(amazonDynamoDBClient.getAmazonDynamoDB());;
    }


    /**
     * Method to insert an Item/ Object in to a database Table
     * Note: insert always inserts the record, Overwrites (CLOBBER) existing record with same Primary Key
     *
     * @param object
     * @return
     */
    @Override
    public void insert(Object object) {
        
    }

    /**
     * Method to update an Item/ Object in to a database Table
     * Note: update method does full update of the record with matching primary key
     * Equivalent of Update with set of all elements
     *
     * @param object
     * @return
     */
    @Override
    public void update(Object object) {

    }

    /**
     * Method to update an Item/ Object in to a database Table
     * Note: update_SkipNulls method does incremental update of the record with matching primary key
     * Equivalent of Update with set for selective elements (Repeating Aggregates are updated as a whole)
     *
     * @param object
     * @return
     */
    @Override
    public void update_SkipNulls(Object object) {

    }

    /**
     * Method to update an Item/ Object in to a database table
     * Note: update_Append_SkipNulls method does incremental update of the record with matching primary key
     * Equivalent of Update with set for selective elements (Repeating Aggregates are appended to)
     *
     * @param object
     * @return
     */
    @Override
    public void update_Append_SkipNulls(Object object) {

    }

    /**
     * Method to retrieve Item/ Object from a Table in the Database
     *
     * @param object
     * @return
     */
    @Override
    public Object select(Object object) {
        return null;
    }

    /**
     * Method to retrieve Item/ Object from a Database Table based on condition
     *
     * @param object
     * @param selectCriteria
     * @return Object Array
     */
    @Override
    public Object[] select(Object object, Map selectCriteria) {
        return new Object[0];
    }

    /**
     * Method to delete Item/ Object from a database table based on primary key
     *
     * @param object
     */
    @Override
    public void delete(Object object) {

    }
}
