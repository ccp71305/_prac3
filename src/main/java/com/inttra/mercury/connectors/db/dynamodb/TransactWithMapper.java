package com.inttra.mercury.connectors.db.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;

import java.util.Map;

/**
 * Created by rnd001 on 2/10/2017.
 */
public class TransactWithMapper implements ITransact {

    private DynamoDBMapper dynamoDBMapper;

    /**
     * Constructor for building the transact object
     * Needs AmazonDynamoDB object to create Interfaces to interact with Dynamo DB
     * @param amazonDynamoDBClient
     */
    @Inject
    public TransactWithMapper(AmazonDynamoDBClient amazonDynamoDBClient) {
        this.dynamoDBMapper = new DynamoDBMapper(amazonDynamoDBClient.getAmazonDynamoDB());;
    }

    /**
     * Method to insert an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: insert always inserts the record, Overwrites (CLOBBER) existing record with same Primary Key
     * <p>
     * Example:
     *
     * @param object
     * @return
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void insert(Object object) {
        dynamoDBMapper.save(object, DynamoDBMapperConfig.SaveBehavior.CLOBBER.config());
    }

    /**
     * Method to update an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: update method does full update of the record with matching primary key
     * Equivalent of Update with set of all elements
     * <p>
     * Example:
     *
     * @param object
     * @return
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void update(Object object) {
        dynamoDBMapper.save(object, DynamoDBMapperConfig.SaveBehavior.UPDATE.config());
    }

    /**
     * Method to update an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: update_SkipNulls method does incremental update of the record with matching primary key
     * Equivalent of Update with set for selective elements (Repeating Aggregates are updated as a whole)
     * <p>
     * Example:
     *
     * @param object
     * @return
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void update_SkipNulls(Object object) {
        dynamoDBMapper.save(object, DynamoDBMapperConfig.SaveBehavior.UPDATE_SKIP_NULL_ATTRIBUTES.config());
    }

    /**
     * Method to update an Item/ Object in to Dynamo DB Table based on table name annotated in the Object
     * Note: update_Append_SkipNulls method does incremental update of the record with matching primary key
     * Equivalent of Update with set for selective elements (Repeating Aggregates are appended to)
     * <p>
     * Example:
     *
     * @param object
     * @return
     * @DynamoDBTable(tableName="NetworkParticipant") public class NetworkParticipant {
     */
    @Override
    public void update_Append_SkipNulls(Object object) {
        dynamoDBMapper.save(object, DynamoDBMapperConfig.SaveBehavior.APPEND_SET.config());
    }

    /**
     * Method to retrieve Item/ Object from Dynamo DB (Strict Consistent Read) based on
     * Table Name Annotated on the Object
     * Primary Key/ Unique ID set in the @DynamoDBHashKey element
     *
     * @param object
     * @return
     */
    @Override
    public Object select(Object object) {
        return dynamoDBMapper.load(object, DynamoDBMapperConfig.ConsistentReads.CONSISTENT.config());
    }

    /**
     * Method to retrieve Item/ Object from Dynamo DB based on
     * Table Name Annotated on the Object
     * Primary Key/ Unique ID set in the @DynamoDBHashKey element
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
     * Method to delete Item/ Object from Dynamo DB based on
     * Table Name Annotated on the Object
     * Primary Key/ Unique ID set in teh @DynamoDBHashKey element
     *
     * @param object
     */
    @Override
    public void delete(Object object) {
        dynamoDBMapper.delete(object);
    }
}
